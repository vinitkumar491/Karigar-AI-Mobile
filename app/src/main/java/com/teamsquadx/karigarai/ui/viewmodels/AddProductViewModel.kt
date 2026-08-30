package com.teamsquadx.karigarai.ui.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamsquadx.karigarai.data.*
import kotlinx.coroutines.launch

class AddProductViewModel : ViewModel() {

    // Common State
    private val _currentStep = mutableIntStateOf(1)
    val currentStep: State<Int> = _currentStep

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    // Step 1: Image
    private val _imageBase64 = mutableStateOf<String>("")
    val imageBase64: State<String> = _imageBase64
    private val _backgroundStyle = mutableStateOf("studio_white")
    val backgroundStyle: State<String> = _backgroundStyle

    // Step 2: Voice & Transcription
    private val _voiceTranscript = mutableStateOf("")
    val voiceTranscript: State<String> = _voiceTranscript
    private val _extractedEntities = mutableStateOf<AIExtractedEntities?>(null)
    val extractedEntities: State<AIExtractedEntities?> = _extractedEntities

    // Step 3: Catalog
    private val _catalogData = mutableStateOf<AICatalogData?>(null)
    val catalogData: State<AICatalogData?> = _catalogData

    // Step 4: Pricing
    private val _rawMaterialCost = mutableStateOf(200.0)
    val rawMaterialCost: State<Double> = _rawMaterialCost
    private val _laborHours = mutableStateOf(12.0)
    val laborHours: State<Double> = _laborHours
    private val _laborHourlyRate = mutableStateOf(50.0)
    val laborHourlyRate: State<Double> = _laborHourlyRate
    private val _pricingData = mutableStateOf<AIPricingData?>(null)
    val pricingData: State<AIPricingData?> = _pricingData
    private val _customPrice = mutableStateOf(0.0)
    val customPrice: State<Double> = _customPrice

    // Step 5: Inventory
    private val _quantity = mutableStateOf(50)
    val quantity: State<Int> = _quantity
    private val _minBulkOrder = mutableStateOf(10)
    val minBulkOrder: State<Int> = _minBulkOrder

    fun setStep(step: Int) {
        _currentStep.intValue = step
    }

    fun setImageData(base64: String) {
        _imageBase64.value = base64
    }

    fun setBackgroundStyle(style: String) {
        _backgroundStyle.value = style
    }

    fun setVoiceTranscript(text: String) {
        _voiceTranscript.value = text
    }

    fun updatePricingValues(material: Double, hours: Double, rate: Double, finalPrice: Double) {
        _rawMaterialCost.value = material
        _laborHours.value = hours
        _laborHourlyRate.value = rate
        _customPrice.value = finalPrice
    }

    fun updateInventory(qty: Int, minBulk: Int) {
        _quantity.value = qty
        _minBulkOrder.value = minBulk
    }

    private val _toastMessage = mutableStateOf<String?>(null)
    val toastMessage: State<String?> = _toastMessage

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun logApiStatus(response: retrofit2.Response<*>, action: String) {
        val code = response.code()
        val meaning = when (code) {
            in 200..299 -> "Success"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            403 -> "Forbidden"
            404 -> "Not Found"
            500 -> "Internal Server Error"
            502 -> "Bad Gateway"
            else -> "Unknown Error"
        }
        _toastMessage.value = "API [$action]: Code $code - $meaning"
    }

    fun enhanceImage(onSuccess: (() -> Unit)? = null) {
        if (_imageBase64.value.isBlank()) {
            _error.value = "Please capture or select an image first."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val req = AIEnhanceImageRequest(_imageBase64.value, _backgroundStyle.value)
                val response = RetrofitClient.apiService.enhanceImage(req)
                logApiStatus(response, "Enhance Image")
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.enhancedImage?.let {
                        _imageBase64.value = it
                    }
                    onSuccess?.invoke()
                } else {
                    _error.value = "Failed to enhance image"
                }
            } catch (e: Exception) {
                _error.value = e.message
                _toastMessage.value = "API Exception: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun extractEntities(onSuccess: (() -> Unit)? = null) {
        if (_voiceTranscript.value.isBlank()) {
            _error.value = "Voice transcript is empty."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val req = AITranscribeRequest(_voiceTranscript.value)
                val response = RetrofitClient.apiService.transcribe(req)
                logApiStatus(response, "Extract Voice")
                if (response.isSuccessful && response.body()?.success == true) {
                    _extractedEntities.value = response.body()?.extracted
                    _rawMaterialCost.value = _extractedEntities.value?.estimatedRawMaterialCost ?: 200.0
                    _laborHours.value = _extractedEntities.value?.estimatedLaborHours ?: 12.0
                    onSuccess?.invoke()
                } else {
                    _error.value = "Failed to extract entities"
                }
            } catch (e: Exception) {
                _error.value = e.message
                _toastMessage.value = "API Exception: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun generateCatalog(onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val ext = _extractedEntities.value
                val req = AICatalogRequest(
                    productName = ext?.productName ?: "Artisan Product",
                    materials = ext?.materials ?: listOf("Natural"),
                    dimensions = ext?.dimensions ?: "12x12",
                    craftType = ext?.category ?: "Handicrafts",
                    voiceTranscript = _voiceTranscript.value,
                    category = ext?.category ?: "Handicrafts"
                )
                val response = RetrofitClient.apiService.generateCatalog(req)
                logApiStatus(response, "Generate Catalog")
                if (response.isSuccessful && response.body()?.success == true) {
                    _catalogData.value = response.body()?.catalog
                    onSuccess?.invoke()
                } else {
                    _error.value = "Failed to generate catalog"
                }
            } catch (e: Exception) {
                _error.value = e.message
                _toastMessage.value = "API Exception: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun calculatePricing(onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val req = AIPricingRequest(
                    category = _extractedEntities.value?.category ?: "Handicrafts",
                    materials = _extractedEntities.value?.materials ?: emptyList(),
                    rawMaterialCost = _rawMaterialCost.value,
                    laborHours = _laborHours.value,
                    laborHourlyRate = _laborHourlyRate.value,
                    imageBase64 = _imageBase64.value
                )
                val response = RetrofitClient.apiService.suggestPrice(req)
                logApiStatus(response, "Suggest Price")
                if (response.isSuccessful && response.body()?.success == true) {
                    _pricingData.value = response.body()?.pricing
                    _customPrice.value = _pricingData.value?.suggestedPrice ?: 0.0
                    onSuccess?.invoke()
                } else {
                    _error.value = "Failed to suggest pricing"
                }
            } catch (e: Exception) {
                _error.value = e.message
                _toastMessage.value = "API Exception: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun publishProduct(onSuccess: () -> Unit) {
        val user = SessionManager.currentUser
        if (user == null) {
            _error.value = "User not logged in."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val ext = _extractedEntities.value
                val cat = _catalogData.value
                val prc = _pricingData.value

                val request = AddProductRequest(
                    artisanId = user.id,
                    artisanName = user.name,
                    name = cat?.englishTitle ?: ext?.productName ?: "Handcrafted Item",
                    hindiName = cat?.hindiTitle ?: ext?.productHindiName ?: "हस्तनिर्मित शिल्प",
                    shortDescription = cat?.englishShortDescription ?: "",
                    hindiShortDescription = cat?.hindiShortDescription ?: "",
                    description = cat?.englishDetailedDescription ?: "",
                    hindiDescription = cat?.hindiDetailedDescription ?: "",
                    category = ext?.category ?: cat?.category ?: "Handicrafts",
                    subcategory = ext?.subcategory ?: cat?.subcategory ?: "Decor",
                    materials = ext?.materials ?: emptyList(),
                    dimensions = ext?.dimensions ?: "",
                    weight = ext?.weight ?: "500g",
                    productionTime = ext?.productionTime ?: "2 days",
                    originalImage = _imageBase64.value,
                    enhancedImage = _imageBase64.value,
                    selectedBackground = _backgroundStyle.value,
                    imageGallery = listOf(_imageBase64.value),
                    price = _customPrice.value,
                    suggestedPrice = prc?.suggestedPrice ?: _customPrice.value,
                    suggestedPriceRange = if (prc?.recommendedRange != null) SuggestedPriceRange(
                        min = prc.recommendedRange.min,
                        max = prc.recommendedRange.max,
                        confidence = prc.confidence ?: "High",
                        rationale = prc.explanation ?: "",
                        costBreakdown = CostBreakdown(
                            rawMaterialCost = _rawMaterialCost.value,
                            laborHours = _laborHours.value,
                            laborHourlyRate = _laborHourlyRate.value,
                            craftPremium = _customPrice.value * 0.2,
                            platformBenchmark = _customPrice.value + 100
                        )
                    ) else null,
                    quantity = _quantity.value,
                    minBulkOrderQuantity = _minBulkOrder.value,
                    bulkDiscountPercentage = 10.0,
                    lowStockThreshold = 5,
                    tags = cat?.tags ?: emptyList(),
                    seoKeywords = cat?.seoKeywords ?: emptyList()
                )

                val response = RetrofitClient.apiService.addProduct(request)
                logApiStatus(response, "Publish Product")
                if (response.isSuccessful && response.body()?.success == true) {
                    onSuccess()
                } else {
                    _error.value = response.body()?.error ?: "Failed to publish product"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = "Network error: ${e.message}"
                _toastMessage.value = "API Exception: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
