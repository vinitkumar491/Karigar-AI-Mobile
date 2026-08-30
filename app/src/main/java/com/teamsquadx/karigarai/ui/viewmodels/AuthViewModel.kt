package com.teamsquadx.karigarai.ui.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamsquadx.karigarai.data.LoginRequest
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.data.SessionManager
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _loginError = mutableStateOf<String?>(null)
    val loginError: State<String?> = _loginError

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null
            try {
                val request = LoginRequest(email = email, password = password)
                val response = RetrofitClient.apiService.login(request)
                
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    if (authResponse?.success == true && authResponse.user != null) {
                        SessionManager.currentUser = authResponse.user
                        SessionManager.authToken = authResponse.token
                        onSuccess()
                    } else {
                        _loginError.value = authResponse?.error ?: "Login failed"
                    }
                } else {
                    _loginError.value = "Server error: ${response.code()}"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _loginError.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
