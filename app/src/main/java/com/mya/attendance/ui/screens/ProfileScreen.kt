package com.mya.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mya.attendance.data.model.ProfileResponse
import com.mya.attendance.ui.components.ErrorPane
import com.mya.attendance.ui.components.LoadingPane
import com.mya.attendance.ui.components.MyaCard
import com.mya.attendance.ui.theme.MyaColors

@Composable
fun ProfileScreen(
    data: ProfileResponse?,
    error: String?,
    onLoad: () -> Unit
) {
    LaunchedEffect(Unit) { onLoad() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (data == null) {
            if (error != null) ErrorPane(error, onLoad) else LoadingPane()
            return@Column
        }
        MyaCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MyaColors.Gray100)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MyaColors.Gray600)
            }
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MyaColors.Gray100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MyaColors.Gray400,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            data.fields.forEachIndexed { idx, f ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(f.label, modifier = Modifier.weight(0.42f), color = MyaColors.Gray600, fontSize = 13.sp)
                    Text(f.value, modifier = Modifier.weight(0.58f), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MyaColors.Pepper)
                }
                if (idx < data.fields.lastIndex) HorizontalDivider(color = MyaColors.Gray100)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Profile details are managed by the admin. View only.",
                fontSize = 12.sp,
                color = MyaColors.Gray600
            )
        }
    }
}
