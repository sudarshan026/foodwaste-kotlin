package com.sudarshan.foodwasteapp.data.model

// ─── Enums ───────────────────────────────────────────────────
enum class FoodCategory { Fridge, Pantry, Freezer }

enum class ExpiryStatus { EXPIRED, TODAY, SOON, SAFE }

enum class DonationStatus { PENDING, CONFIRMED, COMPLETED }

// ─── Data Classes ────────────────────────────────────────────

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: String = ""
)

data class FoodItem(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val quantity: Int = 0,
    val unit: String = "pcs",
    val expiryDate: String = "", // ISO date string
    val category: String = "Fridge",
    val createdAt: String = ""
)

data class Donation(
    val id: String = "",
    val userId: String = "",
    val items: List<DonationItem> = emptyList(),
    val ngoName: String = "",
    val ngoId: String = "",
    val date: String = "",
    val status: String = "pending"
)

data class DonationItem(
    val name: String = "",
    val quantity: Int = 0,
    val unit: String = ""
)

data class NGO(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val distance: Double = 0.0,
    val pickupAvailable: Boolean = false,
    val operatingHours: String = "",
    val phone: String = ""
)

data class Recipe(
    val id: String = "",
    val name: String = "",
    val cookingTime: Int = 30,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val instructions: List<String> = emptyList(),
    val image: String = "",
    val servings: Int = 2,
    val difficulty: String = "Medium"
)

data class RecipeIngredient(
    val name: String = "",
    val quantity: String = "",
    val matched: Boolean = false
)

data class RecipeMatch(
    val recipe: Recipe,
    val matchedCount: Int = 0,
    val totalIngredients: Int = 0,
    val matchPercentage: Int = 0,
    val matchedIngredients: List<RecipeIngredient> = emptyList(),
    val missingIngredients: List<RecipeIngredient> = emptyList()
)

data class Analytics(
    val wasteReduced: Double = 0.0,
    val moneySaved: Double = 0.0,
    val weeklyData: List<WeeklyDataPoint> = emptyList(),
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyGoal: Int = 10,
    val monthlyProgress: Double = 0.0,
    val totalDonations: Int = 0,
    val itemsSaved: Int = 0
)

data class WeeklyDataPoint(
    val day: String = "",
    val waste: Double = 0.0
)

data class CategoryBreakdown(
    val category: String = "",
    val amount: Int = 0,
    val color: Int = 0
)
