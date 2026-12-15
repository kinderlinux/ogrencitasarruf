package com.ogrencitasarruf.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun PatternLockView(
    onPatternComplete: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val dotsCount = 9
    val selectedDots = remember { mutableStateListOf<Int>() }
    var currentTouch by remember { mutableStateOf<Offset?>(null) }
    val dotCenters = remember { Array(dotsCount) { Offset.Zero } }

    val primaryColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val surfaceVariantColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        selectedDots.clear()
                        val hitIndex = dotCenters.indexOfFirst { center ->
                            (center - offset).getDistance() <= 50.dp.toPx()
                        }
                        if (hitIndex != -1) {
                            selectedDots.add(hitIndex)
                            currentTouch = offset
                        }
                    },
                    onDrag = { change, _ ->
                        currentTouch = change.position
                        val hitIndex = dotCenters.indexOfFirst { center ->
                            (center - change.position).getDistance() <= 50.dp.toPx()
                        }
                        if (hitIndex != -1 && !selectedDots.contains(hitIndex)) {
                            selectedDots.add(hitIndex)
                        }
                    },
                    onDragEnd = {
                        currentTouch = null
                        if (selectedDots.size >= 4) {
                            onPatternComplete(selectedDots.joinToString("-"))
                        } else {
                            selectedDots.clear()
                        }
                    },
                    onDragCancel = {
                        currentTouch = null
                        selectedDots.clear()
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val width = size.width
            val height = size.height
            val cellWidth = width / 3f
            val cellHeight = height / 3f

            // Compute dot centers
            for (i in 0 until 9) {
                val row = i / 3
                val col = i % 3
                val cx = col * cellWidth + cellWidth / 2f
                val cy = row * cellHeight + cellHeight / 2f
                dotCenters[i] = Offset(cx, cy)
            }

            // Draw connecting lines between selected dots
            if (selectedDots.size > 1) {
                for (i in 0 until selectedDots.size - 1) {
                    val start = dotCenters[selectedDots[i]]
                    val end = dotCenters[selectedDots[i + 1]]
                    drawLine(
                        color = primaryColor,
                        start = start,
                        end = end,
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Draw line to current touch if dragging
            if (selectedDots.isNotEmpty() && currentTouch != null) {
                val lastCenter = dotCenters[selectedDots.last()]
                drawLine(
                    color = primaryColor.copy(alpha = 0.7f),
                    start = lastCenter,
                    end = currentTouch!!,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Draw dots
            for (i in 0 until 9) {
                val center = dotCenters[i]
                val isSelected = selectedDots.contains(i)
                val radius = if (isSelected) 14.dp.toPx() else 8.dp.toPx()
                val color = if (isSelected) primaryColor else surfaceVariantColor

                drawCircle(
                    color = color,
                    radius = radius,
                    center = center
                )
                if (isSelected) {
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.3f),
                        radius = 24.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
    }
}
