package com.example.nexus.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.nexus.data.model.User
import com.example.nexus.data.model.UserRole

object SessionManager {

    var currentUser by mutableStateOf<User?>(null)
        private set

    val isLoggedIn: Boolean
        get() = currentUser != null

    val isSupervisor: Boolean
        get() = currentUser?.role == UserRole.SUPERVISOR

    /**
     * Set the session user after successful Firebase auth + Firestore fetch.
     */
    fun setUser(user: User) {
        currentUser = user
    }

    fun logout() {
        AuthManager.signOut()
        currentUser = null
    }
}
