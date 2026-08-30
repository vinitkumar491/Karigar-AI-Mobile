package com.teamsquadx.karigarai.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamsquadx.karigarai.data.ArtisanProfile
import com.teamsquadx.karigarai.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileSettingsViewModel : ViewModel() {
    private val _profile = MutableStateFlow<ArtisanProfile?>(null)
    val profile: StateFlow<ArtisanProfile?> = _profile

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess

    // Using the email from the UI mockup as a default identifier
    private val userEmail = "a@gmail.com"

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.apiService.getArtisans()
                if (response.isSuccessful && response.body()?.success == true) {
                    val allArtisans = response.body()?.artisans ?: emptyList()
                    val currentUserProfile = allArtisans.find { it.email == userEmail }
                    
                    if (currentUserProfile != null) {
                        _profile.value = currentUserProfile
                    } else {
                        // Fallback default profile
                        _profile.value = ArtisanProfile(email = userEmail)
                    }
                } else {
                    _errorMessage.value = "Failed to load profile"
                }
            } catch (e: Exception) {
                Log.e("ProfileSettings", "Error loading profile", e)
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveProfile(updatedProfile: ArtisanProfile) {
        viewModelScope.launch {
            _isLoading.value = true
            _saveSuccess.value = false
            _errorMessage.value = null
            try {
                val response = RetrofitClient.apiService.updateArtisanProfile(userEmail, updatedProfile)
                if (response.isSuccessful) {
                    _profile.value = response.body()
                    _saveSuccess.value = true
                } else {
                    _errorMessage.value = "Failed to save profile: ${response.message()}"
                }
            } catch (e: Exception) {
                Log.e("ProfileSettings", "Error saving profile", e)
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearMessages() {
        _errorMessage.value = null
        _saveSuccess.value = false
    }
}
