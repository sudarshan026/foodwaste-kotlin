package com.sudarshan.foodwasteapp.data.repository

import android.graphics.Color
import com.sudarshan.foodwasteapp.data.model.*
import java.util.*
import kotlin.math.min
import kotlin.math.roundToInt

class AnalyticsRepository {

    private val inventoryRepo = InventoryRepository()
    private val donationRepo = DonationRepository()

    suspend fun getAnalytics(userId: String): Analytics {
        val items = inventoryRepo.getItems(userId)
        val donations = donationRepo.getDonations(userId)

        // Calculate waste reduced
        val totalDonatedKg = donations.sumOf { d ->
            d.items.sumOf { it.quantity * 0.1 }
        }
        val wasteReduced = ((totalDonatedKg + items.size * 0.3) * 10).roundToInt() / 10.0

        // Estimated money saved
        val moneySaved = (items.size * 30.0 + donations.size * 50.0)

        // Weekly data
        val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val weeklyWaste = dayNames.associateWith { 0.0 }.toMutableMap()

        donations.forEach { d ->
            try {
                val cal = Calendar.getInstance()
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                cal.time = sdf.parse(d.date) ?: return@forEach
                val dayName = dayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
                val itemCount = d.items.sumOf { it.quantity * 0.1 }
                weeklyWaste[dayName] = (weeklyWaste[dayName] ?: 0.0) + itemCount
            } catch (_: Exception) { }
        }

        val orderedDays = dayNames.drop(1) + dayNames.first() // Mon-Sun
        val weeklyData = orderedDays.map { day ->
            WeeklyDataPoint(day, ((weeklyWaste[day]!! + 0.2) * 10).roundToInt() / 10.0)
        }

        // Category breakdown
        val categoryCount = mutableMapOf("Fridge" to 0, "Pantry" to 0, "Freezer" to 0)
        items.forEach { item ->
            categoryCount[item.category] = (categoryCount[item.category] ?: 0) + 1
        }

        val categoryBreakdown = listOf(
            CategoryBreakdown("Fridge", categoryCount["Fridge"] ?: 0, Color.parseColor("#3498DB")),
            CategoryBreakdown("Pantry", categoryCount["Pantry"] ?: 0, Color.parseColor("#F39C12")),
            CategoryBreakdown("Freezer", categoryCount["Freezer"] ?: 0, Color.parseColor("#9B59B6"))
        )

        val monthlyGoal = 10
        val monthlyProgress = min(wasteReduced, monthlyGoal.toDouble())

        return Analytics(
            wasteReduced = wasteReduced,
            moneySaved = moneySaved,
            weeklyData = weeklyData,
            categoryBreakdown = categoryBreakdown,
            monthlyGoal = monthlyGoal,
            monthlyProgress = monthlyProgress,
            totalDonations = donations.size,
            itemsSaved = items.size
        )
    }
}
