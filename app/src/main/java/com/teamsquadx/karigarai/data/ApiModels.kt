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
    val id: String? = null,
    @SerializedName("_id") val _id: String? = null,
    val artisanId: String? = null,
    val artisanName: String? = null,
    val artisanPhone: String? = null,
    val artisanLocation: String? = null,
    val artisanState: String? = null,
    val craftCluster: String? = null,
    val name: String,
    val hindiName: String? = null,
    val shortDescription: String? = null,
    val hindiShortDescription: String? = null,
    val description: String? = null,
    val hindiDescription: String? = null,
    val category: String? = null,
    val subcategory: String? = null,
    val materials: List<String>? = null,
    val dimensions: String? = null,
    val weight: String? = null,
    val productionTime: String? = null,
    val price: Double? = null,
    val suggestedPrice: Double? = null,
    val suggestedPriceRange: SuggestedPriceRange? = null,
    val originalImage: String? = null,
    val enhancedImage: String? = null,
    val imageGallery: List<String>? = null,
    val status: String? = null,
    val views: Int? = null,
    val viewsCount: Int? = null,
    val inquiriesCount: Int? = null,
    val quantity: Int? = null,
    val handmadeStatus: Boolean? = null,
    val minBulkOrderQuantity: Int? = null,
    val bulkDiscountPercentage: Double? = null,
    val tags: List<String>? = null,
    val createdAt: String? = null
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

// Orders API Models

data class OrderItemDto(
    val productId: String,
    val productName: String,
    val productHindiName: String? = null,
    val productImage: String? = null,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)

data class OrderTimelineDto(
    val status: String,
    val timestamp: String? = null,
    val note: String? = null
)

data class OrderDto(
    val id: String? = null,
    @SerializedName("_id") val _id: String? = null,
    val orderNumber: String = "",
    val inquiryId: String? = null,
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerOrg: String? = null,
    val buyerPhone: String? = null,
    val artisanId: String = "",
    val artisanName: String = "",
    val artisanLocation: String? = null,
    val items: List<OrderItemDto> = emptyList(),
    val totalAmount: Double = 0.0,
    val shippingAddress: String = "",
    val deliveryCity: String = "",
    val status: String = "new",
    val paymentStatus: String = "pending",
    val expectedDeliveryDate: String? = null,
    val trackingNumber: String? = null,
    val timeline: List<OrderTimelineDto> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class OrderResponse(
    val success: Boolean,
    val count: Int? = null,
    val orders: List<OrderDto>? = null,
    val error: String? = null
)

data class UpdateOrderStatusRequest(
    val status: String,
    val note: String? = null,
    val trackingNumber: String? = null
)

data class UpdateOrderStatusResponse(
    val success: Boolean,
    val order: OrderDto? = null,
    val error: String? = null
)

// Inquiries API Models

data class QuotationDto(
    val unitPrice: Double = 0.0,
    val totalAmount: Double = 0.0,
    val estimatedDeliveryDays: Int = 0,
    val artisanNotes: String = "",
    val quotedAt: String? = null
)

data class InquiryDto(
    val id: String? = null,
    @SerializedName("_id") val _id: String? = null,
    val productId: String = "",
    val productName: String = "",
    val productHindiName: String? = null,
    val productImage: String? = null,
    val productCategory: String? = null,
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerOrg: String? = null,
    val buyerPhone: String? = null,
    val buyerEmail: String? = null,
    val buyerType: String? = null,
    val artisanId: String = "",
    val artisanName: String = "",
    val artisanLocation: String? = null,
    val quantity: Int = 1,
    val targetPrice: Double = 0.0,
    val requiredByDate: String = "",
    val deliveryLocation: String = "",
    val message: String = "",
    val status: String = "pending",
    val quotation: QuotationDto? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class InquiryResponse(
    val success: Boolean,
    val count: Int? = null,
    val inquiries: List<InquiryDto>? = null,
    val error: String? = null
)

// Messages API Models

data class MessageDto(
    val id: String? = null,
    @SerializedName("_id") val _id: String? = null,
    val conversationId: String = "",
    val senderId: String = "",
    val senderRole: String = "buyer",
    val text: String = "",
    val timestamp: String = "",
    val isRead: Boolean = false,
    val inquiryId: String? = null
)

data class MessageResponse(
    val success: Boolean,
    val count: Int? = null,
    val messages: List<MessageDto>? = null,
    val error: String? = null
)

// Shipping API Models

data class ShippingCalculateRequest(
    @SerializedName("pickup_postcode") val pickupPostcode: String,
    @SerializedName("delivery_postcode") val deliveryPostcode: String,
    val weight: Double,
    val cod: Int = 0
)

data class ShippingCalculateResponse(
    val success: Boolean,
    val rate: Double? = null,
    val estimatedDeliveryDays: Int? = null,
    val courierName: String? = null,
    val isMock: Boolean? = null,
    val error: String? = null
)

// Admin Dashboard & Reports API Models

data class AdminDashboardStats(
    val totalArtisans: Long = 0,
    val activeArtisans: Long = 0,
    val totalProducts: Long = 0,
    val publishedProducts: Long = 0,
    val totalBuyers: Long = 0,
    val totalInquiries: Long = 0,
    val completedOrders: Long = 0,
    val totalSalesValue: Double = 0.0,
    val avgCatalogCreationTimeMinutes: Double = 0.0,
    val aiGenerationSuccessRate: Double = 0.0,
    val aiPricingAdoptionRate: Double = 0.0,
    val activeClusters: Int = 0,
    val liveDatabaseProducts: Long = 0,
    val liveInquiries: Long = 0,
    val liveOrders: Long = 0,
    val totalTransactionValue: Double = 0.0,
    val recentProducts: List<Product>? = null,
    val recentOrders: List<OrderDto>? = null
)

data class AdminDashboardResponse(
    val success: Boolean,
    val stats: AdminDashboardStats? = null,
    val error: String? = null
)

data class AdminReportsData(
    val productsSummary: List<Product>? = null,
    val inquiriesSummary: List<InquiryDto>? = null,
    val ordersSummary: List<OrderDto>? = null,
    val artisansSummary: List<ArtisanProfile>? = null
)

data class AdminReportsResponse(
    val success: Boolean,
    val generatedAt: String? = null,
    val ministry: String? = null,
    val program: String? = null,
    val reportType: String? = null,
    val summary: Map<String, Any>? = null,
    val data: AdminReportsData? = null,
    val error: String? = null
)

