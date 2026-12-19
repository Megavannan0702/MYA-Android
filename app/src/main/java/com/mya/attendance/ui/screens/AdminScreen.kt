package com.mya.attendance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.AdminOverviewResponse
import com.mya.attendance.ui.components.*
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun AdminScreen(
    data: AdminOverviewResponse?,
    busy: Boolean,
    error: String?,
    onLoad: () -> Unit,
    onSaveSemester: (String, String) -> Unit,
    onAddUser: (role: String, username: String, name: String, password: String, deptId: Int?) -> Unit,
    onUpdateUser: (username: String, name: String, password: String) -> Unit,
    onDeleteUser: (username: String) -> Unit,
    onEditProfile: (username: String) -> Unit,
    onAddDepartment: (String) -> Unit,
    onDeleteDepartment: (Int) -> Unit,
    onOpenDepartment: (Int) -> Unit,
    onSaveStudentDepts: (Map<String, Int?>) -> Unit
) {
    LaunchedEffect(Unit) { onLoad() }

    var activeTab by remember { mutableStateOf("students") }
    var semStart by remember(data?.semStart) { mutableStateOf(data?.semStart ?: "2026-08-01") }
    var semEnd by remember(data?.semEnd) { mutableStateOf(data?.semEnd ?: "2026-11-30") }

    // Add student form
    var sId by remember { mutableStateOf("") }
    var sName by remember { mutableStateOf("") }
    var sPin by remember { mutableStateOf("") }
    var sDept by remember { mutableStateOf<Int?>(null) }

    // Add staff form
    var stId by remember { mutableStateOf("") }
    var stName by remember { mutableStateOf("") }
    var stPwd by remember { mutableStateOf("") }

    // Add dept form
    var newDept by remember { mutableStateOf("") }

    val deptAssignments = remember(data?.studentDepts, data?.students) {
        mutableStateMapOf<String, Int?>().apply {
            data?.students?.forEach { put(it.username, data.studentDepts[it.username]) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        if (data == null) {
            item { if (error != null) ErrorPane(error, onLoad) else LoadingPane() }
            return@LazyColumn
        }

        // Semester card
        item {
            MyaCard {
                Text("Semester Dates", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MyaDateField("Start", semStart, { semStart = it }, Modifier.weight(1f))
                    MyaDateField("End", semEnd, { semEnd = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                MyaPrimaryButton("Save Semester", loading = busy, onClick = { onSaveSemester(semStart, semEnd) }, modifier = Modifier.fillMaxWidth())
            }
        }

        // Tabs
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TabPill("Students (${data.students.size})", activeTab == "students", Modifier.weight(1f)) { activeTab = "students" }
                TabPill("Staff (${data.staff.size})", activeTab == "staff", Modifier.weight(1f)) { activeTab = "staff" }
                TabPill("Depts (${data.departments.size})", activeTab == "dept", Modifier.weight(1f)) { activeTab = "dept" }
            }
        }

        when (activeTab) {
            "students" -> {
                item {
                    MyaCard {
                        Text("Add Student", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(sId, { sId = it }, label = { Text("Roll No (e.g. CSE24029)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(sName, { sName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            sPin,
                            { if (it.length <= 4) sPin = it },
                            label = { Text("4-digit PIN") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        MyaPrimaryButton(
                            "Add Student",
                            loading = busy,
                            enabled = sId.isNotBlank() && sName.isNotBlank() && sPin.length == 4,
                            onClick = {
                                onAddUser("student", sId, sName, sPin, sDept ?: data.departments.firstOrNull()?.id)
                                sId = ""; sName = ""; sPin = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                items(data.students, key = { it.username }) { u ->
                    AdminUserCard(
                        username = u.username,
                        initialName = u.name,
                        initialPassword = u.password,
                        isStudent = true,
                        isRep = u.isRep,
                        onUpdate = { n, p -> onUpdateUser(u.username, n, p) },
                        onEditProfile = { onEditProfile(u.username) },
                        onDelete = { onDeleteUser(u.username) }
                    )
                }
            }
            "staff" -> {
                item {
                    MyaCard {
                        Text("Add Staff", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(stId, { stId = it }, label = { Text("Staff ID") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(stName, { stName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(stPwd, { stPwd = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.height(8.dp))
                        MyaPrimaryButton(
                            "Add Staff",
                            loading = busy,
                            enabled = stId.isNotBlank() && stName.isNotBlank() && stPwd.isNotBlank(),
                            onClick = {
                                onAddUser("staff", stId, stName, stPwd, null)
                                stId = ""; stName = ""; stPwd = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                items(data.staff, key = { it.username }) { u ->
                    AdminUserCard(
                        username = u.username,
                        initialName = u.name,
                        initialPassword = u.password,
                        isStudent = false,
                        isRep = false,
                        onUpdate = { n, p -> onUpdateUser(u.username, n, p) },
                        onEditProfile = { onEditProfile(u.username) },
                        onDelete = { onDeleteUser(u.username) }
                    )
                }
            }
            "dept" -> {
                item {
                    MyaCard {
                        Text("Add Department", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(newDept, { newDept = it }, label = { Text("Name (e.g. ECE)") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                            MyaPrimaryButton(
                                "Add",
                                enabled = newDept.isNotBlank(),
                                onClick = {
                                    onAddDepartment(newDept)
                                    newDept = ""
                                }
                            )
                        }
                    }
                }
                items(data.departments, key = { it.id }) { d ->
                    MyaCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(d.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${d.count} students", color = MyaColors.Gray600, fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MyaOutlineButton("View", onClick = { onOpenDepartment(d.id) })
                                TextButton(onClick = { onDeleteDepartment(d.id) }) {
                                    Text("Del", color = MyaColors.RedDark)
                                }
                            }
                        }
                    }
                }
                item {
                    MyaCard {
                        Text("Classify Students", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        data.students.forEachIndexed { idx, s ->
                            var expanded by remember { mutableStateOf(false) }
                            val chosenId = deptAssignments[s.username]
                            val chosenName = data.departments.firstOrNull { it.id == chosenId }?.name ?: "None"
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(s.username, fontSize = 12.sp, color = MyaColors.Gray600)
                                }
                                Box {
                                    MyaOutlineButton(chosenName, onClick = { expanded = true })
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        DropdownMenuItem(text = { Text("Not assigned") }, onClick = { deptAssignments[s.username] = null; expanded = false })
                                        data.departments.forEach { d ->
                                            DropdownMenuItem(text = { Text(d.name) }, onClick = { deptAssignments[s.username] = d.id; expanded = false })
                                        }
                                    }
                                }
                            }
                            if (idx < data.students.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
                        }
                        Spacer(Modifier.height(10.dp))
                        MyaPrimaryButton(
                            "Save Departments",
                            loading = busy,
                            onClick = { onSaveStudentDepts(deptAssignments.toMap()) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) MyaPrimaryButton(label, onClick = onClick, modifier = modifier)
    else MyaOutlineButton(label, onClick = onClick, modifier = modifier)
}

@Composable
private fun AdminUserCard(
    username: String,
    initialName: String,
    initialPassword: String,
    isStudent: Boolean,
    isRep: Boolean,
    onUpdate: (String, String) -> Unit,
    onEditProfile: () -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var pwd by remember(initialPassword) { mutableStateOf(initialPassword) }

    MyaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(username, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            if (isRep) MyaChip("Rep", MyaColors.GreenSoft, MyaColors.GreenDark, MyaColors.Green)
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            pwd,
            { if (!isStudent || it.length <= 4) pwd = it },
            label = { Text(if (isStudent) "4-digit PIN" else "Password") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = if (isStudent) KeyboardType.Number else KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MyaPrimaryButton("Update", onClick = { onUpdate(name, pwd) }, modifier = Modifier.weight(1f))
            MyaOutlineButton("Profile", onClick = onEditProfile, modifier = Modifier.weight(1f))
            TextButton(onClick = onDelete) { Text("Del", color = MyaColors.RedDark) }
        }
    }
}
