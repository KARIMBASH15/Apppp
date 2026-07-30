package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.TextMuted
import com.example.viewmodel.StoreViewModel

@Composable
fun NotificationPermissionPromptDialog(
    viewModel: StoreViewModel
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    var showDialog by remember { mutableStateOf(viewModel.shouldPromptPermission()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Whether allowed or denied, remember choice so it NEVER prompts again!
        viewModel.checkAndSetPermissionPrompted()
        showDialog = false
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.checkAndSetPermissionPrompted()
                showDialog = false
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = "الإشعارات",
                    tint = AccentTeal,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "تفعيل إشعارات الطلبات 🔔",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "هل ترغب في استقبال إشعارات وتنبيهات فورية عند تغير حالة طلبك أو عند توفر عروض جديدة في متجر البان الدوار؟ (سيتم طلب الإذن مرة واحدة فقط ولن يتم إزعاجك مجدداً)",
                    fontSize = 13.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.checkAndSetPermissionPrompted()
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "سماح بالتنبيهات", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.checkAndSetPermissionPrompted()
                        showDialog = false
                    }
                ) {
                    Text(text = "لا شكراً", color = TextMuted)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}
