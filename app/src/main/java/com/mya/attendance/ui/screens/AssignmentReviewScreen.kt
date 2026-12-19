package com.mya.attendance.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.AssignmentReviewResponse
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun AssignmentReviewScreen(
    assignmentId: Int,
    data: AssignmentReviewResponse?,
    busy: Boolean,
    error: String?,
    onLoad: (Int) -> Unit,
    onSave: (Int, Map<String, Boolean>) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(assignmentId) { onLoad(assignmentId) }

    val checks = remember(data) {
        mutableStateMapOf<String, Boolean>().apply {
            data?.students?.forEach { put(it.username, it.submitted) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        if (data == null) {
            item { if (error != null) ErrorPane(error) { onLoad(assignmentId) } else LoadingPane() }
            return@LazyColumn
        }

        val yesCount = checks.values.count { it }
        val noCount = checks.values.count { !it }

        item {
            MyaCard {
                Text(
                    "${data.assignment.subject} - A${data.assignment.number}: ${data.assignment.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text("Due: ${data.assignment.dueDate}", color = MyaColors.Gray600, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MyaChip("Submitted $yesCount", MyaColors.GreenSoft, MyaColors.GreenDark, MyaColors.Green)
                    MyaChip("Not submitted $noCount", MyaColors.RedSoft, MyaColors.RedDark, MyaColors.Red)
                }
                Spacer(Modifier.height(10.dp))
                if (data.canEdit) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MyaPrimaryButton("Select all", onClick = { checks.keys.forEach { checks[it] = true } }, modifier = Modifier.weight(1f))
                        MyaOutlineButton("Clear all", onClick = { checks.keys.forEach { checks[it] = false } }, modifier = Modifier.weight(1f))
                    }
                } else {
                    Text("View only. Only class representatives can edit submissions.", fontSize = 12.sp, color = MyaColors.Gray600)
                }
            }
        }

        items(data.students, key = { it.username }) { s ->
            val ok = checks[s.username] == true
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (ok) MyaColors.GreenSoft else MyaColors.RedSoft,
                border = BorderStroke(1.5.dp, if (ok) MyaColors.Green else MyaColors.Red)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.name, fontWeight = FontWeight.Bold)
                        Text(s.username, fontSize = 12.sp, color = MyaColors.Gray600)
                    }
                    MyaChip(
                        text = if (ok) "Submitted" else "Pending",
                        bg = MyaColors.Salt,
                        fg = if (ok) MyaColors.GreenDark else MyaColors.RedDark,
                        border = if (ok) MyaColors.Green else MyaColors.Red
                    )
                    if (data.canEdit) {
                        Spacer(Modifier.width(6.dp))
                        Checkbox(
                            checked = ok,
                            onCheckedChange = { checks[s.username] = it },
                            colors = CheckboxDefaults.colors(checkedColor = MyaColors.Green)
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (data.canEdit) {
                    MyaPrimaryButton(
                        text = "Save",
                        loading = busy,
                        onClick = { onSave(assignmentId, checks.toMap()) },
                        modifier = Modifier.weight(1f)
                    )
                }
                MyaOutlineButton("Back", onClick = onBack, modifier = Modifier.weight(1f))
            }
        }
    }
}
