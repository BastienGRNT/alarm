package com.crystal.alarm.platform.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider
import com.crystal.alarm.R
import com.crystal.alarm.di.ReceiverEntryPoint
import com.crystal.alarm.presentation.main.Shortcut
import com.crystal.alarm.presentation.theme.CrystalColors

/**
 * The home screen block, on the launcher: yellow when an alarm is set, dark with the clock asleep
 * when nothing will ring. Three layouts picked from the actual size:
 * - strip (1 row, e.g. 4x1): clock, countdown, then one fact or the button;
 * - compact (2x2): everything stacked;
 * - wide (4x2): facts at the bottom, the clock sitting on the edge.
 */
class NextAlarmWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Exact

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(340.dp, 180.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            WidgetContent(WidgetSnapshot.read(currentState<Preferences>()))
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { WidgetContent(WidgetSnapshot.example(context)) }
    }
}

/** Turns the last alarm back on, by the same rules as the app: it does nothing while locked. */
class EnableAlarmAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val entryPoint = ReceiverEntryPoint.get(context)
        entryPoint.enableAlarm()()
        entryPoint.widgetUpdater().refresh()
    }
}

/** Below this height the widget is a single row of cells. */
private val STRIP_MAX_HEIGHT = 110.dp

/** From this width there is room for the long texts (3 columns and more). */
private val WIDE_MIN_WIDTH = 220.dp

/** From this height the clock, the facts and a button fit one above the other. */
private val TALL_MIN_HEIGHT = 176.dp

private val WidgetSnapshot.ink get() = if (highlighted) CrystalColors.OnAccent else CrystalColors.Text
private val WidgetSnapshot.muted get() = if (highlighted) CrystalColors.OnAccent.copy(alpha = 0.72f) else CrystalColors.TextMuted

/** The sleep budget color goes with the moon and its text, on the dark pill where it stays readable. */
private val WidgetSnapshot.sleepColor get() = indicator?.let { Color(it) } ?: CrystalColors.Text

private val WidgetAction.onClick: Action
    get() = when (this) {
        WidgetAction.Enable -> actionRunCallback<EnableAlarmAction>()
        WidgetAction.Create -> open(Shortcut.Editor)
        WidgetAction.RegisterCode -> open(Shortcut.RegisterCode)
        WidgetAction.Stop -> open()
    }

@Composable
private fun WidgetContent(snapshot: WidgetSnapshot) {
    val size = LocalSize.current
    Box(
        GlanceModifier
            .fillMaxSize()
            .background(if (snapshot.highlighted) CrystalColors.Accent else CrystalColors.SurfaceHigh)
            .cornerRadius(28.dp)
            .clickable(open(Shortcut.Editor.takeIf { snapshot.editable })),
    ) {
        when {
            size.height < STRIP_MAX_HEIGHT -> StripLayout(snapshot, size.width)
            size.width < WIDE_MIN_WIDTH -> CompactLayout(snapshot, size.width, size.height)
            else -> WideLayout(snapshot, size.width, size.height)
        }
    }
}

@Composable
private fun StripLayout(snapshot: WidgetSnapshot, width: Dp) {
    val wide = width >= WIDE_MIN_WIDTH
    val button = snapshot.actionText != null
    val side = if (!wide) 0.dp else if (button) 150.dp else 120.dp
    Row(
        modifier = GlanceModifier.fillMaxSize().padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WidgetMascot(44.dp, asleep = !snapshot.highlighted)
        Spacer(GlanceModifier.width(10.dp))
        Column(GlanceModifier.defaultWeight()) {
            Hero(snapshot, 26.dp, width - 80.dp - side)
            SmallText(snapshot.subtitle, snapshot.muted, size = 12.sp)
        }
        if (!wide) return@Row
        when {
            button -> ActionButton(snapshot)
            // Only one fact fits: the lock is short-lived, so it wins.
            snapshot.lockShort != null -> LockPill(snapshot.lockShort)
            snapshot.bedtimeShort != null -> BedtimePill(snapshot, snapshot.bedtimeShort)
        }
    }
}

@Composable
private fun CompactLayout(snapshot: WidgetSnapshot, width: Dp, height: Dp) {
    val tall = height >= TALL_MIN_HEIGHT
    val button = snapshot.actionText != null
    if (tall && !button) SittingMascot(snapshot, 54.dp)
    Column(GlanceModifier.fillMaxSize().padding(16.dp)) {
        if (tall || !button) SmallText(snapshot.label, snapshot.muted)
        Spacer(GlanceModifier.height(2.dp))
        Hero(snapshot, if (tall) 36.dp else 30.dp, width - 32.dp)
        if (tall || !button) SmallText(snapshot.subtitle, snapshot.ink, weight = FontWeight.Bold)
        Spacer(GlanceModifier.defaultWeight())
        when {
            button -> ActionButton(snapshot, GlanceModifier.fillMaxWidth())
            !tall -> Unit
            snapshot.lockShort != null -> LockPill(snapshot.lockShort)
            snapshot.bedtimeShort != null -> BedtimePill(snapshot, snapshot.bedtimeShort)
        }
    }
}

@Composable
private fun WideLayout(snapshot: WidgetSnapshot, width: Dp, height: Dp) {
    val tall = height >= TALL_MIN_HEIGHT
    val button = snapshot.actionText != null
    val mascot = if (tall) 124.dp else 92.dp
    if (tall || !button) SittingMascot(snapshot, mascot)
    if (tall && snapshot.editable) EditButton()
    Row(GlanceModifier.fillMaxSize().padding(horizontal = 20.dp, vertical = if (tall) 14.dp else 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(if (tall) GlanceModifier.defaultWeight().fillMaxHeight() else GlanceModifier.defaultWeight()) {
            if (tall || button) SmallText(snapshot.label, snapshot.muted)
            Spacer(GlanceModifier.height(3.dp))
            Hero(snapshot, if (tall) 48.dp else 38.dp, width - 40.dp - if (tall) 48.dp else if (button) 160.dp else mascot)
            SmallText(snapshot.subtitle, snapshot.ink, size = if (tall) 16.sp else 13.sp, weight = FontWeight.Bold)
            if (tall) Spacer(GlanceModifier.defaultWeight()) else Spacer(GlanceModifier.height(5.dp))
            if (tall && button) ActionButton(snapshot) else Facts(snapshot, both = width >= 300.dp)
        }
        if (!tall && button) ActionButton(snapshot)
    }
}

@Composable
private fun Hero(snapshot: WidgetSnapshot, size: Dp, maxWidth: Dp) =
    DisplayText(snapshot.time, size, ColorProvider(if (snapshot.highlighted) snapshot.ink else snapshot.muted), maxWidth)

/** The bottom corner, feet out of sight. */
@Composable
private fun SittingMascot(snapshot: WidgetSnapshot, size: Dp) {
    Box(GlanceModifier.fillMaxSize().padding(end = 8.dp), contentAlignment = Alignment.BottomEnd) {
        WidgetMascot(size, asleep = !snapshot.highlighted, visible = 0.86f)
    }
}

@Composable
private fun EditButton() {
    Box(GlanceModifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.TopEnd) {
        Box(GlanceModifier.size(48.dp).clickable(open(Shortcut.Editor)), contentAlignment = Alignment.Center) {
            Box(GlanceModifier.size(40.dp).cornerRadius(20.dp).background(CrystalColors.OnAccent), contentAlignment = Alignment.Center) {
                Image(
                    ImageProvider(R.drawable.ic_widget_edit),
                    LocalContext.current.getString(R.string.action_edit),
                    GlanceModifier.size(20.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(CrystalColors.Accent)),
                )
            }
        }
    }
}

@Composable
private fun ActionButton(snapshot: WidgetSnapshot, modifier: GlanceModifier = GlanceModifier) {
    val action = snapshot.action ?: return
    ActionPill(snapshot.actionText.orEmpty(), action.onClick, modifier)
}

@Composable
private fun Facts(snapshot: WidgetSnapshot, both: Boolean) {
    Row {
        if (snapshot.lockShort != null) LockPill(snapshot.lockShort)
        if (snapshot.lockShort != null && !both) return@Row
        if (snapshot.lockShort != null && snapshot.bedtimeShort != null) Spacer(GlanceModifier.width(6.dp))
        val bedtime = if (snapshot.lockShort == null) snapshot.bedtime else snapshot.bedtimeShort
        if (bedtime != null) BedtimePill(snapshot, bedtime)
    }
}

@Composable
private fun LockPill(text: String) = FactPill(R.drawable.ic_widget_lock, text)

@Composable
private fun BedtimePill(snapshot: WidgetSnapshot, text: String) = FactPill(R.drawable.ic_widget_bed, text, snapshot.sleepColor)
