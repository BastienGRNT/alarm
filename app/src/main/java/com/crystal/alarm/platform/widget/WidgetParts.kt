package com.crystal.alarm.platform.widget

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.crystal.alarm.presentation.main.MainActivity
import com.crystal.alarm.presentation.main.Shortcut
import com.crystal.alarm.presentation.theme.CrystalColors

/** Opens the app, straight on [shortcut] if given. */
fun open(shortcut: Shortcut? = null): Action =
    if (shortcut == null) {
        actionStartActivity<MainActivity>()
    } else {
        actionStartActivity<MainActivity>(actionParametersOf(ActionParameters.Key<String>(Shortcut.EXTRA) to shortcut.name))
    }

@Composable
fun SmallText(
    text: String,
    color: Color,
    size: TextUnit = 13.sp,
    weight: FontWeight = FontWeight.Medium,
    maxLines: Int = 1,
) {
    Text(text, style = TextStyle(color = ColorProvider(color), fontSize = size, fontWeight = weight), maxLines = maxLines)
}

/** A fact, not a button: dark pill with its icon. */
@Composable
fun FactPill(@DrawableRes icon: Int, text: String, color: Color = CrystalColors.Text) {
    Row(
        modifier = GlanceModifier.height(30.dp).cornerRadius(15.dp).background(CrystalColors.Background).padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(ImageProvider(icon), null, GlanceModifier.size(13.dp), colorFilter = ColorFilter.tint(ColorProvider(color)))
        Spacer(GlanceModifier.width(6.dp))
        SmallText(text, color)
    }
}

@Composable
fun ActionPill(text: String, action: Action, modifier: GlanceModifier = GlanceModifier) {
    Row(
        modifier = modifier.height(48.dp).cornerRadius(24.dp).background(CrystalColors.Accent).padding(horizontal = 10.dp).clickable(action),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SmallText(text, CrystalColors.OnAccent, size = 14.sp, weight = FontWeight.Bold)
    }
}
