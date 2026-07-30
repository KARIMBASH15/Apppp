package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val name: String,
    val image: String,
    val weight: String,
    val flavor: String,
    val unitPrice: Double,
    val qty: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val notes: String,
    val itemsSummary: String,
    val subtotal: Double,
    val discount: Double,
    val promoCode: String?,
    val shippingPrice: Double?,
    val total: Double,
    val statusKey: String,
    val createdAtMillis: Long
)

@Entity(tableName = "user_profiles")
data class ProfileEntity(
    @PrimaryKey val phone: String,
    val name: String,
    val address: String,
    val notes: String,
    val registeredAtMillis: Long
)

@Entity(tableName = "order_groups")
data class GroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String,
    val itemsJson: String
)

@Entity(tableName = "store_notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val createdAtMillis: Long,
    val targetType: String,
    val targetPhone: String?,
    val linkType: String?,
    val linkTargetId: String?
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: Int,
    val addedAtMillis: Long = System.currentTimeMillis()
)
