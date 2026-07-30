package com.example.data.repository

import android.content.Context
import com.example.data.DefaultData
import com.example.data.local.AppDatabase
import com.example.data.local.CartEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.GroupEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ProfileEntity
import com.example.model.*
import com.example.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class StoreRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val profileDao = db.profileDao()
    private val groupDao = db.groupDao()
    private val notificationDao = db.notificationDao()
    private val favoriteDao = db.favoriteDao()

    val notificationHelper = NotificationHelper(context)
    private val repoScope = CoroutineScope(Dispatchers.IO)

    init {
        // Initialize default notifications if empty
        repoScope.launch {
            val notifications = notificationDao.getAllNotifications().first()
            if (notifications.isEmpty()) {
                DefaultData.DEFAULT_NOTIFICATIONS.forEach { notif ->
                    notificationDao.insertNotification(
                        NotificationEntity(
                            id = notif.id,
                            title = notif.title,
                            message = notif.message,
                            type = notif.type,
                            isRead = notif.isRead,
                            createdAtMillis = notif.createdAtMillis,
                            targetType = notif.targetType,
                            targetPhone = notif.targetPhone,
                            linkType = notif.linkType,
                            linkTargetId = notif.linkTargetId
                        )
                    )
                }
            }
        }
    }

    // Products Stream
    val allProducts: List<Product> = DefaultData.PRODUCTS
    val categories: List<CategoryInfo> = DefaultData.CATEGORIES

    // Cart Stream
    val cartItems: Flow<List<CartItem>> = cartDao.getAllCartItems().map { list ->
        list.map {
            CartItem(
                id = it.id,
                productId = it.productId,
                name = it.name,
                image = it.image,
                weight = it.weight,
                flavor = it.flavor,
                unitPrice = it.unitPrice,
                qty = it.qty
            )
        }
    }

    suspend fun addToCart(productId: Int, name: String, image: String, weight: String, flavor: String, unitPrice: Double, qty: Int) {
        cartDao.insertCartItem(
            CartEntity(
                productId = productId,
                name = name,
                image = image,
                weight = weight,
                flavor = flavor,
                unitPrice = unitPrice,
                qty = qty
            )
        )
    }

    suspend fun removeFromCart(cartItemId: Int) {
        cartDao.deleteCartItem(cartItemId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // Favorites Stream
    val favoriteProductIds: Flow<Set<Int>> = favoriteDao.getAllFavorites().map { list ->
        list.map { it.productId }.toSet()
    }

    suspend fun toggleFavorite(productId: Int) {
        if (favoriteDao.isFavorite(productId)) {
            favoriteDao.removeFavorite(productId)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(productId))
        }
    }

    // User Profile
    val userProfile: Flow<UserProfile?> = profileDao.getProfile().map { entity ->
        entity?.let {
            UserProfile(
                name = it.name,
                phone = it.phone,
                address = it.address,
                notes = it.notes,
                registeredAtMillis = it.registeredAtMillis
            )
        }
    }

    suspend fun saveProfile(name: String, phone: String, address: String, notes: String) {
        profileDao.saveProfile(
            ProfileEntity(
                phone = phone,
                name = name,
                address = address,
                notes = notes,
                registeredAtMillis = System.currentTimeMillis()
            )
        )
    }

    // Orders Stream
    val orders: Flow<List<Order>> = orderDao.getAllOrders().map { list ->
        list.map {
            Order(
                orderId = it.orderId,
                customerName = it.customerName,
                customerPhone = it.customerPhone,
                customerAddress = it.customerAddress,
                notes = it.notes,
                itemsSummary = it.itemsSummary,
                subtotal = it.subtotal,
                discount = it.discount,
                promoCode = it.promoCode,
                shippingPrice = it.shippingPrice,
                total = it.total,
                status = OrderStatus.fromKey(it.statusKey),
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        notes: String,
        cartItems: List<CartItem>,
        subtotal: Double,
        discount: Double,
        promoCode: String?,
        shippingPrice: Double?,
        total: Double
    ): Order {
        val orderId = "#" + (100000..999999).random()
        val itemsSummary = cartItems.joinToString(" ، ") { "${it.name} (${it.weight} - ${it.flavor}) ×${it.qty}" }

        val orderEntity = OrderEntity(
            orderId = orderId,
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            notes = notes,
            itemsSummary = itemsSummary,
            subtotal = subtotal,
            discount = discount,
            promoCode = promoCode,
            shippingPrice = shippingPrice,
            total = total,
            statusKey = OrderStatus.RECEIVED.key,
            createdAtMillis = System.currentTimeMillis()
        )

        orderDao.insertOrder(orderEntity)
        clearCart()

        // Create System Notification
        val notifTitle = "تم استلام طلبك $orderId 📦"
        val notifMsg = "تم جاري تجهيز الطلب بقيمة ${total.toInt()} جنيه. شكراً لتسوقك من متجر البان الدوار!"

        addNotification(
            title = notifTitle,
            message = notifMsg,
            type = "order",
            linkType = "none",
            linkTargetId = orderId
        )

        // Post System Native Notification
        notificationHelper.showSystemNotification(
            id = orderId.hashCode(),
            title = notifTitle,
            message = notifMsg
        )

        return Order(
            orderId = orderId,
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            notes = notes,
            itemsSummary = itemsSummary,
            subtotal = subtotal,
            discount = discount,
            promoCode = promoCode,
            shippingPrice = shippingPrice,
            total = total,
            status = OrderStatus.RECEIVED,
            createdAtMillis = orderEntity.createdAtMillis
        )
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus, shippingPrice: Double? = null) {
        val existing = orderDao.getOrderById(orderId) ?: return
        orderDao.updateOrderStatus(orderId, newStatus.key)

        shippingPrice?.let {
            orderDao.updateOrderShipping(orderId, it)
        }

        val statusText = when (newStatus) {
            OrderStatus.RECEIVED -> "تم استلام الطلب"
            OrderStatus.DELIVERING -> "جاري توصيل الطلب 🚚"
            OrderStatus.DELIVERED -> "تم تسليم الطلب بنجاح ✅"
        }

        val notifTitle = "تحديث طلبك $orderId: $statusText"
        val notifMsg = "تغيرت حالة الطلب $orderId إلى: $statusText."

        addNotification(
            title = notifTitle,
            message = notifMsg,
            type = "order",
            linkType = "none",
            linkTargetId = orderId
        )

        // Requirement: "واي اشعار او تغيير بحالة الاوردر ينذره باشعار فقط"
        notificationHelper.showSystemNotification(
            id = orderId.hashCode(),
            title = notifTitle,
            message = notifMsg
        )
    }

    // Groups (مجموعتي)
    val orderGroups: Flow<List<OrderGroup>> = groupDao.getAllGroups().map { list ->
        list.map { entity ->
            val items = mutableListOf<GroupItem>()
            try {
                val array = JSONArray(entity.itemsJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    items.add(
                        GroupItem(
                            productId = obj.optInt("productId"),
                            name = obj.optString("name"),
                            weight = obj.optString("weight"),
                            flavor = obj.optString("flavor"),
                            qty = obj.optInt("qty", 1)
                        )
                    )
                }
            } catch (_: Exception) {}

            OrderGroup(
                id = entity.id,
                name = entity.name,
                icon = entity.icon,
                items = items
            )
        }
    }

    suspend fun createOrUpdateGroup(id: String?, name: String, icon: String, items: List<GroupItem>) {
        val groupId = id ?: ("g_" + System.currentTimeMillis())
        val jsonArray = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("productId", item.productId)
                put("name", item.name)
                put("weight", item.weight)
                put("flavor", item.flavor)
                put("qty", item.qty)
            }
            jsonArray.put(obj)
        }

        groupDao.insertGroup(
            GroupEntity(
                id = groupId,
                name = name,
                icon = icon,
                itemsJson = jsonArray.toString()
            )
        )
    }

    suspend fun deleteGroup(id: String) {
        groupDao.deleteGroup(id)
    }

    // Notifications Stream
    val notifications: Flow<List<StoreNotification>> = notificationDao.getAllNotifications().map { list ->
        list.map {
            StoreNotification(
                id = it.id,
                title = it.title,
                message = it.message,
                type = it.type,
                isRead = it.isRead,
                createdAtMillis = it.createdAtMillis,
                targetType = it.targetType,
                targetPhone = it.targetPhone,
                linkType = it.linkType,
                linkTargetId = it.linkTargetId
            )
        }
    }

    suspend fun addNotification(
        title: String,
        message: String,
        type: String = "info",
        targetType: String = "all",
        targetPhone: String? = null,
        linkType: String? = null,
        linkTargetId: String? = null
    ) {
        val notifId = "n_" + System.currentTimeMillis()
        notificationDao.insertNotification(
            NotificationEntity(
                id = notifId,
                title = title,
                message = message,
                type = type,
                isRead = false,
                createdAtMillis = System.currentTimeMillis(),
                targetType = targetType,
                targetPhone = targetPhone,
                linkType = linkType,
                linkTargetId = linkTargetId
            )
        )
    }

    suspend fun markNotificationAsRead(id: String) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }
}
