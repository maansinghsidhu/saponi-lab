package com.northfield.saponilab.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.saponilab.R
import com.northfield.saponilab.domain.model.BarQualityProfile
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.domain.model.CandlePerformanceProfile
import com.northfield.saponilab.ui.theme.SaponiMonoFamily
import com.northfield.saponilab.ui.theme.SaponiNumericMedium
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class RadarAxisSpec(
    val label: String,
    val score: Double,
    val idealMin: Double,
    val idealMax: Double,
)

/**
 * Signature interactive 6-axis Soap Bar Quality & Candle Melt-Pool Radar Canvas
 * paired with live tactile superfat/lye or fragrance/pour-temp slider handles.
 */
@Composable
fun FormulationRadarCanvasDeck(
    mode: BatchMode,
    soapProfile: BarQualityProfile,
    candleProfile: CandlePerformanceProfile,
    superfatPct: Double,
    lyeConcentrationPct: Double,
    fragranceLoadPct: Double,
    waxMaxFragrancePct: Double,
    pourTempOffsetC: Int,
    onSuperfatChange: (Double) -> Unit,
    onLyeConcChange: (Double) -> Unit,
    onFragranceLoadChange: (Double) -> Unit,
    onPourTempOffsetChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val axisHardness = stringResource(R.string.radar_axis_hardness)
    val axisCleanse = stringResource(R.string.radar_axis_cleanse)
    val axisCondition = stringResource(R.string.radar_axis_condition)
    val axisBubbly = stringResource(R.string.radar_axis_bubbly)
    val axisCreamy = stringResource(R.string.radar_axis_creamy)
    val axisIns = stringResource(R.string.radar_axis_ins)
    val axisColdThrow = stringResource(R.string.radar_axis_cold_throw)
    val axisHotThrow = stringResource(R.string.radar_axis_hot_throw)
    val axisMeltPool = stringResource(R.string.radar_axis_melt_pool)
    val axisHeadroom = stringResource(R.string.radar_axis_headroom)
    val axisSmooth = stringResource(R.string.radar_axis_smooth)
    val axisCleanBurn = stringResource(R.string.radar_axis_clean_burn)

    val axes = if (mode == BatchMode.SOAP) {
        listOf(
            RadarAxisSpec(axisHardness, soapProfile.hardness, 29.0, 54.0),
            RadarAxisSpec(axisCleanse, soapProfile.cleansing, 12.0, 22.0),
            RadarAxisSpec(axisCondition, soapProfile.conditioning, 44.0, 69.0),
            RadarAxisSpec(axisBubbly, soapProfile.bubbly, 14.0, 46.0),
            RadarAxisSpec(axisCreamy, soapProfile.creamy, 16.0, 48.0),
            RadarAxisSpec(axisIns, soapProfile.insScore, 65.0, 100.0),
        )
    } else {
        listOf(
            RadarAxisSpec(axisColdThrow, candleProfile.coldThrow, 65.0, 100.0),
            RadarAxisSpec(axisHotThrow, candleProfile.hotThrow, 68.0, 100.0),
            RadarAxisSpec(axisMeltPool, candleProfile.meltPoolStability, 70.0, 100.0),
            RadarAxisSpec(axisHeadroom, candleProfile.scentHeadroom, 15.0, 100.0),
            RadarAxisSpec(axisSmooth, candleProfile.surfaceSmoothness, 70.0, 100.0),
            RadarAxisSpec(axisCleanBurn, candleProfile.burnCleanliness, 72.0, 100.0),
        )
    }

    val animatedValues = axes.map { axis ->
        val animated by animateFloatAsState(
            targetValue = (axis.score / 100.0).toFloat().coerceIn(0.05f, 1f),
            animationSpec = spring(stiffness = 280f, dampingRatio = 0.78f),
            label = "radar_${axis.label}",
        )
        animated
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val hairlineColor = MaterialTheme.colorScheme.outlineVariant
    val labelInk = MaterialTheme.colorScheme.onSurface
    val overLimit = mode == BatchMode.CANDLE && fragranceLoadPct > waxMaxFragrancePct
    val polygonStroke = if (overLimit) MaterialTheme.colorScheme.error else primaryColor
    val polygonFill = polygonStroke.copy(alpha = 0.24f)
    val bandFill = secondaryColor.copy(alpha = 0.11f)
    val bandStroke = secondaryColor.copy(alpha = 0.55f)

    val textMeasurer = rememberTextMeasurer()
    val haptics = LocalHapticFeedback.current
    var lastHapticStep by remember { mutableIntStateOf(-1) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (mode == BatchMode.SOAP) R.string.radar_title_soap else R.string.radar_title_candle,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (mode == BatchMode.SOAP) {
                        stringResource(
                            R.string.radar_badge_soap_fmt,
                            soapProfile.rawIns.roundToInt(),
                            soapProfile.rawIodine.roundToInt(),
                        )
                    } else {
                        stringResource(R.string.radar_badge_candle_fmt, waxMaxFragrancePct.toString())
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (overLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .testTag("formulation_radar_canvas")
                    .semantics {
                        contentDescription = axes.joinToString(", ") {
                            "${it.label} ${it.score.roundToInt()}"
                        }
                    },
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(48f)

                fun vertex(axisIndex: Int, fraction: Float): Offset {
                    val angle = (-PI / 2.0) + (axisIndex * (2.0 * PI / 6.0))
                    return Offset(
                        x = center.x + (radius * fraction * cos(angle)).toFloat(),
                        y = center.y + (radius * fraction * sin(angle)).toFloat(),
                    )
                }

                // Concentric hexagonal guides
                listOf(0.25f, 0.50f, 0.75f, 1.0f).forEach { ring ->
                    val ringPath = Path()
                    for (i in 0 until 6) {
                        val pt = vertex(i, ring)
                        if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
                    }
                    ringPath.close()
                    drawPath(
                        path = ringPath,
                        color = hairlineColor,
                        style = Stroke(width = if (ring == 1.0f) 2f else 1.2f),
                    )
                }

                // Radial spokes + axis labels
                for (i in 0 until 6) {
                    val outer = vertex(i, 1f)
                    drawLine(
                        color = hairlineColor,
                        start = center,
                        end = outer,
                        strokeWidth = 1.2f,
                    )
                    val labelPt = vertex(i, 1.24f)
                    val axis = axes[i]
                    val measured = textMeasurer.measure(
                        text = "${axis.label}\n${axis.score.roundToInt()}",
                        style = TextStyle(
                            fontFamily = SaponiMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = labelInk,
                        ),
                    )
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(
                            x = (labelPt.x - measured.size.width / 2f).coerceIn(0f, size.width - measured.size.width),
                            y = (labelPt.y - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height),
                        ),
                    )
                }

                // Target equilibrium band (ideal midpoint ring)
                val bandPath = Path()
                for (i in 0 until 6) {
                    val midFrac = ((axes[i].idealMin + axes[i].idealMax) / 200.0).toFloat().coerceIn(0.15f, 0.95f)
                    val pt = vertex(i, midFrac)
                    if (i == 0) bandPath.moveTo(pt.x, pt.y) else bandPath.lineTo(pt.x, pt.y)
                }
                bandPath.close()
                drawPath(path = bandPath, color = bandFill)
                drawPath(
                    path = bandPath,
                    color = bandStroke,
                    style = Stroke(
                        width = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                    ),
                )

                // Live formulation polygon
                val polyPath = Path()
                for (i in 0 until 6) {
                    val pt = vertex(i, animatedValues[i])
                    if (i == 0) polyPath.moveTo(pt.x, pt.y) else polyPath.lineTo(pt.x, pt.y)
                }
                polyPath.close()
                drawPath(path = polyPath, color = polygonFill)
                drawPath(path = polyPath, color = polygonStroke, style = Stroke(width = 4f))

                for (i in 0 until 6) {
                    val pt = vertex(i, animatedValues[i])
                    drawCircle(color = Color.White, radius = 6f, center = pt)
                    drawCircle(color = polygonStroke, radius = 4f, center = pt)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (mode == BatchMode.SOAP) {
                TactileParameterSlider(
                    label = stringResource(R.string.slider_superfat_buffer),
                    valueText = "${superfatPct.roundToInt()}%",
                    value = superfatPct.toFloat(),
                    range = 0f..20f,
                    steps = 19,
                    testTag = "slider_superfat",
                    onValueChange = { next ->
                        val rounded = next.roundToInt()
                        if (rounded != lastHapticStep) {
                            lastHapticStep = rounded
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSuperfatChange(rounded.toDouble())
                    },
                )
                TactileParameterSlider(
                    label = stringResource(R.string.slider_lye_concentration),
                    valueText = "${lyeConcentrationPct.roundToInt()}%",
                    value = lyeConcentrationPct.toFloat(),
                    range = 25f..45f,
                    steps = 19,
                    testTag = "slider_lye_concentration",
                    onValueChange = { next ->
                        val rounded = next.roundToInt()
                        if (rounded != lastHapticStep) {
                            lastHapticStep = rounded
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onLyeConcChange(rounded.toDouble())
                    },
                )
            } else {
                TactileParameterSlider(
                    label = stringResource(R.string.slider_fragrance_oil_load),
                    valueText = "${((fragranceLoadPct * 2.0).roundToInt() / 2.0)}%",
                    value = fragranceLoadPct.toFloat(),
                    range = 0f..12f,
                    steps = 23,
                    testTag = "slider_fragrance_load",
                    onValueChange = { next ->
                        val stepHalf = (next * 2f).roundToInt()
                        if (stepHalf != lastHapticStep) {
                            lastHapticStep = stepHalf
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onFragranceLoadChange(stepHalf / 2.0)
                    },
                )
                TactileParameterSlider(
                    label = stringResource(R.string.slider_pour_temp_trim),
                    valueText = if (pourTempOffsetC >= 0) "+$pourTempOffsetC°C" else "$pourTempOffsetC°C",
                    value = pourTempOffsetC.toFloat(),
                    range = -10f..10f,
                    steps = 19,
                    testTag = "slider_pour_offset",
                    onValueChange = { next ->
                        val rounded = next.roundToInt()
                        if (rounded != lastHapticStep) {
                            lastHapticStep = rounded
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onPourTempOffsetChange(rounded)
                    },
                )
            }
        }
    }
}

@Composable
private fun TactileParameterSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    testTag: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = valueText,
                style = SaponiNumericMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}
