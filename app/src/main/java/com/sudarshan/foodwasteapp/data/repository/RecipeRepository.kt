package com.sudarshan.foodwasteapp.data.repository

import com.sudarshan.foodwasteapp.BuildConfig
import com.sudarshan.foodwasteapp.data.model.Recipe
import com.sudarshan.foodwasteapp.data.model.RecipeIngredient
import com.sudarshan.foodwasteapp.data.model.RecipeMatch
import com.sudarshan.foodwasteapp.data.model.FoodItem
import com.sudarshan.foodwasteapp.data.remote.RetrofitClient
import kotlin.math.roundToInt

class RecipeRepository {

    private val apiKey = BuildConfig.SPOONACULAR_API_KEY

    suspend fun getMatchingRecipes(inventoryItems: List<FoodItem>): List<RecipeMatch> {
        if (inventoryItems.isEmpty()) return emptyList()

        return try {
            val ingredientsString = inventoryItems
                .joinToString(",") { it.name.lowercase().replace(Regex("[^a-z0-9 ]"), "") }

            val response = RetrofitClient.spoonacularApi.findByIngredients(
                apiKey = apiKey,
                ingredients = ingredientsString
            )

            val matches = response.mapNotNull { element ->
                val item = element.asJsonObject

                val matchedCount = item.get("usedIngredientCount")?.asInt ?: 0
                val missedCount = item.get("missedIngredientCount")?.asInt ?: 0
                val totalCount = matchedCount + missedCount

                val matchedIngredients = item.getAsJsonArray("usedIngredients")?.map { ing ->
                    val i = ing.asJsonObject
                    RecipeIngredient(
                        name = i.get("name")?.asString ?: "",
                        quantity = "${((i.get("amount")?.asDouble ?: 0.0) * 10).roundToInt() / 10.0} ${i.get("unitLong")?.asString ?: i.get("unit")?.asString ?: ""}",
                        matched = true
                    )
                } ?: emptyList()

                val missingIngredients = item.getAsJsonArray("missedIngredients")?.map { ing ->
                    val i = ing.asJsonObject
                    RecipeIngredient(
                        name = i.get("name")?.asString ?: "",
                        quantity = "${((i.get("amount")?.asDouble ?: 0.0) * 10).roundToInt() / 10.0} ${i.get("unitLong")?.asString ?: i.get("unit")?.asString ?: ""}",
                        matched = false
                    )
                } ?: emptyList()

                val recipe = Recipe(
                    id = item.get("id")?.asString ?: return@mapNotNull null,
                    name = item.get("title")?.asString ?: "",
                    cookingTime = 30,
                    ingredients = matchedIngredients + missingIngredients,
                    image = item.get("image")?.asString ?: "",
                    servings = 2,
                    difficulty = "Medium"
                )

                RecipeMatch(
                    recipe = recipe,
                    matchedCount = matchedCount,
                    totalIngredients = totalCount,
                    matchPercentage = if (totalCount == 0) 0 else ((matchedCount.toDouble() / totalCount) * 100).roundToInt(),
                    matchedIngredients = matchedIngredients,
                    missingIngredients = missingIngredients
                )
            }

            matches
                .filter { it.matchedCount > 0 }
                .sortedWith(compareByDescending<RecipeMatch> { it.matchPercentage }
                    .thenBy { it.missingIngredients.size })

        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getRecipeById(id: String): Recipe? {
        return try {
            val data = RetrofitClient.spoonacularApi.getRecipeInfo(apiKey, id)

            val instructions = mutableListOf<String>()
            val analyzedInstructions = data.getAsJsonArray("analyzedInstructions")
            if (analyzedInstructions != null && analyzedInstructions.size() > 0) {
                val steps = analyzedInstructions[0].asJsonObject.getAsJsonArray("steps")
                steps?.forEach { step ->
                    instructions.add(step.asJsonObject.get("step")?.asString ?: "")
                }
            } else {
                val rawInstructions = data.get("instructions")?.asString
                if (rawInstructions != null) {
                    instructions.addAll(
                        rawInstructions.replace(Regex("<[^>]*>"), "")
                            .split("\n").filter { it.isNotBlank() }
                    )
                } else {
                    instructions.add("No instructions provided by the recipe author.")
                }
            }

            val ingredients = data.getAsJsonArray("extendedIngredients")?.map { ing ->
                val i = ing.asJsonObject
                RecipeIngredient(
                    name = i.get("nameClean")?.asString ?: i.get("name")?.asString ?: "",
                    quantity = "${((i.get("amount")?.asDouble ?: 0.0) * 10).roundToInt() / 10.0} ${i.get("unit")?.asString ?: ""}",
                    matched = false
                )
            } ?: emptyList()

            val readyInMinutes = data.get("readyInMinutes")?.asInt ?: 30
            val difficulty = when {
                readyInMinutes > 60 -> "Hard"
                readyInMinutes > 30 -> "Medium"
                else -> "Easy"
            }

            Recipe(
                id = data.get("id")?.asString ?: id,
                name = data.get("title")?.asString ?: "",
                cookingTime = readyInMinutes,
                ingredients = ingredients,
                instructions = instructions,
                image = data.get("image")?.asString ?: "",
                servings = data.get("servings")?.asInt ?: 2,
                difficulty = difficulty
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
