package com.mya.attendance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.RepsResponse
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun RepsScreen(
    data: RepsResponse?,
    busy: Boolean,
    error: String?,
    onLoad: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    LaunchedEffect(Unit) { onLoad() }

    val selectedMap = remember(data) {
        mutableStateMapOf<String, Boolean>().apply {
            data?.groups?.forEach { g ->
                g.students.forEach { put(it.username, it.isRep) }
            }
        }
    }
    var activeGroupId by remember(data) { mutableStateOf(data?.groups?.firstOrNull()?.id ?: 0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            MyaCard {
                Text("Class Representatives", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Choose a department and tick its representative. A representative handles only the students of their own department.",
                    color = MyaColors.Gray600,
                    fontSize = 13.sp
                )
            }
        }

        if (data == null) {
            item {
                if (error != null) ErrorPane(error, onLoad) else LoadingPane()
            }
            return@LazyColumn
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(data.groups) { g ->
                    val active = g.id == activeGroupId
                    if (active) {
                        MyaPrimaryButton("${g.name} (${g.count})", onClick = { activeGroupId = g.id })
                    } else {
                        MyaOutlineButton("${g.name} (${g.count})", onClick = { activeGroupId = g.id })
                    }
                }
            }
        }

        val currentGroup = data.groups.firstOrNull { it.id == activeGroupId } ?: data.groups.firstOrNull()
        item {
            MyaCard {
                Text(currentGroup?.name ?: "Department", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                val students = currentGroup?.students.orEmpty()
                if (students.isEmpty()) {
                    Text("No students in this department.", color = MyaColors.Gray600)
                } else {
                    students.forEachIndexed { idx, s ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, fontWeight = FontWeight.SemiBold)
                                Text(s.username, fontSize = 12.sp, color = MyaColors.Gray600)
                            }
                            Checkbox(
                                checked = selectedMap[s.username] == true,
                                onCheckedChange = { selectedMap[s.username] = it },
                                colors = CheckboxDefaults.colors(checkedColor = MyaColors.Pepper)
                            )
                        }
                        if (idx < students.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
                    }
                }
            }
        }

        item {
            MyaPrimaryButton(
                text = "Save Representatives",
                loading = busy,
                onClick = { onSave(selectedMap.filter { it.value }.keys.toList()) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
