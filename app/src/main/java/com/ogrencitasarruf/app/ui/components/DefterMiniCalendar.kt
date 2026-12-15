package com.ogrencitasarruf.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun DefterMiniCalendar(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    weekStartDay: String = "MONDAY",
    showWeekNumbers: Boolean = false
) {
    val trLocale = remember { Locale.Builder().setLanguage("tr").setRegion("TR").build() }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", trLocale) }
    var displayedMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    val today = remember { LocalDate.now() }

    val isSundayStart = weekStartDay.equals("SUNDAY", ignoreCase = true)
    val daysOfWeek = if (isSundayStart) {
        listOf("Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt")
    } else {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    }

    val firstDayOfMonth = displayedMonth.atDay(1)
    val dayOfWeekValue = firstDayOfMonth.dayOfWeek.value // 1 (Mon) .. 7 (Sun)
    val emptyLeadingSlots = if (isSundayStart) {
        if (dayOfWeekValue == 7) 0 else dayOfWeekValue
    } else {
        dayOfWeekValue - 1
    }
    val daysInMonth = displayedMonth.lengthOfMonth()

    val totalSlots = emptyLeadingSlots + daysInMonth
    val rows = (totalSlots + 6) / 7

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header: Month Title & Navigation Arrows + Today Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { displayedMonth = displayedMonth.minusMonths(1) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.NavigateBefore,
                        contentDescription = "Önceki Ay"
                    )
                }

                Text(
                    text = displayedMonth.format(monthFormatter).replaceFirstChar { it.uppercase(trLocale) },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = {
                            displayedMonth = YearMonth.from(today)
                            onDateSelected(today)
                        },
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Bugün",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.NavigateNext,
                            contentDescription = "Sonraki Ay"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Day Headers Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (showWeekNumbers) {
                    Text(
                        text = "Hf",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.6f),
                        textAlign = TextAlign.Center
                    )
                }
                daysOfWeek.forEach { dayHeader ->
                    Text(
                        text = dayHeader,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Days Grid
            for (rowIndex in 0 until rows) {
                val rowFirstDayNum = rowIndex * 7 - emptyLeadingSlots + 1
                val sampleDate = if (rowFirstDayNum in 1..daysInMonth) {
                    displayedMonth.atDay(rowFirstDayNum)
                } else {
                    displayedMonth.atDay(rowFirstDayNum.coerceIn(1, daysInMonth))
                }
                val weekNum = sampleDate.get(WeekFields.of(if (isSundayStart) DayOfWeek.SUNDAY else DayOfWeek.MONDAY, 4).weekOfYear())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showWeekNumbers) {
                        Text(
                            text = weekNum.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.weight(0.6f),
                            textAlign = TextAlign.Center
                        )
                    }

                    for (colIndex in 0 until 7) {
                        val slotIndex = rowIndex * 7 + colIndex
                        val dayNumber = slotIndex - emptyLeadingSlots + 1

                        if (dayNumber in 1..daysInMonth) {
                            val currentDate = displayedMonth.atDay(dayNumber)
                            val isSelected = currentDate == selectedDate
                            val isToday = currentDate == today

                            val bgColor = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                else -> Color.Transparent
                            }
                            val textColor = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isToday -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(bgColor)
                                    .border(
                                        width = if (isToday && !isSelected) 1.dp else 0.dp,
                                        color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onDateSelected(currentDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
