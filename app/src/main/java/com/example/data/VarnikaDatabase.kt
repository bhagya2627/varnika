package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: UserAccount)

    @Update
    suspend fun updateProfile(user: UserAccount)
}

@Dao
interface ReimaginedRoomDao {
    @Query("SELECT * FROM reimagined_rooms WHERE userEmail = :email ORDER BY timestamp DESC")
    fun getRoomsForUser(email: String): Flow<List<ReimaginedRoom>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRoom(room: ReimaginedRoom)

    @Delete
    suspend fun deleteRoom(room: ReimaginedRoom)
}

@Dao
interface WishlistItemDao {
    @Query("SELECT * FROM wishlist_items WHERE userEmail = :email ORDER BY id DESC")
    fun getWishlistForUser(email: String): Flow<List<WishlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWishlist(item: WishlistItem)

    @Delete
    suspend fun removeFromWishlist(item: WishlistItem)

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE userEmail = :email AND name = :name LIMIT 1)")
    suspend fun isItemInWishlist(email: String, name: String): Boolean

    @Query("DELETE FROM wishlist_items WHERE userEmail = :email AND name = :name")
    suspend fun removeByName(email: String, name: String)
}

@Database(entities = [UserAccount::class, ReimaginedRoom::class, WishlistItem::class], version = 1, exportSchema = false)
abstract class VarnikaDatabase : RoomDatabase() {
    abstract fun userAccountDao(): UserAccountDao
    abstract fun reimaginedRoomDao(): ReimaginedRoomDao
    abstract fun wishlistItemDao(): WishlistItemDao

    companion object {
        @Volatile
        private var INSTANCE: VarnikaDatabase? = null

        fun getDatabase(context: android.content.Context): VarnikaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VarnikaDatabase::class.java,
                    "varnika_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
