package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.Product
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.AldwaarStoreTheme
import com.example.viewmodel.StoreViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AldwaarStoreTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {

                    val userProfile by viewModel.userProfile.collectAsState()
                    val cartCount by viewModel.cartItems.collectAsState()
                    val cartTotal by viewModel.cartTotal.collectAsState()
                    val favoriteIds by viewModel.favoriteIds.collectAsState()
                    val unreadNotifsCount by viewModel.unreadNotificationsCount.collectAsState()
                    val activeOrdersCount by viewModel.activeOrdersCount.collectAsState()

                    var currentRoute by remember { mutableStateOf("home") }
                    var selectedProductForDetail by remember { mutableStateOf<Product?>(null) }

                    // Notification Permission Dialog (Requested ONCE ONLY per requirement)
                    NotificationPermissionPromptDialog(viewModel = viewModel)

                    // First Visit Registration Dialog if profile is empty
                    if (userProfile == null) {
                        WelcomeRegistrationDialog(
                            onSave = { name, phone, address, notes ->
                                viewModel.saveProfile(name, phone, address, notes)
                            }
                        )
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            if (currentRoute != "product_detail") {
                                StoreTopBar(
                                    onFavoriteClick = { currentRoute = "favorites" },
                                    onNotificationClick = { currentRoute = "notifications" },
                                    favoriteCount = favoriteIds.size,
                                    unreadNotificationCount = unreadNotifsCount
                                )
                            }
                        },
                        bottomBar = {
                            if (currentRoute != "product_detail") {
                                StoreBottomBar(
                                    currentRoute = currentRoute,
                                    onNavigate = { route ->
                                        currentRoute = route
                                        if (route == "categories") {
                                            viewModel.setSelectedCategory(null)
                                        }
                                    },
                                    cartCount = cartCount.size,
                                    activeOrdersCount = activeOrdersCount
                                )
                            }
                        },
                        floatingActionButton = {
                            if (currentRoute != "cart" && currentRoute != "product_detail") {
                                FloatingCartButton(
                                    cartCount = cartCount.size,
                                    cartTotal = cartTotal,
                                    onClick = { currentRoute = "cart" }
                                )
                            }
                        }
                    ) { innerPadding ->

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentRoute) {
                                "home" -> {
                                    HomeScreen(
                                        viewModel = viewModel,
                                        onNavigateToCategory = { key ->
                                            currentRoute = "category_detail"
                                        },
                                        onNavigateToProduct = { prod ->
                                            selectedProductForDetail = prod
                                            currentRoute = "product_detail"
                                        },
                                        onNavigateToAllCategories = {
                                            currentRoute = "categories"
                                        }
                                    )
                                }

                                "categories" -> {
                                    CategoriesScreen(
                                        viewModel = viewModel,
                                        onCategoryClick = { key ->
                                            currentRoute = "category_detail"
                                        }
                                    )
                                }

                                "category_detail" -> {
                                    CategoryDetailScreen(
                                        viewModel = viewModel,
                                        onBackClick = { currentRoute = "home" },
                                        onProductClick = { prod ->
                                            selectedProductForDetail = prod
                                            currentRoute = "product_detail"
                                        }
                                    )
                                }

                                "product_detail" -> {
                                    selectedProductForDetail?.let { prod ->
                                        ProductDetailScreen(
                                            product = prod,
                                            viewModel = viewModel,
                                            onBackClick = { currentRoute = "home" },
                                            onNavigateToProduct = { nextProd ->
                                                selectedProductForDetail = nextProd
                                            }
                                        )
                                    }
                                }

                                "cart" -> {
                                    CartScreen(
                                        viewModel = viewModel,
                                        onNavigateToOrders = { currentRoute = "orders" }
                                    )
                                }

                                "profile" -> {
                                    ProfileScreen(viewModel = viewModel)
                                }

                                "orders" -> {
                                    OrdersScreen(
                                        viewModel = viewModel,
                                        onNavigateToCart = { currentRoute = "cart" }
                                    )
                                }

                                "notifications" -> {
                                    NotificationsScreen(
                                        viewModel = viewModel,
                                        onNavigateToCategory = { key ->
                                            currentRoute = "category_detail"
                                        }
                                    )
                                }

                                "favorites" -> {
                                    CategoryDetailScreen(
                                        viewModel = viewModel,
                                        onBackClick = { currentRoute = "home" },
                                        onProductClick = { prod ->
                                            selectedProductForDetail = prod
                                            currentRoute = "product_detail"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
