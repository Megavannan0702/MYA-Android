package com.mya.attendance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.AdminProfileResponse
import com.mya.attendance.ui.components.*

@Composable
fun AdminProfileEditScreen(
    username: String,
    data: AdminProfileResponse?,
    busy: Boolean,
    error: String?,
    onLoad: (String) -> Unit,
    onSave: (String, String, Map<String, String>) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(username) { onLoad(username) }

    var name by remember(data) { mutableStateOf(data?.user?.name.orEmpty()) }
    val values = remember(data) {
        mutableStateMapOf<String, String>().apply {
            data?.fields?.forEach { put(it.key, it.value) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (data == null) {
            if (error != null) ErrorPane(error) { onLoad(username) } else LoadingPane()
            return@Column
        }
        MyaCard {
            Text(
                "Edit profile: ${data.user.username} (${data.user.role.replaceFirstChar { it.uppercase() }})",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            data.fields.forEach { f ->
                Spacer(Modifier.height(8.dp))
                if (f.type == "date") {
                    MyaDateField(f.key, values[f.key].orEmpty(), { values[f.key] = it }, Modifier.fillMaxWidth())
                } else {
                    OutlinedTextField(
                        value = values[f.key].orEmpty(),
                        onValueChange = { values[f.key] = it },
                        label = { Text(f.key) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MyaPrimaryButton(
                    "Save Profile",
                    loading = busy,
                    onClick = { onSave(username, name, values.toMap()) },
                    modifier = Modifier.weight(1f)
                )
                MyaOutlineButton("Back", onClick = onBack, modifier = Modifier.weight(1f))
            }
        }
    }
}
