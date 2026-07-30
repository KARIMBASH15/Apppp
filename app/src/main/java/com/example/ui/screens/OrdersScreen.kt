package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GroupItem
import com.example.model.Order
import com.example.model.OrderGroup
import com.example.model.OrderStatus
import com.example.ui.theme.*
import com.example.viewmodel.StoreViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    viewModel: StoreViewModel,
    onNavigateToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val orderGroups by viewModel.orderGroups.collectAsState()

    var activeTab by remember { mutableIntStateOf(0) } // 0: New, 1: Past, 2: Groups

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var groupNameInput by remember { mutableStateOf("") }
    var groupIconInput by remember { mutableStateOf("🗂️") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "طلباتي 📦",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = PrimaryDark,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Orders Navigation Tabs
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = BackgroundLight,
            contentColor = PrimaryNavy,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = PrimaryNavy
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("🆕 طلبات جديدة", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("📜 طلبات سابقة", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("🗂️ مجموعتي", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
        }

        when (activeTab) {
            0 -> {
                // New / Active Orders
                val activeOrders = orders.filter { it.status != OrderStatus.DELIVERED }
                if (activeOrders.isEmpty()) {
                    EmptyStateView("لا توجد طلبات جديدة حالياً", "أطلب الآن وتتبع شحنتك لحظة بلحظة!")
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(activeOrders) { order ->
                            OrderCardItem(
                                order = order,
                                isPast = false,
                                onAdvanceStatus = { nextStatus ->
                                    viewModel.updateOrderStatus(order.orderId, nextStatus)
                                },
                                onReorder = {}
                            )
                        }
                    }
                }
            }

            1 -> {
                // Past / Delivered Orders
                val pastOrders = orders.filter { it.status == OrderStatus.DELIVERED }
                if (pastOrders.isEmpty()) {
                    EmptyStateView("لا توجد طلبات سابقة", "جميع طلباتك المكتملة ستظهر هنا.")
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(pastOrders) { order ->
                            OrderCardItem(
                                order = order,
                                isPast = true,
                                onAdvanceStatus = {},
                                onReorder = {
                                    viewModel.reorderOrder(order)
                                    onNavigateToCart()
                                }
                            )
                        }
                    }
                }
            }

            2 -> {
                // Groups (مجموعتي)
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Button(
                        onClick = { showCreateGroupDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Text(text = "➕ إنشاء مجموعة جديدة", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    if (orderGroups.isEmpty()) {
                        EmptyStateView("لا توجد مجموعات بعد", "أنشئ مجموعة مثل 'طلبات الأسبوع' واطلبها بضغطة واحدة!")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(orderGroups) { group ->
                                GroupCardItem(
                                    group = group,
                                    onOrderNow = {
                                        viewModel.orderGroupNow(group) {
                                            onNavigateToCart()
                                        }
                                    },
                                    onDelete = {
                                        viewModel.deleteGroup(group.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Group Dialog
    if (showCreateGroupDialog) {
        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            title = { Text("إنشاء مجموعة جديدة 🗂️", fontSize = 18.sp, fontWeight = FontWeight.Black, color = PrimaryNavy) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = groupNameInput,
                        onValueChange = { groupNameInput = it },
                        label = { Text("اسم المجموعة (مثال: طلبات الأسبوع)", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Text("اختر أيقونة:", fontSize = 12.sp, color = TextMuted)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("🗂️", "🗓️", "🛒", "🏠", "💪", "🎁").forEach { icon ->
                            FilterChip(
                                selected = groupIconInput == icon,
                                onClick = { groupIconInput = icon },
                                label = { Text(icon, fontSize = 16.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (groupNameInput.isNotBlank()) {
                            viewModel.saveGroup(null, groupNameInput, groupIconInput, emptyList())
                            groupNameInput = ""
                            showCreateGroupDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حفظ", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroupDialog = false }) {
                    Text("إلغاء", color = TextMuted)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

@Composable
private fun OrderCardItem(
    order: Order,
    isPast: Boolean,
    onAdvanceStatus: (OrderStatus) -> Unit,
    onReorder: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "طلب ${order.orderId}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = PrimaryNavy
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (order.status) {
                        OrderStatus.RECEIVED -> GoldLight
                        OrderStatus.DELIVERING -> AccentLightBlue
                        OrderStatus.DELIVERED -> AccentLightBlue
                    }
                ) {
                    Text(
                        text = order.status.labelAr,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (order.status) {
                            OrderStatus.RECEIVED -> GoldAccent
                            OrderStatus.DELIVERING -> PrimaryLight
                            OrderStatus.DELIVERED -> SuccessGreen
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = order.itemsSummary,
                fontSize = 12.sp,
                color = TextMuted,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Order Tracking Stepper (for active orders)
            if (!isPast) {
                OrderTrackingStepper(currentStatus = order.status)

                Spacer(modifier = Modifier.height(10.dp))

                // Status advancement simulator button (to test order status change native system notification)
                if (order.status != OrderStatus.DELIVERED) {
                    val nextStatus = when (order.status) {
                        OrderStatus.RECEIVED -> OrderStatus.DELIVERING
                        OrderStatus.DELIVERING -> OrderStatus.DELIVERED
                        OrderStatus.DELIVERED -> OrderStatus.DELIVERED
                    }

                    TextButton(
                        onClick = { onAdvanceStatus(nextStatus) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = "⚡ تحديث الحالة إلى: ${nextStatus.labelAr}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryLight
                        )
                    }
                }
            }

            Divider(color = BorderGray, modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الإجمالي: ${order.total.toInt()} جنيه",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = PrimaryNavy
                    )
                    Text(
                        text = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale("ar")).format(Date(order.createdAtMillis)),
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                if (isPast) {
                    Button(
                        onClick = onReorder,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Text(text = "🔁 إعادة الطلب", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingStepper(currentStatus: OrderStatus) {
    val steps = listOf(OrderStatus.RECEIVED, OrderStatus.DELIVERING, OrderStatus.DELIVERED)
    val currentIndex = currentStatus.stepIndex

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, status ->
            val isDone = index <= currentIndex

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isDone) PrimaryNavy else BorderGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Filled.Check else Icons.Filled.Circle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = when (status) {
                        OrderStatus.RECEIVED -> "تم الاستلام"
                        OrderStatus.DELIVERING -> "جاري التوصيل"
                        OrderStatus.DELIVERED -> "تم التسليم"
                    },
                    fontSize = 9.sp,
                    fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                    color = if (isDone) PrimaryNavy else TextMuted
                )
            }
        }
    }
}

@Composable
private fun GroupCardItem(
    group: OrderGroup,
    onOrderNow: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = group.icon, fontSize = 24.sp)
                    Text(
                        text = group.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "حذف", tint = DiscountRed)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onOrderNow,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal)
            ) {
                Text(text = "🛒 طلب هذه المجموعة بضغطة واحدة", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun EmptyStateView(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
