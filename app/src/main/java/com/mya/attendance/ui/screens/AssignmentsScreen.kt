package com.mya.attendance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.AssignmentsResponse
import com.mya.attendance.data.model.UserInfo
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun AssignmentsScreen(
    user: UserInfo,
    data: AssignmentsResponse?,
    defaultDate: String,
    busy: Boolean,
    error: String?,
    onLoad: () -> Unit,
    onAddSubject: (String) -> Unit,
    onDeleteSubject: (Int) -> Unit,
    onAddAssignment: (Int, String, String) -> Unit,
    onDeleteAssignment: (Int) -> Unit,
    onOpenReview: (Int) -> Unit
) {
    var newSubject by remember { mutableStateOf("") }
    val draftTitles = remember { mutableStateMapOf<Int, String>() }
    val draftDates = remember { mutableStateMapOf<Int, String>() }

    LaunchedEffect(Unit) { onLoad() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        if (user.role == "staff") {
            item {
                MyaCard {
                    Text("Add Subject", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSubject,
                            onValueChange = { newSubject = it },
                            label = { Text("Subject name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        MyaPrimaryButton(
                            text = "Add",
                            loading = busy,
                            enabled = newSubject.isNotBlank(),
                            onClick = {
                                onAddSubject(newSubject)
                                newSubject = ""
                            }
                        )
                    }
                }
            }
        }

        if (data == null) {
            item { if (error != null) ErrorPane(error, onLoad) else LoadingPane() }
            return@LazyColumn
        }

        if (data.subjects.isEmpty()) {
            item { MyaCard { Text("No subjects yet.", color = MyaColors.Gray600) } }
        }

        items(data.subjects, key = { it.id }) { sub ->
            MyaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sub.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${sub.assignments.size}/4 assignments", color = MyaColors.Gray600, fontSize = 12.sp)
                    }
                    if (user.role == "staff") {
                        TextButton(onClick = { onDeleteSubject(sub.id) }) {
                            Text("Delete", color = MyaColors.RedDark)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))

                if (sub.assignments.isEmpty()) {
                    Text("No assignments created yet.", color = MyaColors.Gray600, fontSize = 13.sp)
                } else {
                    sub.assignments.forEachIndexed { idx, a ->
                        val overdue = a.dueDate < data.today
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("A${a.number}: ${a.title}", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "Due: ${a.dueDate}",
                                        fontSize = 12.sp,
                                        color = if (overdue) MyaColors.Red else MyaColors.Gray600
                                    )
                                }
                                if (user.role == "student") {
                                    MyaChip(
                                        text = if (a.mine) "Submitted" else "Not submitted",
                                        bg = if (a.mine) MyaColors.GreenSoft else MyaColors.RedSoft,
                                        fg = if (a.mine) MyaColors.GreenDark else MyaColors.RedDark,
                                        border = if (a.mine) MyaColors.Green else MyaColors.Red
                                    )
                                }
                            }
                            if (user.role != "student" || data.isRep) {
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Class submitted: ${a.done}/${data.totalStudents}", fontSize = 13.sp, color = MyaColors.Gray600)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MyaOutlineButton(
                                            text = if (data.isRep) "Mark" else "View",
                                            onClick = { onOpenReview(a.id) }
                                        )
                                        if (user.role == "staff") {
                                            TextButton(onClick = { onDeleteAssignment(a.id) }) {
                                                Text("Del", color = MyaColors.RedDark)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (idx < sub.assignments.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
                    }
                }

                if (user.role == "staff" && sub.assignments.size < 4) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MyaColors.Gray100)
                    Spacer(Modifier.height(10.dp))
                    val titleVal = draftTitles[sub.id].orEmpty()
                    val dateVal = draftDates[sub.id] ?: defaultDate
                    OutlinedTextField(
                        value = titleVal,
                        onValueChange = { draftTitles[sub.id] = it },
                        label = { Text("New assignment title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MyaDateField(
                            label = "Due date",
                            value = dateVal,
                            onDateSelected = { draftDates[sub.id] = it },
                            modifier = Modifier.weight(1f)
                        )
                        MyaPrimaryButton(
                            text = "Create",
                            enabled = titleVal.isNotBlank(),
                            onClick = {
                                onAddAssignment(sub.id, titleVal, dateVal)
                                draftTitles[sub.id] = ""
                            }
                        )
                    }
                }
            }
        }
    }
}
