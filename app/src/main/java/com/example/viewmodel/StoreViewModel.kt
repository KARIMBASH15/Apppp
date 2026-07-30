package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultData
import com.example.data.repository.StoreRepository
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOption { DEFAULT, PRICE_ASC, PRICE_DESC, NAME_ASC }

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    val repository = StoreRepository(application.applicationContext)

    // Products
    val allProducts: List<Product> = repository.allProducts
    val categories: List<CategoryInfo> = repository.categories

    // Search & Filters for Category / Search view
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _priceMin = MutableStateFlow<Double?>(null)
    val priceMin = _priceMin.asStateFlow()

    private val _priceMax = MutableStateFlow<Double?>(null)
    val priceMax = _priceMax.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)
    val sortOption = _sortOption.asStateFlow()

    // Filtered Products Flow
    val filteredProducts: StateFlow<List<Product>> = combine(
        _searchQuery,
        _selectedCategory,
        _priceMin,
        _priceMax,
        _sortOption
    ) { query, categoryKey, minP, maxP, sort ->
        var list = allProducts

        if (categoryKey != null) {
            if (categoryKey == "__our_products__") {
                list = list.filter { it.ourProducts }
            } else {
                list = list.filter { it.catKey == categoryKey }
            }
        }

        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter { it.name.lowercase().contains(q) || it.desc.lowercase().contains(q) }
        }

        if (minP != null) {
            list = list.filter { it.getMinPrice() >= minP }
        }

        if (maxP != null) {
            list = list.filter { it.getMinPrice() <= maxP }
        }

        when (sort) {
            SortOption.PRICE_ASC -> list.sortedBy { it.getMinPrice() }
            SortOption.PRICE_DESC -> list.sortedByDescending { it.getMinPrice() }
            SortOption.NAME_ASC -> list.sortedBy { it.name }
            SortOption.DEFAULT -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allProducts)

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(categoryKey: String?) {
        _selectedCategory.value = categoryKey
    }

    fun setPriceFilter(minP: Double?, maxP: Double?) {
        _priceMin.value = minP
        _priceMax.value = maxP
    }

    fun setSortOption(sort: SortOption) {
        _sortOption.value = sort
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _priceMin.value = null
        _priceMax.value = null
        _sortOption.value = SortOption.DEFAULT
    }

    // Cart
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _appliedPromo = MutableStateFlow<PromoCode?>(null)
    val appliedPromo = _appliedPromo.asStateFlow()

    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartDiscount: StateFlow<Double> = combine(cartSubtotal, _appliedPromo) { subtotal, promo ->
        if (promo == null || subtotal <= 0) 0.0
        else if (promo.type == "percent") (subtotal * promo.value / 100.0)
        else minOf(promo.value, subtotal)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, cartDiscount) { sub, disc ->
        maxOf(0.0, sub - disc)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addToCart(product: Product, weight: String, flavor: String, qty: Int) {
        viewModelScope.launch {
            val basePrice = (product.basePrices[weight] ?: 0.0) + (product.extraPrice[flavor] ?: 0.0)
            repository.addToCart(
                productId = product.id,
                name = product.name,
                image = product.images.firstOrNull() ?: "",
                weight = weight,
                flavor = flavor,
                unitPrice = basePrice,
                qty = qty
            )
        }
    }

    fun removeFromCart(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
        }
    }

    fun applyPromoCode(code: String): Boolean {
        val uppercaseCode = code.trim().uppercase()
        val promo = DefaultData.PROMO_CODES[uppercaseCode]
        if (promo != null) {
            _appliedPromo.value = promo
            return true
        }
        return false
    }

    fun removePromoCode() {
        _appliedPromo.value = null
    }

    // Favorites
    val favoriteIds: StateFlow<Set<Int>> = repository.favoriteProductIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(productId)
        }
    }

    // User Profile
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveProfile(name: String, phone: String, address: String, notes: String) {
        viewModelScope.launch {
            repository.saveProfile(name, phone, address, notes)
        }
    }

    // Orders
    val orders: StateFlow<List<Order>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOrdersCount: StateFlow<Int> = orders.map { list ->
        list.count { it.status != OrderStatus.DELIVERED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun checkout(name: String, phone: String, address: String, notes: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val items = cartItems.value
            val sub = cartSubtotal.value
            val disc = cartDiscount.value
            val tot = cartTotal.value
            val promo = appliedPromo.value?.code

            repository.saveProfile(name, phone, address, notes)
            repository.placeOrder(
                customerName = name,
                customerPhone = phone,
                customerAddress = address,
                notes = notes,
                cartItems = items,
                subtotal = sub,
                discount = disc,
                promoCode = promo,
                shippingPrice = 20.0, // Fixed default delivery fee
                total = tot + 20.0
            )
            _appliedPromo.value = null
            onComplete()
        }
    }

    // Simulate Status Change for demonstration & testing order notification requirement
    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    // Reorder from past order
    fun reorderOrder(order: Order) {
        viewModelScope.launch {
            // Find products
            order.itemsSummary.split(" ، ").forEach { summary ->
                val prod = allProducts.firstOrNull { summary.contains(it.name) }
                if (prod != null) {
                    addToCart(
                        product = prod,
                        weight = prod.weights.firstOrNull() ?: "1 كيلو",
                        flavor = prod.flavors.firstOrNull()?.name ?: "سادة",
                        qty = 1
                    )
                }
            }
        }
    }

    // Groups (مجموعتي)
    val orderGroups: StateFlow<List<OrderGroup>> = repository.orderGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveGroup(id: String?, name: String, icon: String, items: List<GroupItem>) {
        viewModelScope.launch {
            repository.createOrUpdateGroup(id, name, icon, items)
        }
    }

    fun deleteGroup(id: String) {
        viewModelScope.launch {
            repository.deleteGroup(id)
        }
    }

    fun orderGroupNow(group: OrderGroup, onComplete: () -> Unit) {
        viewModelScope.launch {
            group.items.forEach { groupItem ->
                val prod = allProducts.firstOrNull { it.id == groupItem.productId }
                if (prod != null) {
                    addToCart(
                        product = prod,
                        weight = groupItem.weight,
                        flavor = groupItem.flavor,
                        qty = groupItem.qty
                    )
                }
            }
            onComplete()
        }
    }

    // Notifications
    val notifications: StateFlow<List<StoreNotification>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun markNotificationAsRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    // Single-time Notification Permission Handler
    fun checkAndSetPermissionPrompted() {
        repository.notificationHelper.setHasPromptedPermission()
    }

    fun shouldPromptPermission(): Boolean {
        return repository.notificationHelper.shouldPromptPermission()
    }
}
