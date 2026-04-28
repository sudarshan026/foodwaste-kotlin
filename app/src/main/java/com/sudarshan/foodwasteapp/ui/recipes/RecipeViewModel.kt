package com.sudarshan.foodwasteapp.ui.recipes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.sudarshan.foodwasteapp.data.model.Recipe
import com.sudarshan.foodwasteapp.data.model.RecipeMatch
import com.sudarshan.foodwasteapp.data.repository.InventoryRepository
import com.sudarshan.foodwasteapp.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class RecipeViewModel : ViewModel() {

    private val recipeRepo = RecipeRepository()
    private val inventoryRepo = InventoryRepository()

    private val _recipes = MutableLiveData<List<RecipeMatch>>(emptyList())
    val recipes: LiveData<List<RecipeMatch>> = _recipes

    private val _recipeDetail = MutableLiveData<Recipe?>()
    val recipeDetail: LiveData<Recipe?> = _recipeDetail

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _itemCount = MutableLiveData(0)
    val itemCount: LiveData<Int> = _itemCount

    fun loadRecipes() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val items = inventoryRepo.getItems(userId)
                _itemCount.value = items.size
                _recipes.value = recipeRepo.getMatchingRecipes(items)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadRecipeDetail(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _recipeDetail.value = recipeRepo.getRecipeById(id)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
