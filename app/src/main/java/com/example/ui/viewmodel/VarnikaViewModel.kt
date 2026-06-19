package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiClient
import com.example.network.ReimaginedDesignResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScreenState {
    object Landing : ScreenState()
    object Login : ScreenState()
    object Register : ScreenState()
    object ForgotPassword : ScreenState()
    object Dashboard : ScreenState()
}

class VarnikaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: VarnikaRepository

    // Global navigation/screen router state representation
    var currentScreen by mutableStateOf<ScreenState>(ScreenState.Landing)
        private set

    // Current Authentication Details
    var loggedInEmail by mutableStateOf("")
        private set
    var loggedInName by mutableStateOf("")
        private set
    var defaultStylePreference by mutableStateOf("Japandi")
        private set

    // Shared flows responding to active email changes
    private val activeUserEmailFlow = MutableStateFlow("")

    val savedRoomsState: StateFlow<List<ReimaginedRoom>>
    val wishlistState: StateFlow<List<WishlistItem>>

    init {
        val database = VarnikaDatabase.getDatabase(application)
        repository = VarnikaRepository(database)

        // Reactive stream listening to saved design project states
        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        savedRoomsState = activeUserEmailFlow.flatMapLatest { email ->
            if (email.isEmpty()) flowOf(emptyList()) else repository.getRoomsForUser(email)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Reactive stream listening to saved interior wishlist items
        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        wishlistState = activeUserEmailFlow.flatMapLatest { email ->
            if (email.isEmpty()) flowOf(emptyList()) else repository.getWishlistForUser(email)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun navigateTo(screen: ScreenState) {
        currentScreen = screen
    }

    // --- Authentication Actions (SQLite local validation) ---
    suspend fun checkCredentials(email: String, passwordRaw: String): Boolean {
        val emailQuery = email.lowercase().trim()
        val user = repository.getUserByEmail(emailQuery) ?: return false
        // Basic match (use hashing or clear mapping in prototype client directories)
        val valid = user.passwordHash == passwordRaw
        if (valid) {
            loggedInEmail = user.email
            loggedInName = user.fullName
            defaultStylePreference = user.stylePreference
            activeUserEmailFlow.value = user.email
        }
        return valid
    }

    suspend fun registerNewUser(name: String, email: String, passHex: String, style: String, budget: String): Boolean {
        val emailQuery = email.lowercase().trim()
        val account = UserAccount(
            email = emailQuery,
            passwordHash = passHex,
            fullName = name,
            stylePreference = style,
            budgetLevel = budget
        )
        return repository.registerUser(account)
    }

    fun doLogout() {
        loggedInEmail = ""
        loggedInName = ""
        activeUserEmailFlow.value = ""
        navigateTo(ScreenState.Landing)
    }

    // --- Saved Design Project Actions ---
    fun saveRoomProject(project: ReimaginedRoom) {
        viewModelScope.launch {
            repository.saveRoom(project)
        }
    }

    fun deleteRoomProject(project: ReimaginedRoom) {
        viewModelScope.launch {
            repository.deleteRoom(project)
        }
    }

    // --- Shopping Wishlist Actions ---
    fun addToWishlist(shopItem: ShopItem) {
        viewModelScope.launch {
            val item = WishlistItem(
                userEmail = loggedInEmail,
                name = shopItem.name,
                category = shopItem.category,
                price = shopItem.price,
                description = shopItem.description
            )
            repository.addToWishlist(item)
        }
    }

    fun removeFromWishlist(name: String) {
        viewModelScope.launch {
            repository.removeByName(loggedInEmail, name)
        }
    }

    suspend fun isItemInWishlist(name: String): Boolean {
        return repository.isItemInWishlist(loggedInEmail, name)
    }

    // --- Server-Side Gemini API Query Trigger ---
    suspend fun queryGeminiRedesign(roomType: String, style: String): ReimaginedDesignResult {
        return GeminiClient.reimagineRoom(roomType, style)
    }
}
