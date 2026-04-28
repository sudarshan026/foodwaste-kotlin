package com.sudarshan.foodwasteapp.ui.inventory

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.sudarshan.foodwasteapp.data.model.FoodItem
import com.sudarshan.foodwasteapp.data.repository.InventoryRepository
import kotlinx.coroutines.launch

class InventoryViewModel : ViewModel() {

    private val repository = InventoryRepository()
    private val userId: String get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _items = MutableLiveData<List<FoodItem>>(emptyList())
    val items: LiveData<List<FoodItem>> = _items

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadItems() {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _items.value = repository.getItems(userId)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addItem(name: String, quantity: Int, unit: String, expiryDate: String, category: String) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            try {
                repository.addItem(userId, name, quantity, unit, expiryDate, category)
                loadItems()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateItem(itemId: String, updates: Map<String, Any>) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            try {
                repository.updateItem(userId, itemId, updates)
                loadItems()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteItem(itemId: String) {
        if (userId.isEmpty()) return
        viewModelScope.launch {
            try {
                repository.deleteItem(userId, itemId)
                loadItems()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
