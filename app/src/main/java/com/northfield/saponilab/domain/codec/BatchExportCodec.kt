package com.northfield.saponilab.domain.codec

import com.northfield.saponilab.domain.model.BatchMode
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class ExportedBatchRecord(
    val id: String,
    val title: String,
    val mode: BatchMode,
    val primarySummary: String,
    val totalBatchGrams: Double,
    val lyeOrWaxGrams: Double,
    val waterOrFragranceGrams: Double,
    val superfatOrLoadPct: Double,
    val unitCount: Int,
    val unitCogs: Double,
    val cureDays: Int,
    val notes: String,
    val inciIngredients: List<String> = emptyList(),
)

@Serializable
data class ExportedBatchBundle(
    val schemaVersion: Int = 1,
    val app: String = "SaponiLab",
    val batches: List<ExportedBatchRecord>,
)

sealed interface ImportResult {
    data class Success(val batches: List<ExportedBatchRecord>) : ImportResult
    data class Failure(val reason: String) : ImportResult
}

/**
 * Safe CSV/JSON/Text export & bounded import codec with spreadsheet formula-injection neutralization.
 */
object BatchExportCodec {
    const val MAX_IMPORT_BYTES = 1_048_576
    const val MAX_IMPORT_BATCHES = 500
    const val MAX_NOTES_LENGTH = 2_000
    private const val MAX_TITLE_LENGTH = 160

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Neutralizes leading formula characters (`=`, `+`, `-`, `@`, `\t`, `\r`) before RFC-4180 quoting.
     */
    fun sanitizeCsvCell(raw: String): String {
        val normalized = raw.replace("\u0000", "")
        val trimmedLeading = normalized.trimStart(' ')
        val isDangerous = trimmedLeading.isNotEmpty() &&
            when (trimmedLeading[0]) {
                '=', '+', '-', '@', '\t', '\r', '\n' -> true
                else -> false
            }
        val safe = if (isDangerous) "'$normalized" else normalized
        val escaped = safe.replace("\"", "\"\"")
        val needsQuotes = escaped.contains(',') ||
            escaped.contains('"') ||
            escaped.contains('\n') ||
            escaped.contains('\r') ||
            isDangerous
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    fun exportToCsv(batches: List<ExportedBatchRecord>): String {
        val header = listOf(
            "Batch ID",
            "Title",
            "Mode",
            "Summary",
            "Total Mass (g)",
            "Lye or Wax (g)",
            "Water or Fragrance (g)",
            "Superfat or Load (%)",
            "Units",
            "Unit COGS",
            "Cure Days",
            "INCI / Notes",
        ).joinToString(",") { sanitizeCsvCell(it) }

        val rows = batches.joinToString("\n") { b ->
            val combinedNotes = listOfNotNull(
                b.inciIngredients.takeIf { it.isNotEmpty() }?.joinToString("; "),
                b.notes.takeIf { it.isNotBlank() },
            ).joinToString(" | ")
            listOf(
                b.id,
                b.title,
                b.mode.name,
                b.primarySummary,
                b.totalBatchGrams.toString(),
                b.lyeOrWaxGrams.toString(),
                b.waterOrFragranceGrams.toString(),
                b.superfatOrLoadPct.toString(),
                b.unitCount.toString(),
                b.unitCogs.toString(),
                b.cureDays.toString(),
                combinedNotes,
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return if (rows.isEmpty()) header else "$header\n$rows"
    }

    fun exportToJson(batches: List<ExportedBatchRecord>): String =
        json.encodeToString(ExportedBatchBundle(batches = batches))

    fun importFromJson(rawJson: String): ImportResult {
        val bytes = rawJson.encodeToByteArray()
        if (bytes.size > MAX_IMPORT_BYTES) {
            return ImportResult.Failure("Import file exceeds 1 MB safety limit.")
        }
        if (rawJson.isBlank()) {
            return ImportResult.Failure("Import payload is empty.")
        }
        return runCatching {
            val parsed = json.decodeFromString<ExportedBatchBundle>(rawJson)
            if (parsed.batches.size > MAX_IMPORT_BATCHES) {
                return ImportResult.Failure("Import exceeds $MAX_IMPORT_BATCHES batch record limit.")
            }
            val cleaned = parsed.batches.mapIndexed { idx, record ->
                val safeId = record.id
                    .replace(Regex("[^A-Za-z0-9_-]"), "_")
                    .trim('_')
                    .take(64)
                    .ifBlank { "imported_$idx" }
                record.copy(
                    id = safeId,
                    title = record.title.take(MAX_TITLE_LENGTH).ifBlank { "Imported Batch" },
                    primarySummary = record.primarySummary.take(200),
                    totalBatchGrams = record.totalBatchGrams.coerceAtLeast(0.0),
                    lyeOrWaxGrams = record.lyeOrWaxGrams.coerceAtLeast(0.0),
                    waterOrFragranceGrams = record.waterOrFragranceGrams.coerceAtLeast(0.0),
                    superfatOrLoadPct = record.superfatOrLoadPct.coerceIn(0.0, 100.0),
                    unitCogs = record.unitCogs.coerceAtLeast(0.0),
                    notes = record.notes.take(MAX_NOTES_LENGTH),
                    unitCount = record.unitCount.coerceIn(1, 10_000),
                    cureDays = record.cureDays.coerceIn(0, 365),
                    inciIngredients = record.inciIngredients.take(50).map { it.take(120) },
                )
            }
            ImportResult.Success(cleaned)
        }.getOrElse { err ->
            ImportResult.Failure("Invalid SaponiLab JSON bundle: ${err.message ?: "parse error"}")
        }
    }

    fun formatBenchRecipeCard(record: ExportedBatchRecord): String {
        val modeLabel = if (record.mode == BatchMode.SOAP) "Cold/Hot-Process Soap" else "Candle Formulation"
        val lyeOrWaxLabel = if (record.mode == BatchMode.SOAP) "Total Lye" else "Net Wax"
        val waterOrFoLabel = if (record.mode == BatchMode.SOAP) "Water" else "Fragrance Oil"
        val pctLabel = if (record.mode == BatchMode.SOAP) "Superfat" else "Fragrance Load"
        return buildString {
            appendLine("=== SAPONILAB BENCH CARD ===")
            appendLine("Title: ${record.title}")
            appendLine("Mode: $modeLabel")
            appendLine("Batch Mass: ${record.totalBatchGrams} g (${record.unitCount} units)")
            appendLine("$lyeOrWaxLabel: ${record.lyeOrWaxGrams} g")
            appendLine("$waterOrFoLabel: ${record.waterOrFragranceGrams} g")
            appendLine("$pctLabel: ${record.superfatOrLoadPct}%")
            appendLine("Unit COGS: $${record.unitCogs} | Cure Window: ${record.cureDays} days")
            if (record.inciIngredients.isNotEmpty()) {
                appendLine("INCI: ${record.inciIngredients.joinToString(", ")}")
            }
            if (record.notes.isNotBlank()) {
                appendLine("Notes: ${record.notes}")
            }
        }.trim()
    }
}
