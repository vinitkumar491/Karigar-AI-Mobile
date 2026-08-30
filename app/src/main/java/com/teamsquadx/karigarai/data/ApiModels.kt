package com.teamsquadx.karigarai.data

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
    val role: String = "artisan"
)

data class AuthResponse(
    val success: Boolean,
    val token: String?,
    val user: User?,
    val error: String?
)

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val profileImage: String?
)

data class ProductResponse(
    val success: Boolean,
    val count: Int?,
    val products: List<Product>?,
    val error: String?
)

data class Product(
    val id: String?,
    @SerializedName("_id") val _id: String?,
    val name: String,
    val price: Double?,
    val suggestedPrice: Double?,
    val originalImage: String?,
    val enhancedImage: String?,
    val status: String?,
    val views: Int?
)

data class AddProductRequest(
    val artisanId: String,
    val artisanName: String,
    val artisanPhone: String = "+91 98261 44520",
    val artisanLocation: String = "Kondagaon, Bastar",
    val artisanState: String = "Chhattisgarh",
    val craftCluster: String = "Bastar & Kondagaon Craft Cluster",
    val name: String,
    val hindiName: String,
    val shortDescription: String,
    val hindiShortDescription: String,
    val description: String,
    val hindiDescription: String,
    val category: String,
    val subcategory: String = "Artisan Decor",
    val materials: List<String>,
    val dimensions: String,
    val weight: String,
    val productionTime: String,
    val handmadeStatus: Boolean = true,
    val originalImage: String,
    val enhancedImage: String,
    val selectedBackground: String,
    val imageGallery: List<String>,
    val price: Double,
    val suggestedPrice: Double,
    val suggestedPriceRange: SuggestedPriceRange?,
    val quantity: Int,
    val reservedQuantity: Int = 0,
    val soldQuantity: Int = 0,
    val minBulkOrderQuantity: Int,
    val bulkDiscountPercentage: Double,
    val lowStockThreshold: Int,
    val status: String = "published",
    val tags: List<String>,
    val seoKeywords: List<String>
)

data class SuggestedPriceRange(
    val min: Double,
    val max: Double,
    val confidence: String,
    val rationale: String,
    val costBreakdown: CostBreakdown
)

data class CostBreakdown(
    val rawMaterialCost: Double,
    val laborHours: Double,
    val laborHourlyRate: Double,
    val craftPremium: Double,
    val platformBenchmark: Double
)

data class AddProductResponse(
    val success: Boolean,
    val product: Product?,
    val error: String?
)

// AI Data Models

data class AIEnhanceImageRequest(
    val imageBase64: String,
    val backgroundStyle: String,
    val productHint: String = "Handcrafted artisan item"
)

data class AIEnhanceImageResponse(
    val success: Boolean,
    val enhancedImage: String?,
    val error: String?
)

data class AITranscribeRequest(
    val transcript: String,
    val language: String = "en"
)

data class AITranscribeResponse(
    val success: Boolean,
    val extracted: AIExtractedEntities?,
    val error: String?
)

data class AIExtractedEntities(
    val productName: String?,
    val productHindiName: String?,
    val materials: List<String>?,
    val category: String?,
    val subcategory: String?,
    val dimensions: String?,
    val weight: String?,
    val productionTime: String?,
    val estimatedRawMaterialCost: Double?,
    val estimatedLaborHours: Double?
)

data class AICatalogRequest(
    val productName: String,
    val materials: List<String>,
    val dimensions: String,
    val craftType: String,
    val voiceTranscript: String,
    val category: String
)

data class AICatalogResponse(
    val success: Boolean,
    val catalog: AICatalogData?,
    val error: String?
)

data class AICatalogData(
    val englishTitle: String?,
    val hindiTitle: String?,
    val englishShortDescription: String?,
    val hindiShortDescription: String?,
    val englishDetailedDescription: String?,
    val hindiDetailedDescription: String?,
    val category: String?,
    val subcategory: String?,
    val tags: List<String>?,
    val seoKeywords: List<String>?
)

data class AIPricingRequest(
    val category: String,
    val materials: List<String>,
    val rawMaterialCost: Double,
    val laborHours: Double,
    val laborHourlyRate: Double,
    val productionDays: Int = 2,
    val artisanExperienceYears: Int = 15,
    val imageBase64: String
)

data class AIPricingResponse(
    val success: Boolean,
    val pricing: AIPricingData?,
    val error: String?
)

data class AIPricingData(
    val suggestedPrice: Double,
    val recommendedRange: PriceRange?,
    val confidence: String?,
    val explanation: String?
)

data class PriceRange(
    val min: Double,
    val max: Double
)

data class ArtisanProfile(
    val id: String? = null,
    @SerializedName("_id") val _id: String? = null,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val role: String = "artisan",
    val language: String = "en",
    val location: String = "",
    val state: String = "",
    val district: String = "",
    val profileImage: String = "",
    val createdAt: String? = null,
    val craftType: String = "",
    val category: String = "",
    val experienceYears: Int = 0,
    val organization: String? = null,
    val clusterLocation: String = "",
    val verificationStatus: String = "pending",
    val pehnchaanId: String? = null,
    val totalProductsCount: Int = 0,
    val totalSalesValue: Double = 0.0,
    val rating: Double = 0.0,
    val bioHindi: String? = null,
    val bioEnglish: String? = null
)

data class ArtisanProfileResponse(
    val success: Boolean,
    val artisans: List<ArtisanProfile>?,
    val error: String?
)

