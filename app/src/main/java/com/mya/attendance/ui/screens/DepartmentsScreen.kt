package com.mya.attendance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.DepartmentsResponse
import com.mya.attendance.data.model.DeptGroup
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun DepartmentsScreen(
    data: DepartmentsResponse?,
    error: String?,
    onLoad: () -> Unit,
    onOpenDept: (Int) -> Unit
) {
    LaunchedEffect(Unit) { onLoad() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text("Departments", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        if (data == null) {
            item { if (error != null) ErrorPane(error, onLoad) else LoadingPane() }
            return@LazyColumn
        }
        items(data.departments, key = { it.id }) { d ->
            MyaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(d.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("${d.count} students", color = MyaColors.Gray600, fontSize = 13.sp)
                    }
                    MyaOutlineButton("View", onClick = { onOpenDept(d.id) })
                }
            }
        }
    }
}

@Composable
fun DepartmentDetailScreen(
    deptId: Int,
    detail: DeptGroup?,
    error: String?,
    onLoad: (Int) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(deptId) { onLoad(deptId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        if (detail == null) {
            item { if (error != null) ErrorPane(error) { onLoad(deptId) } else LoadingPane() }
            return@LazyColumn
        }
        item {
            MyaCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(detail.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    MyaChip("${detail.count}")
                }
                Spacer(Modifier.height(10.dp))
                if (detail.students.isEmpty()) {
                    Text("No students in this department.", color = MyaColors.Gray600)
                } else {
                    detail.students.forEachIndexed { idx, s ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.name, fontWeight = FontWeight.SemiBold)
                                Text(s.username, fontSize = 12.sp, color = MyaColors.Gray600)
                            }
                            if (s.isRep) {
                                MyaChip("Rep", MyaColors.GreenSoft, MyaColors.GreenDark, MyaColors.Green)
                            }
                        }
                        if (idx < detail.students.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
                    }
                }
                Spacer(Modifier.height(14.dp))
                MyaOutlineButton("Back", onClick = onBack)
            }
        }
    }
}
