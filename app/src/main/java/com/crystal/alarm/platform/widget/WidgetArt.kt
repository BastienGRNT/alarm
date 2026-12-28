package com.crystal.alarm.platform.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.text.TextPaint
import android.text.TextUtils
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withScale
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.layout.width
import androidx.glance.layout.height
import androidx.glance.unit.ColorProvider
import com.crystal.alarm.R
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Titles may follow the system font size, but only so far: a widget can't grow with its text. */
private const val MAX_FONT_SCALE = 1.15f

/** Below this share of the wanted size, the text is cut with an ellipsis instead of shrinking further. */
private const val MIN_SHRINK = 0.7f
private const val CLOSED_EYES = 0.1f

/** Vertical center of the eyes in the drawing, so they close in place. */
private const val EYES_Y = 0.53f

/**
 * Text in the title font. A widget can only show system fonts, so it is drawn as an image, read
 * aloud like any text. Shrinks to fit [maxWidth].
 */
@Composable
fun DisplayText(text: String, size: Dp, color: ColorProvider, maxWidth: Dp, modifier: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val bitmap = drawTitle(context, text, size.value * density, maxWidth.value * density)
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = text,
        modifier = modifier.width((bitmap.width / density).dp).height((bitmap.height / density).dp),
        colorFilter = ColorFilter.tint(color),
    )
}

private fun drawTitle(context: Context, text: String, wantedPx: Float, maxWidthPx: Float): Bitmap {
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = ResourcesCompat.getFont(context, R.font.bricolage_bold)
        color = Color.WHITE
        letterSpacing = -0.02f
        fontFeatureSettings = "tnum"
        textSize = wantedPx * context.resources.configuration.fontScale.coerceAtMost(MAX_FONT_SCALE)
    }
    val width = paint.measureText(text)
    if (width > maxWidthPx) paint.textSize *= (maxWidthPx / width).coerceAtLeast(MIN_SHRINK)
    val shown = TextUtils.ellipsize(text, paint, maxWidthPx, TextUtils.TruncateAt.END).toString()
    // Same height whatever the text, so that nothing moves from one minute to the next.
    val bounds = Rect().also { paint.getTextBounds("Éjg", 0, 3, it) }
    val bitmap = createBitmap(ceil(paint.measureText(shown)).toInt().coerceAtLeast(1), bounds.height())
    Canvas(bitmap).drawText(shown, 0f, -bounds.top.toFloat(), paint)
    return bitmap
}

/** The clock from the logo, eyes shut when [asleep]. [visible] cuts its feet to sit it on the bottom edge. */
@Composable
fun WidgetMascot(size: Dp, asleep: Boolean, visible: Float = 1f) {
    val context = LocalContext.current
    val side = (size.value * context.resources.displayMetrics.density).roundToInt()
    val bitmap = createBitmap(side, (side * visible).roundToInt())
    val canvas = Canvas(bitmap)
    fun draw(@DrawableRes id: Int) = ContextCompat.getDrawable(context, id)?.run {
        setBounds(0, 0, side, side)
        draw(canvas)
    }
    draw(R.drawable.ic_mascot_body)
    canvas.withScale(1f, if (asleep) CLOSED_EYES else 1f, side / 2f, side * EYES_Y) { draw(R.drawable.ic_mascot_eyes) }
    Image(ImageProvider(bitmap), contentDescription = null, modifier = GlanceModifier.width(size).height(size * visible))
}
