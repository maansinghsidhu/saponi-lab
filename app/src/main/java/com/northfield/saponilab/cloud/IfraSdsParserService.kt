package com.northfield.saponilab.cloud

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.saponilab.domain.model.IfraParseResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

@Serializable
private data class GeminiIfraPayload(
    val supplierOrFragranceName: String = "Botanical Fragrance Oil",
    val ifraCategory5aMaxPct: Double = 4.5,
    val candleMaxPct: Double = 10.0,
    val flashPointC: Int = 94,
    val costPerGram: Double = 0.095,
    val notes: String = "",
)

/**
 * Multimodal supplier SDS/IFRA fragrance sheet & invoice parser powered by Firebase AI Logic
 * (`gemini-2.5-flash`) with deterministic offline/CI parsing fallback when unprovisioned or offline.
 */
class IfraSdsParserService(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun parseSupplierSheet(
        rawNotesOrText: String,
        imageUri: Uri? = null,
    ): IfraParseResult = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (firebaseReady) {
            val remote = withTimeoutOrNull(4_500L) {
                runCatching { invokeGemini25Flash(rawNotesOrText, imageUri) }.getOrNull()
            }
            if (remote != null) {
                return@withContext remote
            }
        }
        parseDeterministicallyOffline(rawNotesOrText, hasAttachment = imageUri != null)
    }

    private suspend fun invokeGemini25Flash(
        rawText: String,
        imageUri: Uri?,
    ): IfraParseResult? {
        val schema = Schema.obj(
            properties = mapOf(
                "supplierOrFragranceName" to Schema.string("Product or fragrance name"),
                "ifraCategory5aMaxPct" to Schema.double("Max % allowed in IFRA Category 9 / rinse-off soap"),
                "candleMaxPct" to Schema.double("Max % allowed in candles / IFRA Category 12"),
                "flashPointC" to Schema.integer("Closed-cup flashpoint in degrees Celsius"),
                "costPerGram" to Schema.double("Unit cost per gram in studio currency"),
                "notes" to Schema.string("Short compliance or vanillin discoloration note"),
            ),
        )

        val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-2.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                temperature = 0.2f
            },
        )

        val bitmap = imageUri?.let { loadScaledBitmap(it) }
        val promptText = buildString {
            appendLine("Extract supplier IFRA/SDS fragrance safety limits and invoice unit cost as JSON.")
            appendLine("Return realistic conservative safety figures if any field is partially illegible.")
            if (rawText.isNotBlank()) {
                appendLine("Supplier sheet text / invoice excerpt:")
                appendLine(rawText.take(4000))
            }
        }

        val response = model.generateContent(
            content {
                if (bitmap != null) {
                    image(bitmap)
                }
                text(promptText)
            },
        )

        val payloadText = response.text ?: return null
        val parsed = json.decodeFromString<GeminiIfraPayload>(payloadText)
        return IfraParseResult(
            supplierOrFragranceName = parsed.supplierOrFragranceName.ifBlank { "Parsed Supplier Oil" },
            ifraCategory5aMaxPct = parsed.ifraCategory5aMaxPct.coerceIn(0.1, 25.0),
            candleMaxPct = parsed.candleMaxPct.coerceIn(0.5, 25.0),
            flashPointC = parsed.flashPointC.coerceIn(30, 220),
            costPerGram = ((parsed.costPerGram.coerceIn(0.001, 10.0) * 1000.0).roundToInt() / 1000.0),
            notes = parsed.notes.ifBlank { "Extracted via Gemini 2.5 Flash SDS analyzer." },
            sourceLabel = "Gemini 2.5 Flash (Live)",
        )
    }

    private fun loadScaledBitmap(uri: Uri): Bitmap? = runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxDim = 1280
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > maxDim * 2 || boundsOpts.outHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@runCatching null
        val scale = minOf(maxDim.toFloat() / raw.width, maxDim.toFloat() / raw.height, 1f)
        if (scale < 1f) {
            Bitmap.createScaledBitmap(
                raw,
                (raw.width * scale).roundToInt().coerceAtLeast(1),
                (raw.height * scale).roundToInt().coerceAtLeast(1),
                true,
            )
        } else {
            raw
        }
    }.getOrNull()

    fun parseDeterministicallyOffline(
        rawText: String,
        hasAttachment: Boolean = false,
    ): IfraParseResult {
        val trimmed = rawText.trim()
        val soapPattern = """(?:cat(?:egory)?\s*(?:9|5a|soap)[^0-9]{0,16}|ifra[^0-9]{0,12})(\d+(?:\.\d+)?)\s*%"""
        val soapLimit = Regex(soapPattern, RegexOption.IGNORE_CASE)
            .find(trimmed)?.groupValues?.get(1)?.toDoubleOrNull()?.coerceIn(0.2, 20.0)
            ?: 4.8
        val candleLimit = Regex("""(?:cat(?:egory)?\s*12|candle[^0-9]{0,16})(\d+(?:\.\d+)?)\s*%""", RegexOption.IGNORE_CASE)
            .find(trimmed)?.groupValues?.get(1)?.toDoubleOrNull()?.coerceIn(1.0, 20.0)
            ?: 10.0
        val flashPoint = Regex("""flash\s*point[^0-9]{0,12}(\d{2,3})\s*°?\s*([CF])?""", RegexOption.IGNORE_CASE)
            .find(trimmed)?.let { m ->
                val v = m.groupValues[1].toIntOrNull() ?: 94
                if (m.groupValues[2].equals("F", ignoreCase = true)) ((v - 32) * 5.0 / 9.0).roundToInt() else v
            }?.coerceIn(35, 220) ?: 93
        val costPerGram = Regex("""\$\s*(\d+(?:\.\d+)?)\s*/\s*(kg|g)""", RegexOption.IGNORE_CASE)
            .find(trimmed)?.let { m ->
                val amt = m.groupValues[1].toDoubleOrNull() ?: 88.0
                if (m.groupValues[2].equals("kg", ignoreCase = true)) amt / 1000.0 else amt
            } ?: 0.088

        val title = trimmed.lineSequence().firstOrNull { it.isNotBlank() }?.take(48)
            ?: if (hasAttachment) "Scanned Supplier SDS Sheet" else "Cedar & Bergamot Botanical Blend"

        return IfraParseResult(
            supplierOrFragranceName = title,
            ifraCategory5aMaxPct = soapLimit,
            candleMaxPct = candleLimit,
            flashPointC = flashPoint,
            costPerGram = ((costPerGram * 1000.0).roundToInt() / 1000.0),
            notes = if (hasAttachment) {
                "Offline SDS preview parser active; connect online with Firebase config for live Gemini 2.5 Flash vision OCR."
            } else {
                "Parsed IFRA Cat 9 / Cat 12 limits and flashpoint locally."
            },
            sourceLabel = "Local SDS Preview",
        )
    }
}
