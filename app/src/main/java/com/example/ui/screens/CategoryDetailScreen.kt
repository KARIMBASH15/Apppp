package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.components.ProductCardItem
import com.example.ui.theme.*
import com.example.viewmodel.SortOption
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    viewModel: StoreViewModel,
    onBackClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategoryKey by viewModel.selectedCategory.collectAsState()
    val currentSort by viewModel.sortOption.collectAsState()

    val categoryName = when (selectedCategoryKey) {
        "__our_products__" -> "منتجاتنا 🏭"
        null -> "كل المنتجات"
        else -> viewModel.categories.firstOrNull { it.key == selectedCategoryKey }?.name ?: "القسم"
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Page Header
        Surface(
            color = PrimaryNavy,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    text = categoryName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Search Input inside category
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("ابحث في النتائج...", fontSize = 13.sp, color = TextMuted) },
                leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "بحث", tint = TextMuted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryLight,
                    unfocusedBorderColor = BorderGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true
            )

            // Sort Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = currentSort == SortOption.DEFAULT,
                    onClick = { viewModel.setSortOption(SortOption.DEFAULT) },
                    label = { Text("الافتراضي", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = currentSort == SortOption.PRICE_ASC,
                    onClick = { viewModel.setSortOption(SortOption.PRICE_ASC) },
                    label = { Text("الأقل سعراً", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = currentSort == SortOption.PRICE_DESC,
                    onClick = { viewModel.setSortOption(SortOption.PRICE_DESC) },
                    label = { Text("الأعلى سعراً", fontSize = 11.sp) }
                )
            }

            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد منتجات مطابقة للبحث",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredProducts) { product ->
                        ProductCardItem(
                            product = product,
                            isFavorite = favoriteIds.contains(product.id),
                            onFavoriteToggle = { viewModel.toggleFavorite(product.id) },
                            onQuickAdd = { viewModel.addToCart(product, product.weights.firstOrNull() ?: "1 لتر", product.flavors.firstOrNull()?.name ?: "سادة", 1) },
                            onClick = { onProductClick(product) },
                            isWide = true
                        )
                    }
                }
            }
        }
    }
}
