package com.teamsquadx.karigarai.ui.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamsquadx.karigarai.data.Product
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.data.SessionManager
import kotlinx.coroutines.launch

class ProductsViewModel : ViewModel() {
    private val _allProducts = mutableStateOf<List<Product>>(emptyList())
    
    private val _filteredProducts = mutableStateOf<List<Product>>(emptyList())
    val filteredProducts: State<List<Product>> = _filteredProducts

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private val _selectedTab = mutableStateOf("All")
    val selectedTab: State<String> = _selectedTab

    init {
        fetchProducts()
    }

    fun fetchProducts() {
        val artisanId = SessionManager.currentUser?.id
        if (artisanId == null) {
            _error.value = "User not logged in"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.apiService.getProducts(artisanId)
                if (response.isSuccessful) {
                    val resBody = response.body()
                    if (resBody?.success == true && resBody.products != null) {
                        _allProducts.value = resBody.products
                        applyFilters()
                    } else {
                        _error.value = resBody?.error ?: "Failed to load products"
                    }
                } else {
                    _error.value = "API Error: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun updateSelectedTab(tab: String) {
        _selectedTab.value = tab
        applyFilters()
    }

    private fun applyFilters() {
        var result = _allProducts.value

        // Filter by Tab (Status)
        if (_selectedTab.value != "All") {
            result = result.filter { product ->
                val status = product.status?.lowercase() ?: "inactive"
                when (_selectedTab.value) {
                    "Active" -> status == "active" || status == "published"
                    "Inactive" -> status == "inactive" || status == "draft"
                    "Sold Out" -> status == "sold out" || status == "sold_out"
                    else -> true
                }
            }
        }

        // Filter by Search Query
        if (_searchQuery.value.isNotEmpty()) {
            result = result.filter { 
                it.name.contains(_searchQuery.value, ignoreCase = true)
            }
        }

        _filteredProducts.value = result
    }
}
