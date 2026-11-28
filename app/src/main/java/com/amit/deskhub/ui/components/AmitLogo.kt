package com.amit.deskhub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Custom geometric "Λ M I T" wordmark matching the user's thin-line logo.
 */
@Composable
fun AmitWordmark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .width(120.dp)
            .height(24.dp)
    ) {
        val w = size.width
        val h = size.height
        val sx = w / 180f
        val sy = h / 34f
        val stroke = Stroke(
            width = 2.1f * sx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Λ (open chevron)
        val aPath = Path().apply {
            moveTo(6f * sx, 30f * sy)
            lineTo(20f * sx, 4f * sy)
            lineTo(34f * sx, 30f * sy)
        }
        drawPath(aPath, color = color, style = stroke)

        // M
        val mPath = Path().apply {
            moveTo(52f * sx, 30f * sy)
            lineTo(52f * sx, 4f * sy)
            lineTo(68f * sx, 29f * sy)
            lineTo(84f * sx, 4f * sy)
            lineTo(84f * sx, 30f * sy)
        }
        drawPath(mPath, color = color, style = stroke)

        // I
        drawLine(
            color = color,
            start = Offset(108f * sx, 4f * sy),
            end = Offset(108f * sx, 30f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )

        // T
        drawLine(
            color = color,
            start = Offset(130f * sx, 4f * sy),
            end = Offset(162f * sx, 4f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(146f * sx, 4f * sy),
            end = Offset(146f * sx, 30f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
    }
}
