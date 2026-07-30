package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CartItem
import com.example.ui.theme.*
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: StoreViewModel,
    onNavigateToOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val discount by viewModel.cartDiscount.collectAsState()
    val total by viewModel.cartTotal.collectAsState()
    val appliedPromo by viewModel.appliedPromo.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var promoCodeInput by remember { mutableStateOf("") }
    var promoError by remember { mutableStateOf(false) }

    var showCheckoutDialog by remember { mutableStateOf(false) }

    var customerName by remember { mutableStateOf(userProfile?.name ?: "") }
    var customerPhone by remember { mutableStateOf(userProfile?.phone ?: "") }
    var customerAddress by remember { mutableStateOf(userProfile?.address ?: "") }
    var customerNotes by remember { mutableStateOf(userProfile?.notes ?: "") }

    LaunchedEffect(userProfile) {
        userProfile?.let {
            customerName = it.name
            customerPhone = it.phone
            customerAddress = it.address
            customerNotes = it.notes
        }
    }

    val deliveryFee = 20.0
    val grandTotal = total + deliveryFee

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "سلة التسوق 🛒",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = PrimaryDark
            )

            if (cartItems.isNotEmpty()) {
                TextButton(
                    onClick = {
                        val itemsText = cartItems.joinToString("\n") {
                            "• ${it.name} (${it.weight} - ${it.flavor}) ×${it.qty} = ${it.totalPrice.toInt()}ج"
                        }
                        val shareText = "🛒 سلة مشترياتي من متجر البان الدوار:\n\n$itemsText\n\n💰 الإجمالي: ${grandTotal.toInt()} جنيه"
                        val intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(intent, "مشاركة السلة"))
                    }
                ) {
                    Text(text = "مشاركة السلة 📤", fontSize = 12.sp, color = PrimaryNavy)
                }
            }
        }

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "سلة فارغة",
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "السلة فارغة حالياً",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "أضف منتجات من الصفحة الرئيسية واستمتع بالتسوق!",
                        fontSize = 13.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cartItems) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = item.image,
                                contentDescription = item.name,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentLightBlue),
                                contentScale = ContentScale.Fit
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "${item.weight} • ${item.flavor} • الكمية: ${item.qty}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                                Text(
                                    text = "${item.totalPrice.toInt()} جنيه",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PrimaryNavy
                                )
                            }

                            IconButton(
                                onClick = { viewModel.removeFromCart(item.id) }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "حذف",
                                    tint = DiscountRed
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Promo Code Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = promoCodeInput,
                        onValueChange = {
                            promoCodeInput = it
                            promoError = false
                        },
                        placeholder = { Text("كود الخصم (مثال: WELCOME10)", fontSize = 12.sp, color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        isError = promoError,
                        enabled = appliedPromo == null,
                        singleLine = true
                    )

                    if (appliedPromo == null) {
                        Button(
                            onClick = {
                                val success = viewModel.applyPromoCode(promoCodeInput)
                                promoError = !success
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                        ) {
                            Text(text = "تطبيق", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.removePromoCode()
                                promoCodeInput = ""
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DiscountRed)
                        ) {
                            Text(text = "إلغاء", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Order Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 80.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    SummaryRow(label = "المجموع الفرعي", value = "${subtotal.toInt()} جنيه")

                    if (appliedPromo != null) {
                        SummaryRow(
                            label = "خصم الكود (${appliedPromo?.code})",
                            value = "-${discount.toInt()} جنيه",
                            valueColor = SuccessGreen
                        )
                    }

                    SummaryRow(label = "رسوم الشحن والتوصيل", value = "${deliveryFee.toInt()} جنيه")

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = BorderGray)

                    SummaryRow(
                        label = "الإجمالي النهائي",
                        value = "${grandTotal.toInt()} جنيه",
                        isTotal = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showCheckoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Text(
                            text = "إتمام الشراء 🛒",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    // Checkout Confirmation Dialog
    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = {
                Text(
                    text = "تأكيد الطلب 🛒",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = PrimaryNavy
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الإجمالي المطلوب: ${grandTotal.toInt()} جنيه",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("الاسم الكامل", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("رقم الهاتف", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = customerAddress,
                        onValueChange = { customerAddress = it },
                        label = { Text("العنوان بالتفصيل", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = customerNotes,
                        onValueChange = { customerNotes = it },
                        label = { Text("ملاحظات للمندوب (اختياري)", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customerName.isNotBlank() && customerPhone.isNotBlank() && customerAddress.isNotBlank()) {
                            viewModel.checkout(
                                name = customerName,
                                phone = customerPhone,
                                address = customerAddress,
                                notes = customerNotes,
                                onComplete = {
                                    showCheckoutDialog = false
                                    onNavigateToOrders()
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "تأكيد الطلب الآن", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text(text = "إلغاء", color = TextMuted)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isTotal: Boolean = false,
    valueColor: Color = TextDark
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isTotal) 15.sp else 12.sp,
            fontWeight = if (isTotal) FontWeight.Black else FontWeight.Normal,
            color = if (isTotal) PrimaryDark else TextMuted
        )

        Text(
            text = value,
            fontSize = if (isTotal) 16.sp else 13.sp,
            fontWeight = if (isTotal) FontWeight.Black else FontWeight.Bold,
            color = if (isTotal) PrimaryNavy else valueColor
        )
    }
}
