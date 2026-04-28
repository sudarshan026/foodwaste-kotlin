package com.sudarshan.foodwasteapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sudarshan.foodwasteapp.data.model.ExpiryStatus
import com.sudarshan.foodwasteapp.data.model.FoodItem
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class InventoryRepository {

    private val db = FirebaseFirestore.getInstance()

    private fun foodItemsRef(userId: String) =
        db.collection("users").document(userId).collection("foodItems")

    suspend fun getItems(userId: String): List<FoodItem> {
        val snapshot = foodItemsRef(userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.map { doc ->
            FoodItem(
                id = doc.id,
                userId = userId,
                name = doc.getString("name") ?: "",
                quantity = (doc.getLong("quantity") ?: 0).toInt(),
                unit = doc.getString("unit") ?: "pcs",
                expiryDate = doc.getString("expiryDate") ?: "",
                category = doc.getString("category") ?: "Fridge",
                createdAt = doc.getString("createdAt") ?: ""
            )
        }
    }

    suspend fun addItem(
        userId: String, name: String, quantity: Int, unit: String,
        expiryDate: String, category: String
    ): FoodItem {
        val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
        val data = hashMapOf(
            "userId" to userId,
            "name" to name,
            "quantity" to quantity,
            "unit" to unit,
            "expiryDate" to expiryDate,
            "category" to category,
            "createdAt" to createdAt
        )
        val docRef = foodItemsRef(userId).add(data).await()
        return FoodItem(docRef.id, userId, name, quantity, unit, expiryDate, category, createdAt)
    }

    suspend fun updateItem(userId: String, itemId: String, updates: Map<String, Any>) {
        foodItemsRef(userId).document(itemId).update(updates).await()
    }

    suspend fun deleteItem(userId: String, itemId: String) {
        foodItemsRef(userId).document(itemId).delete().await()
    }

    fun getExpiryStatus(expiryDate: String): ExpiryStatus {
        val days = getDaysUntilExpiry(expiryDate)
        return when {
            days < 0 -> ExpiryStatus.EXPIRED
            days == 0L -> ExpiryStatus.TODAY
            days <= 3 -> ExpiryStatus.SOON
            else -> ExpiryStatus.SAFE
        }
    }

    fun getDaysUntilExpiry(expiryDate: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            val expiry = sdf.parse(expiryDate) ?: return -1
            val diff = expiry.time - System.currentTimeMillis()
            TimeUnit.MILLISECONDS.toDays(diff)
        } catch (e: Exception) {
            -1
        }
    }

    suspend fun seedData(userId: String) {
        val existing = getItems(userId)
        if (existing.isNotEmpty()) return

        val sampleItems = listOf(
            Triple("Milk", "Fridge", 2),
            Triple("Eggs", "Fridge", 5),
            Triple("Bread", "Pantry", 3),
            Triple("Chicken", "Freezer", 7),
            Triple("Tomatoes", "Fridge", 1),
            Triple("Rice", "Pantry", 30),
            Triple("Yogurt", "Fridge", 4),
            Triple("Cheese", "Fridge", 6)
        )

        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        val now = Date()

        for ((name, category, daysUntil) in sampleItems) {
            val cal = Calendar.getInstance().apply {
                time = now
                add(Calendar.DAY_OF_YEAR, daysUntil)
            }
            addItem(userId, name, (1..5).random(), "pcs", sdf.format(cal.time), category)
        }
    }
}
