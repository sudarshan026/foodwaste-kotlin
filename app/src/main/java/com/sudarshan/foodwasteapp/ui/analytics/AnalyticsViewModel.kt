package com.sudarshan.foodwasteapp.ui.analytics

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.sudarshan.foodwasteapp.data.model.Analytics
import com.sudarshan.foodwasteapp.data.repository.AnalyticsRepository
import kotlinx.coroutines.launch

class AnalyticsViewModel : ViewModel() {

    private val repository = AnalyticsRepository()

    private val _analytics = MutableLiveData<Analytics?>()
    val analytics: LiveData<Analytics?> = _analytics

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadAnalytics() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _analytics.value = repository.getAnalytics(userId)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
