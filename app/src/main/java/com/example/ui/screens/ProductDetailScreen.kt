package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Product
import com.example.ui.components.ProductCardItem
import com.example.ui.theme.*
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    viewModel: StoreViewModel,
    onBackClick: () -> Unit,
    onNavigateToProduct: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isFavorite = favoriteIds.contains(product.id)

    var selectedWeight by remember { mutableStateOf(product.weights.firstOrNull() ?: "1 لتر") }
    var selectedFlavor by remember { mutableStateOf(product.flavors.firstOrNull()?.name ?: "سادة") }
    var quantity by remember { mutableIntStateOf(1) }

    val basePrice = (product.basePrices[selectedWeight] ?: 0.0) + (product.extraPrice[selectedFlavor] ?: 0.0)

    // Calculate volume wholesale discount if quantity reaches threshold
    val applicableWholesale = product.wholesaleTiers
        .filter { quantity >= it.minQty }
        .maxByOrNull { it.minQty }

    val unitPrice = applicableWholesale?.unitPrice ?: basePrice
    val totalPrice = unitPrice * quantity

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // Top Bar with Back and Share
        Surface(
            color = PrimaryNavy,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "رجوع",
                        tint = Color.White
                    )
                }

                Text(
                    text = product.catName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                IconButton(
                    onClick = {
                        val shareText = "🛍️ ${product.name}\n💰 السعر: ${totalPrice.toInt()} جنيه\nمتوفر في تطبيق البان الدوار!"
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة المنتج عبر"))
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة",
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp)
        ) {
            // Main Product Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color.White)
            ) {
                AsyncImage(
                    model = product.images.firstOrNull(),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentScale = ContentScale.Fit
                )

                // Favorite Toggle
                IconButton(
                    onClick = { viewModel.toggleFavorite(product.id) },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, BorderGray, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (isFavorite) DiscountRed else TextMuted
                    )
                }
            }

            // Product Details Surface
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = product.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = product.desc,
                        fontSize = 13.sp,
                        color = TextMuted,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weight Selection
                    Text(
                        text = "الوزن / الحجم",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        product.weights.forEach { weightOption ->
                            val isSelected = selectedWeight == weightOption
                            Surface(
                                onClick = { selectedWeight = weightOption },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryNavy else BackgroundLight,
                                border = BorderStroke(1.5.dp, if (isSelected) PrimaryNavy else BorderGray)
                            ) {
                                Text(
                                    text = weightOption,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextDark,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Flavor Selection
                    if (product.flavors.isNotEmpty()) {
                        Text(
                            text = "النكهة / الإضافة",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            product.flavors.forEach { flavorOption ->
                                val isSelected = selectedFlavor == flavorOption.name
                                Surface(
                                    onClick = { selectedFlavor = flavorOption.name },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) PrimaryNavy else BackgroundLight,
                                    border = BorderStroke(1.5.dp, if (isSelected) PrimaryNavy else BorderGray)
                                ) {
                                    Text(
                                        text = flavorOption.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else TextDark,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Wholesale discount info banner
                    if (product.wholesaleTiers.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AccentLightBlue,
                            border = BorderStroke(1.dp, PrimaryLight)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "🏷️ خيارات سعر الجملة عند زيادة الكمية:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDark
                                )
                                product.wholesaleTiers.forEach { tier ->
                                    Text(
                                        text = "• عند طلب ${tier.minQty}+ قطعة يحسب السعر بـ ${tier.unitPrice.toInt()} جنيه/قطعة",
                                        fontSize = 11.sp,
                                        color = SuccessGreen
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Price & Quantity Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "السعر الإجمالي",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "${totalPrice.toInt()} جنيه",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = PrimaryNavy
                            )
                        }

                        // Quantity Selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.5.dp, PrimaryNavy, RoundedCornerShape(10.dp))
                            ) {
                                Icon(imageVector = Icons.Filled.Remove, contentDescription = "إنقاص", tint = PrimaryNavy)
                            }

                            Text(
                                text = quantity.toString(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = TextDark
                            )

                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PrimaryNavy)
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "زيادة", tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Add To Cart Button
                    Button(
                        onClick = {
                            viewModel.addToCart(
                                product = product,
                                weight = selectedWeight,
                                flavor = selectedFlavor,
                                qty = quantity
                            )
                            onBackClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Text(
                            text = "🛒 أضف إلى السلة",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Similar Products Section
            val similarProducts = viewModel.allProducts.filter { it.catKey == product.catKey && it.id != product.id }
            if (similarProducts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "منتجات مشابهة 🛒",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(similarProducts) { simProd ->
                        ProductCardItem(
                            product = simProd,
                            isFavorite = favoriteIds.contains(simProd.id),
                            onFavoriteToggle = { viewModel.toggleFavorite(simProd.id) },
                            onQuickAdd = { viewModel.addToCart(simProd, simProd.weights.firstOrNull() ?: "1 لتر", simProd.flavors.firstOrNull()?.name ?: "سادة", 1) },
                            onClick = { onNavigateToProduct(simProd) }
                        )
                    }
                }
            }
        }
    }
}
