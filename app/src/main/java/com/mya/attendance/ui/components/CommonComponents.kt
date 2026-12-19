package com.mya.attendance.ui.components

import android.app.DatePickerDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.ui.theme.MyaColors
import java.util.Calendar
import java.util.Locale

@Composable
fun MyaCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    borderColor: Color = MyaColors.Gray200,
    backgroundColor: Color = MyaColors.Salt,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun MyaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(min = 50.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MyaColors.Pepper,
            contentColor = MyaColors.Salt,
            disabledContainerColor = MyaColors.Gray400
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = MyaColors.Salt,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun MyaOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = MyaColors.Pepper,
    contentColor: Color = MyaColors.Pepper
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.5.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MyaColors.Salt,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun MyaProgressBar(pct: Double, modifier: Modifier = Modifier) {
    val target = (pct / 100.0).toFloat().coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 700),
        label = "progress"
    )
    val barColor = if (pct < 75.0) MyaColors.Red else MyaColors.Pepper
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MyaColors.Gray100)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(RoundedCornerShape(10.dp))
                .background(barColor)
        )
    }
}

@Composable
fun MyaChip(
    text: String,
    bg: Color = MyaColors.Gray100,
    fg: Color = MyaColors.Pepper,
    border: Color = MyaColors.Gray200
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

@Composable
fun MyaDateField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { showDatePicker(context, value, onDateSelected) }) {
                Icon(Icons.Default.CalendarToday, contentDescription = "Pick date")
            }
        },
        modifier = modifier.clickable { showDatePicker(context, value, onDateSelected) },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MyaColors.Pepper,
            unfocusedBorderColor = MyaColors.Gray200,
            focusedContainerColor = MyaColors.Salt,
            unfocusedContainerColor = MyaColors.Salt
        ),
        singleLine = true
    )
}

private fun showDatePicker(context: android.content.Context, currentIso: String, onPicked: (String) -> Unit) {
    val cal = Calendar.getInstance()
    val parts = currentIso.split("-")
    if (parts.size == 3) {
        val y = parts[0].toIntOrNull()
        val m = parts[1].toIntOrNull()
        val d = parts[2].toIntOrNull()
        if (y != null && m != null && d != null) {
            cal.set(y, m - 1, d)
        }
    }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            onPicked(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth))
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

@Composable
fun ReminderBanner(onMarkNow: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onMarkNow),
        shape = RoundedCornerShape(14.dp),
        color = MyaColors.Salt,
        border = BorderStroke(1.5.dp, MyaColors.Red)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MyaColors.Red)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Reminder", fontWeight = FontWeight.Bold, color = MyaColors.RedDark, fontSize = 13.sp)
                Text("Today's attendance is not marked yet. Tap to mark.", fontSize = 13.sp, color = MyaColors.Pepper)
            }
        }
    }
}

@Composable
fun LoadingPane(message: String = "Loading...") {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MyaColors.Pepper)
            Spacer(Modifier.height(12.dp))
            Text(message, color = MyaColors.Gray600, fontSize = 14.sp)
        }
    }
}

@Composable
fun ErrorPane(message: String, onRetry: () -> Unit) {
    MyaCard(borderColor = MyaColors.Red) {
        Text("Something went wrong", fontWeight = FontWeight.Bold, color = MyaColors.RedDark)
        Spacer(Modifier.height(6.dp))
        Text(message, color = MyaColors.Gray600, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        MyaOutlineButton("Retry", onClick = onRetry)
    }
}
