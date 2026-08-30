package com.teamsquadx.karigarai.ui.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamsquadx.karigarai.data.Product
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.data.SessionManager
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    private val _products = mutableStateOf<List<Product>>(emptyList())
    val products: State<List<Product>> = _products

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading
    
    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    fun fetchProducts() {
        val artisanId = SessionManager.currentUser?.id
        if (artisanId == null) {
            _error.value = "User not logged in."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.apiService.getProducts(artisanId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.products != null) {
                        _products.value = body.products
                    } else {
                        _error.value = body?.error ?: "Failed to fetch products"
                    }
                } else {
                    _error.value = "Server error: ${response.code()}"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
