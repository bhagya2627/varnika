package com.example.data

import kotlinx.coroutines.flow.Flow

class VarnikaRepository(private val database: VarnikaDatabase) {
    private val userDao = database.userAccountDao()
    private val roomDao = database.reimaginedRoomDao()
    private val wishlistDao = database.wishlistItemDao()

    // --- User Profile Account Functions ---
    suspend fun getUserByEmail(email: String): UserAccount? {
        return userDao.getUserByEmail(email)
    }

    suspend fun registerUser(user: UserAccount): Boolean {
        // Double check if already registered
        val existing = userDao.getUserByEmail(user.email)
        if (existing != null) return false
        userDao.registerUser(user)
        return true
    }

    suspend fun updateProfile(user: UserAccount) {
        userDao.updateProfile(user)
    }

    // --- Saved Reimagined Room Projects ---
    fun getRoomsForUser(email: String): Flow<List<ReimaginedRoom>> {
        return roomDao.getRoomsForUser(email)
    }

    suspend fun saveRoom(room: ReimaginedRoom) {
        roomDao.saveRoom(room)
    }

    suspend fun deleteRoom(room: ReimaginedRoom) {
        roomDao.deleteRoom(room)
    }

    // --- Shopping Wishlist Functions ---
    fun getWishlistForUser(email: String): Flow<List<WishlistItem>> {
        return wishlistDao.getWishlistForUser(email)
    }

    suspend fun addToWishlist(item: WishlistItem) {
        wishlistDao.addToWishlist(item)
    }

    suspend fun removeFromWishlist(item: WishlistItem) {
        wishlistDao.removeFromWishlist(item)
    }

    suspend fun isItemInWishlist(email: String, name: String): Boolean {
        return wishlistDao.isItemInWishlist(email, name)
    }

    suspend fun removeByName(email: String, name: String) {
        wishlistDao.removeByName(email, name)
    }
}
