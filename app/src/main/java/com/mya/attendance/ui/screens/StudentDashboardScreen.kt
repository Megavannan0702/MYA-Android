package com.mya.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.StudentDashboardResponse
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun StudentDashboardScreen(
    data: StudentDashboardResponse?,
    busy: Boolean,
    error: String?,
    onLoad: (String?) -> Unit
) {
    LaunchedEffect(Unit) {
        if (data == null) onLoad(null)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        if (data == null) {
            item {
                if (error != null) ErrorPane(error) { onLoad(null) }
                else LoadingPane("Loading attendance dashboard...")
            }
            return@LazyColumn
        }

        item {
            MyaCard {
                Text("Semester Attendance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${data.sem.pct}%",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (data.sem.pct < 75.0) MyaColors.Red else MyaColors.Pepper
                )
                MyaProgressBar(data.sem.pct)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${data.sem.present} / ${data.sem.total} days (${data.semStart} to ${data.semEnd})",
                    color = MyaColors.Gray600,
                    fontSize = 13.sp
                )
            }
        }

        item {
            MyaCard {
                Text(data.monthName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${data.sel.pct}%",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (data.sel.pct < 75.0) MyaColors.Red else MyaColors.Pepper
                )
                MyaProgressBar(data.sel.pct)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${data.sel.present} / ${data.sel.total} days",
                    color = MyaColors.Gray600,
                    fontSize = 13.sp
                )
            }
        }

        item {
            MyaCard {
                Text("Today", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(data.today, color = MyaColors.Gray600, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                if (data.periods.isEmpty()) {
                    Text("No class today.", color = MyaColors.Gray600)
                } else {
                    data.periods.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Period ${p.period}", color = MyaColors.Gray600, fontWeight = FontWeight.Medium)
                            Text(p.subject, fontWeight = FontWeight.SemiBold, color = MyaColors.Pepper)
                        }
                        if (idx < data.periods.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
                    }
                }
            }
        }

        // Calendar Card
        item {
            MyaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MyaOutlineButton("Prev", onClick = { onLoad(data.prevMonth) })
                    Text(data.monthName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    MyaOutlineButton("Next", onClick = { onLoad(data.nextMonth) })
                }
                Spacer(Modifier.height(14.dp))
                val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayLabels.forEach { d ->
                        Text(
                            d,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MyaColors.Gray600
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                data.weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { cell ->
                            if (cell == null) {
                                Box(modifier = Modifier.weight(1f).height(44.dp))
                            } else {
                                val (bg, fg) = when (cell.status) {
                                    "present" -> MyaColors.Green to Color.White
                                    "absent" -> MyaColors.Red to Color.White
                                    "off" -> MyaColors.Gray100 to MyaColors.Gray400
                                    else -> Color(0xFFF7F8FA) to MyaColors.Pepper
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${cell.day}", color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(MyaColors.Green, "Present")
                    LegendDot(MyaColors.Red, "Absent")
                    LegendDot(MyaColors.Gray200, "Not marked / Sun")
                }
            }
        }

        // Monthly Report Card
        item {
            MyaCard {
                Text("Monthly Report (Semester)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                data.months.forEachIndexed { idx, m ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLoad(m.key) }
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m.label, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${m.present}/${m.total}  (${m.pct}%)",
                                fontWeight = FontWeight.Bold,
                                color = if (m.pct < 75.0) MyaColors.Red else MyaColors.Pepper,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        MyaProgressBar(m.pct)
                    }
                    if (idx < data.months.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
                }
                Spacer(Modifier.height(6.dp))
                Text("Below 75% is shown in red.", color = MyaColors.Gray600, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = MyaColors.Gray600)
    }
}
