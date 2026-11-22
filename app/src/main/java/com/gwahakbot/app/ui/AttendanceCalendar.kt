package com.gwahakbot.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

// 출석 달력: 이번 달을 달력으로 보여 주고, 도장을 찍은 날에 🐾 도장을 찍는다. 오늘은 테두리로 표시한다.
// stamps: 도장 찍은 날짜 목록(yyyy-MM-dd). 달력은 월 단위로 넘길 수 있다(이전 달 / 다음 달, 미래 달은 막는다).
@Composable
fun AttendanceCalendar(
    stamps: Set<String>,
    today: LocalDate,
    month: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
) {
    val firstDay = month.atDay(1)
    // 일요일 시작 칸 수: 월=1..일=7을 일=0..토=6으로
    val leadBlanks = firstDay.dayOfWeek.let { if (it == DayOfWeek.SUNDAY) 0 else it.value }
    val daysInMonth = month.lengthOfMonth()
    val stampCount = (1..daysInMonth).count { day -> month.atDay(day).toString() in stamps }
    val weekNames = androidx.compose.ui.res.stringArrayResource(com.gwahakbot.app.R.array.calendar_week_names)
    val cells: List<Int?> = List(leadBlanks) { null } + (1..daysInMonth).toList()
    val rows = cells.chunked(7).map { row -> row + List(7 - row.size) { null } }

    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                modifier = Modifier.clip(CircleShape).clickableSafe { onMonthChange(month.minusMonths(1)) }.padding(6.dp),
                fontSize = 26.sp,
            )
            Text(
                androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.calendar_year_month_format, month.year, month.monthValue),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            val isCurrent = month == YearMonth.from(today)
            Text(
                "›",
                modifier = Modifier.clip(CircleShape)
                    .clickableSafe(enabled = !isCurrent) { onMonthChange(month.plusMonths(1)) }
                    .padding(6.dp),
                fontSize = 18.sp,
                color = if (isCurrent) MaterialTheme.colorScheme.outlineVariant else Color.Unspecified,
            )
        }

        Row(Modifier.fillMaxWidth()) {
            weekNames.forEach { name ->
                Text(
                    name,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        rows.forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { day ->
                    Box(
                        Modifier.weight(1f).height(44.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day != null) {
                            val date = month.atDay(day)
                            val stamped = date.toString() in stamps
                            val isToday = date == today
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier.size(30.dp).clip(CircleShape)
                                        .then(if (isToday) Modifier.border(2.dp, Color(0xFF3FA877), CircleShape) else Modifier),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (stamped) {
                                        IconChip(com.gwahakbot.app.R.drawable.ic_mark_correct, 30.dp)
                                    } else {
                                        Text(
                                            day.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (date > today) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.profile_attendance_days, stampCount),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

// 달 넘기기 버튼: enabled가 false면 누를 수 없다.
private fun Modifier.clickableSafe(enabled: Boolean = true, onClick: () -> Unit): Modifier =
    if (enabled) this.then(Modifier.clickable { onClick() }) else this

@Composable
fun rememberAttendanceMonth(today: LocalDate): YearMonth = remember(today) { YearMonth.from(today) }
