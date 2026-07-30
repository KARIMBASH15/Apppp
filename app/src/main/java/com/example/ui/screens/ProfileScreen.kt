package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: StoreViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var savedSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(userProfile) {
        userProfile?.let {
            name = it.name
            phone = it.phone
            address = it.address
            notes = it.notes
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "بياناتي 👤",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = PrimaryDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "بياناتك تُحفظ تلقائياً وتُستخدم عند كل عملية شراء بدون إعادة إدخالها في كل مرة.",
            fontSize = 12.sp,
            color = TextMuted,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        savedSuccess = false
                    },
                    label = { Text("الاسم الكامل", fontSize = 12.sp) },
                    placeholder = { Text("محمد أحمد", fontSize = 12.sp, color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        savedSuccess = false
                    },
                    label = { Text("رقم الهاتف", fontSize = 12.sp) },
                    placeholder = { Text("01XXXXXXXXX", fontSize = 12.sp, color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        savedSuccess = false
                    },
                    label = { Text("العنوان بالتفصيل", fontSize = 12.sp) },
                    placeholder = { Text("المحافظة - المنطقة - الشارع - رقم المبنى", fontSize = 12.sp, color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        notes = it
                        savedSuccess = false
                    },
                    label = { Text("ملاحظات إضافية للمندوب (اختياري)", fontSize = 12.sp) },
                    placeholder = { Text("مثال: اتصل قبل الوصول...", fontSize = 12.sp, color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                if (savedSuccess) {
                    Text(
                        text = "✅ تم حفظ البيانات بنجاح!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()) {
                            viewModel.saveProfile(name, phone, address, notes)
                            savedSuccess = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = "حفظ",
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 6.dp)
                    )
                    Text(
                        text = "💾 حفظ البيانات",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
