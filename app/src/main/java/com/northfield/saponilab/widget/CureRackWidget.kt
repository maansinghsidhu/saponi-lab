package com.northfield.saponilab.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.saponilab.MainActivity
import com.northfield.saponilab.R
import com.northfield.saponilab.data.local.SaponiDatabase
import com.northfield.saponilab.domain.model.BatchMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

data class CureWidgetRow(
    val title: String,
    val subtitle: String,
    val countdownLabel: String,
)

class CureRackWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val headerTitle = context.getString(R.string.widget_cure_rack_label)
        val emptyPrompt = context.getString(R.string.widget_empty_prompt)
        val rows = withContext(Dispatchers.IO) {
            val batches = runCatching {
                SaponiDatabase.getInstance(context).savedBatchDao().getActiveCureBatches()
            }.getOrDefault(emptyList())

            val now = System.currentTimeMillis()
            val fmt = SimpleDateFormat("MMM d", Locale.US)
            batches.take(3).map { b ->
                val endMs = b.cureStartEpochMs + b.cureDays * 86_400_000L
                val remainingDays = ceil(((endMs - now).coerceAtLeast(0L)) / 86_400_000.0).toInt()
                val badge = context.getString(
                    if (b.mode == BatchMode.CANDLE.name) R.string.widget_badge_candle else R.string.widget_badge_soap,
                )
                val countdown = if (remainingDays <= 0) {
                    context.getString(R.string.widget_status_ready)
                } else {
                    context.getString(R.string.widget_days_left_fmt, remainingDays)
                }
                val readyDate = fmt.format(Date(endMs))
                CureWidgetRow(
                    title = b.title,
                    subtitle = context.getString(R.string.widget_ready_date_fmt, badge, readyDate),
                    countdownLabel = countdown,
                )
            }
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_CURE_TRACKER
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            CureRackContent(
                headerTitle = headerTitle,
                emptyPrompt = emptyPrompt,
                rows = rows,
                launchIntent = launchIntent,
            )
        }
    }

    companion object {
        suspend fun requestUpdate(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(CureRackWidget::class.java)
                ids.forEach { glanceId ->
                    CureRackWidget().update(context, glanceId)
                }
            }
        }
    }
}

@Composable
private fun CureRackContent(
    headerTitle: String,
    emptyPrompt: String,
    rows: List<CureWidgetRow>,
    launchIntent: Intent,
) {
    val bg = ColorProvider(Color(0xFFFAF7F0))
    val ink = ColorProvider(Color(0xFF1C1B17))
    val sage = ColorProvider(Color(0xFF4A5F41))
    val terracotta = ColorProvider(Color(0xFF965034))
    val cardBg = ColorProvider(Color(0xFFEAE2D2))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .padding(14.dp)
            .clickable(actionStartActivity(launchIntent)),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = headerTitle,
                style = TextStyle(color = sage, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        if (rows.isEmpty()) {
            Text(
                text = emptyPrompt,
                style = TextStyle(color = ink, fontSize = 12.sp),
            )
        } else {
            rows.forEach { row ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(cardBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = row.title,
                            style = TextStyle(color = ink, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                        Text(
                            text = row.subtitle,
                            style = TextStyle(color = sage, fontSize = 11.sp),
                        )
                    }
                    Text(
                        text = row.countdownLabel,
                        style = TextStyle(color = terracotta, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
        }
    }
}

class CureRackWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CureRackWidget()
}
