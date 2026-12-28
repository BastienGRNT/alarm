package com.crystal.alarm.platform.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider
import com.crystal.alarm.R
import com.crystal.alarm.di.ReceiverEntryPoint
import com.crystal.alarm.domain.model.DismissMethod
import com.crystal.alarm.domain.model.WakeUpRecord
import com.crystal.alarm.domain.usecase.WakeUpStats
import com.crystal.alarm.presentation.format.AlarmFormat
import com.crystal.alarm.presentation.main.Shortcut
import com.crystal.alarm.presentation.theme.CrystalColors
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

/** The last mornings: how long it took to get up, one bar per day. */
class WakeUpWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(340.dp, 180.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val stats = ReceiverEntryPoint.get(context).observeWakeUpStats()()
        val initial = stats.first()
        provideContent {
            val current by stats.collectAsState(initial)
            WakeUpContent(current)
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) = provideContent { WakeUpContent(exampleStats()) }
}

class WakeUpWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WakeUpWidget()
}

private const val GAP_RATIO = 0.45f
private val BAR_WIDTH = 16.dp
private val DAY_HEIGHT = 18.dp
private val SHORTEST_BAR = 8.dp
private val CHART_WIDTH = BAR_WIDTH * (1 + GAP_RATIO) * WakeUpStats.RECENT_COUNT

@Composable
private fun WakeUpContent(stats: WakeUpStats) {
    val size = LocalSize.current
    val last = stats.last
    val average = stats.average
    Box(
        GlanceModifier.fillMaxSize().background(CrystalColors.Surface).cornerRadius(28.dp).clickable(open(Shortcut.History)),
    ) {
        if (last == null || average == null) return@Box Empty()
        val beside = size.width >= CHART_WIDTH + 170.dp
        val margin = if (size.height >= 110.dp) 18.dp else 10.dp
        val chart = beside || size.height >= 170.dp
        Row(GlanceModifier.fillMaxSize().padding(horizontal = 18.dp, vertical = margin), verticalAlignment = Alignment.CenterVertically) {
            Column(GlanceModifier.defaultWeight()) {
                Summary(last, average, maxWidth = size.width - 36.dp - if (beside) CHART_WIDTH + 12.dp else 0.dp, large = size.height >= 110.dp)
                if (chart && !beside) {
                    Spacer(GlanceModifier.defaultWeight())
                    Bars(stats, size.height - 142.dp, bar = (size.width - 48.dp) / ((1 + GAP_RATIO) * WakeUpStats.RECENT_COUNT))
                }
            }
            if (beside) Bars(stats, size.height - margin * 2 - 8.dp)
        }
    }
}

@Composable
private fun Empty() {
    Row(GlanceModifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(GlanceModifier.background(CrystalColors.Accent).cornerRadius(16.dp).padding(6.dp)) { WidgetMascot(40.dp, asleep = true) }
        Spacer(GlanceModifier.width(12.dp))
        SmallText(LocalContext.current.getString(R.string.widget_mornings_empty), CrystalColors.Text, maxLines = 3)
    }
}

@Composable
private fun Summary(last: WakeUpRecord, average: Duration, maxWidth: Dp, large: Boolean) {
    val res = LocalContext.current.resources
    if (large) {
        SmallText(res.getString(R.string.widget_mornings_label), CrystalColors.TextMuted)
        Spacer(GlanceModifier.height(3.dp))
    }
    DisplayText(AlarmFormat.preciseDuration(res, last.duration), if (large) 36.dp else 26.dp, ColorProvider(CrystalColors.Text), maxWidth)
    SmallText(res.getString(R.string.widget_mornings_average, AlarmFormat.preciseDuration(res, average)), CrystalColors.TextMuted, size = 12.sp)
}

/** Oldest first; the last morning is the yellow one. */
@Composable
private fun Bars(stats: WakeUpStats, height: Dp, bar: Dp = BAR_WIDTH) {
    val width = minOf(bar, BAR_WIDTH)
    val recent = stats.records.take(WakeUpStats.RECENT_COUNT).reversed()
    val longest = recent.maxOf { it.duration }.seconds.coerceAtLeast(1)
    val room = height - DAY_HEIGHT
    Row(GlanceModifier.height(height), verticalAlignment = Alignment.Bottom) {
        recent.forEachIndexed { i, record ->
            val isLast = i == recent.lastIndex
            // Padding, not a Spacer: Glance drops everything after the tenth child of a row.
            Column(GlanceModifier.padding(start = if (i > 0) width * GAP_RATIO else 0.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val tall = (room * (record.duration.seconds.toFloat() / longest)).coerceAtLeast(SHORTEST_BAR)
                Box(
                    GlanceModifier.width(width).height(tall).cornerRadius(width / 2)
                        .background(if (isLast) CrystalColors.Accent else CrystalColors.TextFaint),
                ) {}
                Box(GlanceModifier.width(width).height(DAY_HEIGHT), contentAlignment = Alignment.BottomCenter) {
                    val day = record.stoppedAt.atZone(ZoneId.systemDefault()).dayOfWeek
                    SmallText(
                        AlarmFormat.dayName(day, TextStyle.NARROW),
                        if (isLast) CrystalColors.Text else CrystalColors.TextMuted,
                        size = 11.sp,
                        weight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

/** Made-up mornings for the widget picker. */
private fun exampleStats(): WakeUpStats {
    val now = Instant.now()
    val records = listOf(47L, 82L, 65L, 130L, 58L, 96L, 71L).mapIndexed { i, seconds ->
        val stopped = now.minus(i.toLong(), ChronoUnit.DAYS)
        WakeUpRecord(LocalTime.of(7, 0), stopped.minusSeconds(seconds), stopped, DismissMethod.Code)
    }
    return WakeUpStats(records, average = Duration.ofSeconds(78), best = Duration.ofSeconds(47), rescueCount = 0)
}
