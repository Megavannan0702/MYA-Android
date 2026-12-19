package com.mya.attendance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.LeavesResponse
import com.mya.attendance.data.model.UserInfo
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun LeaveScreen(
    user: UserInfo,
    data: LeavesResponse?,
    defaultDate: String,
    busy: Boolean,
    error: String?,
    onLoad: () -> Unit,
    onApply: (String, String, String) -> Unit,
    onDecide: (Int, String) -> Unit
) {
    var fromDate by remember { mutableStateOf(defaultDate) }
    var toDate by remember { mutableStateOf(defaultDate) }
    var reason by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoad() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        if (user.role == "student") {
            item {
                MyaCard {
                    Text("Apply for Leave", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MyaDateField("From", fromDate, { fromDate = it }, Modifier.weight(1f))
                        MyaDateField("To", toDate, { toDate = it }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    MyaPrimaryButton(
                        text = "Submit Leave Request",
                        loading = busy,
                        enabled = reason.isNotBlank(),
                        onClick = {
                            onApply(fromDate, toDate, reason)
                            reason = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Text("Leave Requests", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
        }

        if (data == null) {
            item { if (error != null) ErrorPane(error, onLoad) else LoadingPane() }
            return@LazyColumn
        }

        if (data.leaves.isEmpty()) {
            item { MyaCard { Text("No leave requests yet.", color = MyaColors.Gray600) } }
        }

        items(data.leaves, key = { it.id }) { r ->
            val (bg, fg, border) = when (r.status) {
                "Approved" -> Triple(MyaColors.GreenSoft, MyaColors.GreenDark, MyaColors.Green)
                "Rejected" -> Triple(MyaColors.RedSoft, MyaColors.RedDark, MyaColors.Red)
                else -> Triple(MyaColors.Gray100, MyaColors.Pepper, MyaColors.Gray200)
            }
            MyaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(r.username, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    MyaChip(r.status, bg, fg, border)
                }
                Spacer(Modifier.height(4.dp))
                Text("${r.fromDate}  to  ${r.toDate}", fontSize = 13.sp, color = MyaColors.Gray600)
                Spacer(Modifier.height(6.dp))
                Text(r.reason, fontSize = 14.sp, color = MyaColors.Pepper)
                if (r.decidedBy.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Decided by: ${r.decidedBy}", fontSize = 12.sp, color = MyaColors.Gray600)
                }
                if (user.role != "student" && r.status == "Pending") {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MyaPrimaryButton(
                            text = "Approve",
                            onClick = { onDecide(r.id, "Approved") },
                            modifier = Modifier.weight(1f)
                        )
                        MyaOutlineButton(
                            text = "Reject",
                            onClick = { onDecide(r.id, "Rejected") },
                            borderColor = MyaColors.Red,
                            contentColor = MyaColors.RedDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
