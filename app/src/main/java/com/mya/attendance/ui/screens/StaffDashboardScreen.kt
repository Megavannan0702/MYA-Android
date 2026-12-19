package com.mya.attendance.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.StaffAttendanceResponse
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun StaffDashboardScreen(
    data: StaffAttendanceResponse?,
    defaultDate: String,
    busy: Boolean,
    error: String?,
    onLoadDate: (String) -> Unit,
    onSave: (String, Map<String, String>) -> Unit
) {
    var selectedDate by remember { mutableStateOf(data?.date ?: defaultDate) }
    val marks = remember(data?.date, data?.students) {
        mutableStateMapOf<String, String>().apply {
            data?.students?.forEach { put(it.username, it.status) }
        }
    }

    LaunchedEffect(Unit) {
        if (data == null) onLoadDate(defaultDate)
    }
    LaunchedEffect(data?.date) {
        if (data != null) selectedDate = data.date
    }

    val presentCount = marks.values.count { it == "P" }
    val absentCount = marks.values.count { it == "A" }
    val unmarkedCount = marks.values.count { it != "P" && it != "A" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            MyaCard {
                Text("Mark Attendance", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MyaDateField(
                        label = "Date",
                        value = selectedDate,
                        onDateSelected = {
                            selectedDate = it
                            onLoadDate(it)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MyaOutlineButton("Load", onClick = { onLoadDate(selectedDate) })
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MyaPrimaryButton(
                        text = "All Present",
                        onClick = { marks.keys.forEach { marks[it] = "P" } },
                        modifier = Modifier.weight(1f)
                    )
                    MyaOutlineButton(
                        text = "All Absent",
                        onClick = { marks.keys.forEach { marks[it] = "A" } },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MyaChip("Present $presentCount", MyaColors.GreenSoft, MyaColors.GreenDark, MyaColors.Green)
                    MyaChip("Absent $absentCount", MyaColors.RedSoft, MyaColors.RedDark, MyaColors.Red)
                    MyaChip("Unmarked $unmarkedCount")
                }
            }
        }

        if (data == null) {
            item {
                if (error != null) ErrorPane(error) { onLoadDate(selectedDate) }
                else LoadingPane("Loading students...")
            }
            return@LazyColumn
        }

        items(data.students, key = { it.username }) { s ->
            val st = marks[s.username] ?: "-"
            val (bg, border) = when (st) {
                "P" -> MyaColors.GreenSoft to MyaColors.Green
                "A" -> MyaColors.RedSoft to MyaColors.Red
                else -> MyaColors.Salt to MyaColors.Gray200
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = BorderStroke(1.5.dp, border)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MyaColors.Pepper)
                            Text(
                                "${s.username}  |  Assignments: ${s.submittedCount}/${data.totalAssignments}",
                                fontSize = 12.sp,
                                color = MyaColors.Gray600
                            )
                        }
                        if (st == "P" || st == "A") {
                            MyaChip(
                                text = if (st == "P") "Present" else "Absent",
                                bg = if (st == "P") MyaColors.Green else MyaColors.Red,
                                fg = Color.White,
                                border = if (st == "P") MyaColors.Green else MyaColors.Red
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPickButton("Present", st == "P", MyaColors.Green, Modifier.weight(1f)) { marks[s.username] = "P" }
                        StatusPickButton("Absent", st == "A", MyaColors.Red, Modifier.weight(1f)) { marks[s.username] = "A" }
                        StatusPickButton("Clear", st == "-", MyaColors.Gray600, Modifier.weight(0.8f)) { marks[s.username] = "-" }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            MyaPrimaryButton(
                text = "Save Attendance",
                loading = busy,
                onClick = { onSave(selectedDate, marks.toMap()) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusPickButton(
    text: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.height(38.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
        ) {
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(38.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MyaColors.Gray200),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = MyaColors.Salt, contentColor = MyaColors.Pepper),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
        ) {
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
