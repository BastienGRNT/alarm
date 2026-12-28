package com.crystal.alarm.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.crystal.alarm.R
import kotlinx.coroutines.delay

private const val BLINK_EVERY_MS = 4_200L
private const val CLOSED = 0.1f

/** Vertical center of the eyes in the drawing, so they close in place. */
private const val EYES_Y = 0.53f

/** The clock from the logo. It blinks, and keeps its eyes shut when [asleep]. */
@Composable
fun Mascot(size: Dp, modifier: Modifier = Modifier, asleep: Boolean = false) {
    val open = remember { Animatable(if (asleep) CLOSED else 1f) }
    LaunchedEffect(asleep) {
        open.animateTo(if (asleep) CLOSED else 1f, tween(200))
        while (!asleep) {
            delay(BLINK_EVERY_MS)
            open.animateTo(CLOSED, tween(80))
            open.animateTo(1f, tween(120))
        }
    }
    Box(modifier.size(size)) {
        Image(painterResource(R.drawable.ic_mascot_body), contentDescription = null, Modifier.size(size))
        Image(
            painterResource(R.drawable.ic_mascot_eyes),
            contentDescription = null,
            Modifier.size(size).graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, EYES_Y)
                scaleY = open.value
            },
        )
    }
}
