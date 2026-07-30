package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CategoryInfo
import com.example.model.Product
import com.example.ui.components.ProductCardItem
import com.example.ui.theme.*
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: StoreViewModel,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToProduct: (Product) -> Unit,
    onNavigateToAllCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val allProducts = viewModel.allProducts
    val categories = viewModel.categories
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 80.dp)
    ) {
        // Hero Banner Carousel
        HeroBanner()

        // Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                if (it.isNotBlank()) {
                    viewModel.setSearchQuery(it)
                    viewModel.setSelectedCategory(null)
                    onNavigateToCategory("search")
                }
            },
            placeholder = { Text("ابحث عن منتج...", fontSize = 13.sp, color = TextMuted) },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = "بحث", tint = TextMuted)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryLight,
                unfocusedBorderColor = BorderGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            singleLine = true
        )

        // Section: Our Products (منتجاتنا)
        val ourProducts = allProducts.filter { it.ourProducts }
        if (ourProducts.isNotEmpty()) {
            SectionHeader(
                title = "منتجاتنا 🏭",
                moreText = "شاهد المزيد",
                onMoreClick = {
                    viewModel.setSelectedCategory("__our_products__")
                    onNavigateToCategory("__our_products__")
                }
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ourProducts) { product ->
                    ProductCardItem(
                        product = product,
                        isFavorite = favoriteIds.contains(product.id),
                        onFavoriteToggle = { viewModel.toggleFavorite(product.id) },
                        onQuickAdd = { viewModel.addToCart(product, product.weights.firstOrNull() ?: "1 لتر", product.flavors.firstOrNull()?.name ?: "سادة", 1) },
                        onClick = { onNavigateToProduct(product) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section: Categories (الأقسام)
        SectionHeader(
            title = "الأقسام 🗂️",
            moreText = "كل الأقسام",
            onMoreClick = onNavigateToAllCategories
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.take(3).forEach { category ->
                CategoryTile(
                    category = category,
                    onClick = {
                        viewModel.setSelectedCategory(category.key)
                        onNavigateToCategory(category.key)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section: Featured Products (منتجات مميزة)
        val featured = allProducts.filter { it.featured }
        if (featured.isNotEmpty()) {
            SectionHeader(title = "⭐ منتجات مميزة")

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featured) { product ->
                    ProductCardItem(
                        product = product,
                        isFavorite = favoriteIds.contains(product.id),
                        onFavoriteToggle = { viewModel.toggleFavorite(product.id) },
                        onQuickAdd = { viewModel.addToCart(product, product.weights.firstOrNull() ?: "1 لتر", product.flavors.firstOrNull()?.name ?: "سادة", 1) },
                        onClick = { onNavigateToProduct(product) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section: Selected Products (منتجات مختارة)
        val selected = allProducts.filter { it.selected }
        if (selected.isNotEmpty()) {
            SectionHeader(title = "🎯 منتجات مختارة")

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                selected.chunked(2).forEach { rowProducts ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowProducts.forEach { product ->
                            Box(modifier = Modifier.weight(1f)) {
                                ProductCardItem(
                                    product = product,
                                    isFavorite = favoriteIds.contains(product.id),
                                    onFavoriteToggle = { viewModel.toggleFavorite(product.id) },
                                    onQuickAdd = { viewModel.addToCart(product, product.weights.firstOrNull() ?: "1 لتر", product.flavors.firstOrNull()?.name ?: "سادة", 1) },
                                    onClick = { onNavigateToProduct(product) },
                                    isWide = true
                                )
                            }
                        }
                        if (rowProducts.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PrimaryDark, PrimaryLight, AccentTeal)
                )
            )
    ) {
        AsyncImage(
            model = "https://images.unsplash.com/photo-1527153857715-3908f2bae5e8?w=800&auto=format&fit=crop",
            contentDescription = "Banner",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.45f
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GoldAccent
            ) {
                Text(
                    text = "منتجات طازجة يومياً 🥛",
                    color = PrimaryDark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "أنقى منتجات الألبان من مزارعنا إليك مباشرة",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "جودة عالية • أسعار ممتازة • توصيل سريع",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    moreText: String? = null,
    onMoreClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryNavy, GoldAccent)
                        )
                    )
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = PrimaryDark
            )
        }

        if (moreText != null && onMoreClick != null) {
            Surface(
                onClick = onMoreClick,
                shape = RoundedCornerShape(20.dp),
                color = AccentLightBlue,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = moreText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryNavy
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronLeft,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: CategoryInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = category.imageUrl,
                contentDescription = category.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, PrimaryDark.copy(alpha = 0.8f))
                        )
                    )
            )

            Text(
                text = category.name,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            )
        }
    }
}
