package com.example.model

data class Flavor(
    val name: String,
    val colorHex: String
)

data class WholesaleTier(
    val minQty: Int,
    val unitPrice: Double
)

data class Product(
    val id: Int,
    val name: String,
    val catKey: String, // "milk", "cheese", "yogurt", "cream", "drinks", "market", "frozen", "butter"
    val catName: String,
    val desc: String,
    val images: List<String>,
    val weights: List<String>,
    val flavors: List<Flavor>,
    val basePrices: Map<String, Double>, // weight -> price
    val extraPrice: Map<String, Double> = emptyMap(), // flavor -> extra price
    val discount: String? = null,
    val badgeText: String? = null,
    val badgeColor: String? = null,
    val featured: Boolean = false,
    val ourProducts: Boolean = false,
    val selected: Boolean = false,
    val wholesaleTiers: List<WholesaleTier> = emptyList()
) {
    fun getMinPrice(): Double {
        var minP = Double.MAX_VALUE
        weights.forEach { w ->
            val bp = basePrices[w] ?: 0.0
            if (bp > 0 && bp < minP) {
                minP = bp
            }
        }
        return if (minP == Double.MAX_VALUE) 0.0 else minP
    }
}

data class CartItem(
    val id: Int = 0,
    val productId: Int,
    val name: String,
    val image: String,
    val weight: String,
    val flavor: String,
    val unitPrice: Double,
    val qty: Int
) {
    val totalPrice: Double get() = unitPrice * qty
}

enum class OrderStatus(val key: String, val labelAr: String, val stepIndex: Int) {
    RECEIVED("received", "تم استلام الطلب", 0),
    DELIVERING("delivering", "جاري توصيل الطلب", 1),
    DELIVERED("delivered", "تم التوصيل", 2);

    companion object {
        fun fromKey(key: String): OrderStatus {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: RECEIVED
        }
    }
}

data class Order(
    val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val notes: String,
    val itemsSummary: String,
    val subtotal: Double,
    val discount: Double,
    val promoCode: String?,
    val shippingPrice: Double?, // null if pending, else fixed amount
    val total: Double,
    val status: OrderStatus,
    val createdAtMillis: Long
)

data class UserProfile(
    val name: String,
    val phone: String,
    val address: String,
    val notes: String = "",
    val registeredAtMillis: Long = System.currentTimeMillis()
)

data class OrderGroup(
    val id: String,
    val name: String,
    val icon: String = "🗂️",
    val items: List<GroupItem>
)

data class GroupItem(
    val productId: Int,
    val name: String,
    val weight: String,
    val flavor: String,
    val qty: Int
)

data class StoreNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // "info", "offer", "urgent", "order"
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val targetType: String = "all", // "all", "customer", "registered"
    val targetPhone: String? = null,
    val linkType: String? = null, // "product", "category", "group", "none"
    val linkTargetId: String? = null
)

data class PromoCode(
    val code: String,
    val type: String, // "percent" or "fixed"
    val value: Double
)

data class CategoryInfo(
    val key: String,
    val name: String,
    val imageUrl: String,
    val isMain: Boolean = true
)
