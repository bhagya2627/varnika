package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val stylePreference: String = "Japandi Classic",
    val budgetLevel: String = "Premium Luxury"
)

@Entity(tableName = "reimagined_rooms")
data class ReimaginedRoom(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val roomType: String, // Living Room, Bedroom, Dining, Office
    val selectedStyle: String, // Japandi, Mid-Century, Brutalist, Classic Luxury
    val inputImageResName: String, // drawable name or preset ID
    val outputImageResName: String, // reimagined preview drawable or placeholder
    val aiRecommendationText: String,
    val jsonShoppingItems: String, // Serialized shopping items list
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val name: String,
    val category: String, // Furniture, Lighting, Accessory, Textile
    val price: String,
    val description: String,
    val localImageRes: Int? = null,
    val purchaseUrl: String = "https://example.com/varnika-shop"
)

data class ShopItem(
    val name: String,
    val category: String,
    val price: String,
    val description: String,
    val placement: String,
    val imageRes: Int? = null
)
