package com.sudarshan.foodwasteapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sudarshan.foodwasteapp.data.model.Donation
import com.sudarshan.foodwasteapp.data.model.DonationItem
import com.sudarshan.foodwasteapp.data.model.NGO
import com.sudarshan.foodwasteapp.data.remote.RetrofitClient
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

class DonationRepository {

    private val db = FirebaseFirestore.getInstance()

    suspend fun createDonation(
        userId: String, items: List<DonationItem>,
        ngoId: String, ngoName: String
    ): Donation {
        val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
        val data = hashMapOf(
            "userId" to userId,
            "items" to items.map { mapOf("name" to it.name, "quantity" to it.quantity, "unit" to it.unit) },
            "ngoId" to ngoId,
            "ngoName" to ngoName,
            "date" to date,
            "status" to "pending"
        )
        val docRef = db.collection("users").document(userId)
            .collection("donations").add(data).await()

        return Donation(docRef.id, userId, items, ngoName, ngoId, date, "pending")
    }

    suspend fun getDonations(userId: String): List<Donation> {
        val snapshot = db.collection("users").document(userId)
            .collection("donations")
            .orderBy("date", Query.Direction.DESCENDING)
            .get().await()

        return snapshot.documents.map { doc ->
            val itemsList = (doc.get("items") as? List<*>)?.mapNotNull { item ->
                val map = item as? Map<*, *> ?: return@mapNotNull null
                DonationItem(
                    name = map["name"] as? String ?: "",
                    quantity = (map["quantity"] as? Long ?: 0).toInt(),
                    unit = map["unit"] as? String ?: ""
                )
            } ?: emptyList()

            Donation(
                id = doc.id,
                userId = userId,
                items = itemsList,
                ngoName = doc.getString("ngoName") ?: "",
                ngoId = doc.getString("ngoId") ?: "",
                date = doc.getString("date") ?: "",
                status = doc.getString("status") ?: "pending"
            )
        }
    }

    suspend fun getNGOs(lat: Double = 19.0760, lon: Double = 72.8777): List<NGO> {
        return try {
            val radius = 25000
            val query = """
                [out:json][timeout:25];
                (
                  node["amenity"="social_facility"](around:$radius,$lat,$lon);
                  way["amenity"="social_facility"](around:$radius,$lat,$lon);
                  node["social_facility"="food_bank"](around:$radius,$lat,$lon);
                  way["social_facility"="food_bank"](around:$radius,$lat,$lon);
                  node["name"~"charity|foundation|ngo|trust",i](around:$radius,$lat,$lon);
                );
                out center;
            """.trimIndent()

            val response = RetrofitClient.overpassApi.query(query)
            val elements = response.getAsJsonArray("elements") ?: return getFallbackNGOs()

            val ngos = elements.mapNotNull { element ->
                val obj = element.asJsonObject
                val tags = obj.getAsJsonObject("tags") ?: return@mapNotNull null
                val name = tags.get("name")?.asString ?: return@mapNotNull null

                val elLat = obj.get("lat")?.asDouble
                    ?: obj.getAsJsonObject("center")?.get("lat")?.asDouble ?: return@mapNotNull null
                val elLon = obj.get("lon")?.asDouble
                    ?: obj.getAsJsonObject("center")?.get("lon")?.asDouble ?: return@mapNotNull null

                val distance = calculateDistance(lat, lon, elLat, elLon)

                NGO(
                    id = obj.get("id")?.asString ?: UUID.randomUUID().toString(),
                    name = name,
                    address = tags.get("addr:full")?.asString
                        ?: tags.get("addr:street")?.asString
                        ?: tags.get("addr:city")?.asString
                        ?: "Local Organization",
                    distance = (distance * 10).roundToInt() / 10.0,
                    pickupAvailable = Random().nextBoolean(),
                    operatingHours = tags.get("opening_hours")?.asString ?: "9:00 AM - 6:00 PM",
                    phone = tags.get("phone")?.asString
                        ?: tags.get("contact:phone")?.asString
                        ?: "+91 98765 43210"
                )
            }
                .distinctBy { it.name }
                .sortedBy { it.distance }
                .take(15)

            if (ngos.isEmpty()) getFallbackNGOs() else ngos
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackNGOs()
        }
    }

    private fun getFallbackNGOs() = listOf(
        NGO("fallback-1", "Local Food Bank Foundation", "City Center Community Area",
            2.5, true, "9:00 AM - 5:00 PM", "+1 234 567 8900"),
        NGO("fallback-2", "Hope Charity Trust", "North District Help Center",
            5.1, false, "10:00 AM - 8:00 PM", "+1 987 654 3210")
    )

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
