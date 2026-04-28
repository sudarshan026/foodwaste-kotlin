package com.sudarshan.foodwasteapp.ui.donate

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.sudarshan.foodwasteapp.data.model.*
import com.sudarshan.foodwasteapp.data.repository.DonationRepository
import com.sudarshan.foodwasteapp.data.repository.InventoryRepository
import kotlinx.coroutines.launch

class DonateViewModel : ViewModel() {

    private val donationRepo = DonationRepository()
    private val inventoryRepo = InventoryRepository()

    private val _items = MutableLiveData<List<FoodItem>>(emptyList())
    val items: LiveData<List<FoodItem>> = _items

    val selectedItems = mutableListOf<FoodItem>()

    private val _ngos = MutableLiveData<List<NGO>>(emptyList())
    val ngos: LiveData<List<NGO>> = _ngos

    var selectedNGO: NGO? = null

    private val _donations = MutableLiveData<List<Donation>>(emptyList())
    val donations: LiveData<List<Donation>> = _donations

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _donationSuccess = MutableLiveData(false)
    val donationSuccess: LiveData<Boolean> = _donationSuccess

    fun loadItems() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _items.value = inventoryRepo.getItems(userId)
            } catch (e: Exception) { e.printStackTrace() }
            finally { _isLoading.value = false }
        }
    }

    fun loadNGOs() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _ngos.value = donationRepo.getNGOs()
            } catch (e: Exception) { e.printStackTrace() }
            finally { _isLoading.value = false }
        }
    }

    fun loadDonations() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _donations.value = donationRepo.getDonations(userId)
            } catch (e: Exception) { e.printStackTrace() }
            finally { _isLoading.value = false }
        }
    }

    fun confirmDonation() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ngo = selectedNGO ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val donationItems = selectedItems.map {
                    DonationItem(it.name, it.quantity, it.unit)
                }
                donationRepo.createDonation(userId, donationItems, ngo.id, ngo.name)
                _donationSuccess.value = true
                selectedItems.clear()
                selectedNGO = null
            } catch (e: Exception) { e.printStackTrace() }
            finally { _isLoading.value = false }
        }
    }

    fun resetDonationSuccess() {
        _donationSuccess.value = false
    }
}
