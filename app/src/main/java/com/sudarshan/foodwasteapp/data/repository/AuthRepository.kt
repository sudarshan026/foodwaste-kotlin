package com.sudarshan.foodwasteapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.sudarshan.foodwasteapp.data.model.User
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val currentUserId: String? get() = auth.currentUser?.uid

    val isLoggedIn: Boolean get() = auth.currentUser != null

    fun getCurrentUser(): User? {
        val fbUser = auth.currentUser ?: return null
        return User(
            id = fbUser.uid,
            name = fbUser.displayName ?: "User",
            email = fbUser.email ?: "",
            createdAt = ""
        )
    }

    suspend fun login(email: String, password: String): User {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val fbUser = result.user ?: throw Exception("Login failed")

        // Fetch profile from Firestore
        val profileSnap = db.collection("users").document(fbUser.uid).get().await()
        val profileData = profileSnap.data

        return User(
            id = fbUser.uid,
            name = profileData?.get("name") as? String ?: fbUser.displayName ?: "User",
            email = fbUser.email ?: email,
            createdAt = profileData?.get("createdAt") as? String ?: ""
        )
    }

    suspend fun signup(name: String, email: String, password: String): User {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val fbUser = result.user ?: throw Exception("Signup failed")

        // Update display name
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()
        fbUser.updateProfile(profileUpdates).await()

        // Store profile in Firestore
        val createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
            .format(java.util.Date())

        val userData = hashMapOf(
            "name" to name,
            "email" to email.lowercase(),
            "createdAt" to createdAt
        )
        db.collection("users").document(fbUser.uid).set(userData).await()

        return User(
            id = fbUser.uid,
            name = name,
            email = email.lowercase(),
            createdAt = createdAt
        )
    }

    fun logout() {
        auth.signOut()
    }
}
