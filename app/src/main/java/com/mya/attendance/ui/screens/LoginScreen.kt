package com.mya.attendance.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.R
import com.mya.attendance.ui.components.MyaChip
import com.mya.attendance.ui.components.MyaOutlineButton
import com.mya.attendance.ui.components.MyaPrimaryButton
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun LoginScreen(
    demoMode: Boolean,
    serverUrl: String,
    busy: Boolean,
    error: String?,
    onSaveConnection: (Boolean, String) -> Unit,
    onTestServer: (String) -> Unit,
    onLogin: (username: String, password: String, role: String) -> Unit
) {
    var role by remember { mutableStateOf("student") }
    var username by remember { mutableStateOf(if (demoMode) "CSE24001" else "") }
    var password by remember { mutableStateOf(if (demoMode) "1234" else "") }
    var showPw by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }

    val roles = listOf("student" to "Student", "staff" to "Staff", "admin" to "Admin")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MyaColors.Bg)
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MyaColors.Salt,
                shadowElevation = 6.dp
            ) {
                Column {
                    Image(
                        painter = painterResource(R.drawable.logo_banner),
                        contentDescription = "Make Your Attendance",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(androidx.compose.ui.graphics.Color.Black)
                    )

                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sign in", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MyaColors.Pepper)
                            MyaChip(
                                text = if (demoMode) "Demo Mode" else "Live Server",
                                bg = if (demoMode) MyaColors.Gray100 else MyaColors.GreenSoft,
                                fg = if (demoMode) MyaColors.Pepper else MyaColors.GreenDark,
                                border = if (demoMode) MyaColors.Gray200 else MyaColors.Green
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Welcome back, please login to continue",
                            color = MyaColors.Gray600,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(18.dp))

                        // Segmented Role Picker (Student / Staff / Admin)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MyaColors.Gray100)
                                .padding(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            roles.forEach { (key, label) ->
                                val selected = role == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) MyaColors.Pepper else MyaColors.Gray100)
                                        .clickable {
                                            role = key
                                            if (demoMode) {
                                                when (key) {
                                                    "student" -> { username = "CSE24001"; password = "1234" }
                                                    "staff" -> { username = "STF001"; password = "staff@123" }
                                                    "admin" -> { username = "admin"; password = "admin@123" }
                                                }
                                            }
                                        }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        label,
                                        color = if (selected) MyaColors.Salt else MyaColors.Gray600,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("ID / Roll Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MyaColors.Pepper,
                                unfocusedBorderColor = MyaColors.Gray200
                            )
                        )
                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (role == "student") KeyboardType.NumberPassword else KeyboardType.Password
                            ),
                            trailingIcon = {
                                IconButton(onClick = { showPw = !showPw }) {
                                    Icon(
                                        if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MyaColors.Pepper,
                                unfocusedBorderColor = MyaColors.Gray200
                            )
                        )

                        if (!error.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(error, color = MyaColors.RedDark, fontSize = 13.sp)
                        }

                        Spacer(Modifier.height(18.dp))
                        MyaPrimaryButton(
                            text = "Login ->",
                            loading = busy,
                            enabled = username.isNotBlank() && password.isNotBlank(),
                            onClick = { onLogin(username, password, role) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(14.dp))
                        TextButton(
                            onClick = { showServerDialog = true },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Default.Cloud, contentDescription = null, tint = MyaColors.Gray600, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (demoMode) "Connect Live Server (Vercel)" else "Server: $serverUrl",
                                color = MyaColors.Gray600,
                                fontSize = 13.sp
                            )
                        }

                        if (demoMode) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Offline Demo active (no server needed).\nStudent Rep: CSE24001 / 1234 | Staff: STF001 / staff@123 | Admin: admin / admin@123",
                                color = MyaColors.Gray400,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showServerDialog) {
        ServerConfigDialog(
            initialDemo = demoMode,
            initialUrl = serverUrl,
            onDismiss = { showServerDialog = false },
            onTest = onTestServer,
            onSave = { d, u ->
                onSaveConnection(d, u)
                showServerDialog = false
                if (d) {
                    when (role) {
                        "student" -> { username = "CSE24001"; password = "1234" }
                        "staff" -> { username = "STF001"; password = "staff@123" }
                        "admin" -> { username = "admin"; password = "admin@123" }
                    }
                }
            }
        )
    }
}

@Composable
private fun ServerConfigDialog(
    initialDemo: Boolean,
    initialUrl: String,
    onDismiss: () -> Unit,
    onTest: (String) -> Unit,
    onSave: (Boolean, String) -> Unit
) {
    var useDemo by remember { mutableStateOf(initialDemo) }
    var url by remember { mutableStateOf(initialUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Server Connection", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Offline Demo Mode", fontWeight = FontWeight.SemiBold)
                        Text("Use built-in sample college data", fontSize = 12.sp, color = MyaColors.Gray600)
                    }
                    Switch(checked = useDemo, onCheckedChange = { useDemo = it })
                }
                if (!useDemo) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Backend HTTPS URL") },
                        placeholder = { Text("https://your-app.vercel.app") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    MyaOutlineButton(
                        text = "Test /api/health",
                        onClick = { onTest(url) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Release builds require HTTPS (Vercel). Debug builds also support local Wi-Fi http://192.168.x.x:5000.",
                        fontSize = 11.sp,
                        color = MyaColors.Gray600
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(useDemo, url) }) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
