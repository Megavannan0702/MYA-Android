package com.mya.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.TimetableResponse
import com.mya.attendance.ui.components.ErrorPane
import com.mya.attendance.ui.components.LoadingPane
import com.mya.attendance.ui.components.MyaCard
import com.mya.attendance.ui.components.MyaPrimaryButton
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun TimetableScreen(
    data: TimetableResponse?,
    busy: Boolean,
    error: String?,
    onLoad: () -> Unit,
    onSave: (Map<String, String>) -> Unit
) {
    LaunchedEffect(Unit) { onLoad() }

    val grid = remember(data) {
        mutableStateMapOf<String, String>().apply {
            data?.grid?.forEach { (k, v) -> put(k, v) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (data == null) {
            if (error != null) ErrorPane(error, onLoad) else LoadingPane()
            return@Column
        }

        MyaCard {
            Text("Weekly Timetable", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                if (data.canEdit) "Tap any cell to edit. Today's row is highlighted."
                else "Scroll horizontally to see all 7 periods. Today's row is highlighted.",
                color = MyaColors.Gray600,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Column {
                    // Header row
                    Row {
                        HeaderCell("DAY", 104.dp)
                        HeaderCell("P1", 84.dp)
                        HeaderCell("P2", 84.dp)
                        HeaderCell("BRK", 44.dp)
                        HeaderCell("P3", 84.dp)
                        HeaderCell("P4", 84.dp)
                        HeaderCell("P5", 84.dp)
                        HeaderCell("LUNCH", 52.dp)
                        HeaderCell("P6", 84.dp)
                        HeaderCell("P7", 84.dp)
                    }
                    data.days.forEach { d ->
                        val isToday = d == data.today
                        val rowBg = if (isToday) MyaColors.Gray100 else MyaColors.Salt
                        Row(modifier = Modifier.height(50.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .fillMaxHeight()
                                    .background(if (isToday) MyaColors.Pepper else Color(0xFFFAFBFC))
                                    .border(0.5.dp, MyaColors.Gray400)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    d.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isToday) Color.White else MyaColors.Pepper
                                )
                            }
                            PeriodCell("${d}1", grid, data.canEdit, rowBg)
                            PeriodCell("${d}2", grid, data.canEdit, rowBg)
                            BreakCell("B", 44.dp)
                            PeriodCell("${d}3", grid, data.canEdit, rowBg)
                            PeriodCell("${d}4", grid, data.canEdit, rowBg)
                            PeriodCell("${d}5", grid, data.canEdit, rowBg)
                            BreakCell("L", 52.dp)
                            PeriodCell("${d}6", grid, data.canEdit, rowBg)
                            PeriodCell("${d}7", grid, data.canEdit, rowBg)
                        }
                    }
                }
            }

            if (data.canEdit) {
                Spacer(Modifier.height(16.dp))
                MyaPrimaryButton(
                    text = "Save Timetable",
                    loading = busy,
                    onClick = { onSave(grid.toMap()) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .height(40.dp)
            .background(MyaColors.Gray100)
            .border(0.5.dp, MyaColors.Gray400),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MyaColors.Pepper)
    }
}

@Composable
private fun BreakCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(MyaColors.Gray200)
            .border(0.5.dp, MyaColors.Gray400),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MyaColors.Gray600)
    }
}

@Composable
private fun PeriodCell(
    key: String,
    grid: MutableMap<String, String>,
    canEdit: Boolean,
    bg: Color
) {
    val value = grid[key].orEmpty()
    Box(
        modifier = Modifier
            .width(84.dp)
            .fillMaxHeight()
            .background(bg)
            .border(0.5.dp, MyaColors.Gray400)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (canEdit) {
            BasicTextField(
                value = value,
                onValueChange = { grid[key] = it },
                textStyle = TextStyle(fontSize = 12.sp, color = MyaColors.Pepper, textAlign = TextAlign.Center),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(value, fontSize = 12.sp, color = MyaColors.Pepper, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}
