package com.teamsquadx.karigarai.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface KarigarApiService {

    @POST("/api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("/api/products")
    suspend fun getProducts(
        @Query("artisanId") artisanId: String
    ): Response<ProductResponse>

    @POST("/api/products")
    suspend fun addProduct(
        @Body product: AddProductRequest
    ): Response<AddProductResponse>

    @POST("/api/ai/enhance-image")
    suspend fun enhanceImage(
        @Body request: AIEnhanceImageRequest
    ): Response<AIEnhanceImageResponse>

    @POST("/api/ai/transcribe-and-extract")
    suspend fun transcribe(
        @Body request: AITranscribeRequest
    ): Response<AITranscribeResponse>

    @POST("/api/ai/generate-catalog")
    suspend fun generateCatalog(
        @Body request: AICatalogRequest
    ): Response<AICatalogResponse>

    @POST("/api/ai/suggest-price")
    suspend fun suggestPrice(
        @Body request: AIPricingRequest
    ): Response<AIPricingResponse>

    @GET("/api/profiles/artisans")
    suspend fun getArtisans(): Response<ArtisanProfileResponse>

    @retrofit2.http.PUT("/api/artisans/{email}")
    suspend fun updateArtisanProfile(
        @retrofit2.http.Path("email") email: String,
        @Body profile: ArtisanProfile
    ): Response<ArtisanProfile>

    // Orders Endpoints
    @GET("/api/orders")
    suspend fun getOrders(
        @Query("artisanId") artisanId: String? = null,
        @Query("buyerId") buyerId: String? = null,
        @Query("status") status: String? = null
    ): Response<OrderResponse>

    @retrofit2.http.PUT("/api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @retrofit2.http.Path("id") id: String,
        @Body request: UpdateOrderStatusRequest
    ): Response<UpdateOrderStatusResponse>

    // Inquiries Endpoints (B2B RFQ)
    @GET("/api/inquiries")
    suspend fun getInquiries(
        @Query("artisanId") artisanId: String? = null,
        @Query("buyerId") buyerId: String? = null,
        @Query("status") status: String? = null
    ): Response<InquiryResponse>

    // Messages Endpoints
    @GET("/api/messages")
    suspend fun getMessages(
        @Query("userId") userId: String
    ): Response<MessageResponse>

    // Shipping Calculator Endpoint (Shiprocket Integration)
    @POST("/api/shipping/calculate")
    suspend fun calculateShipping(
        @Body request: ShippingCalculateRequest
    ): Response<ShippingCalculateResponse>

    // Admin & Analytics Reports Endpoints
    @GET("/api/admin/dashboard")
    suspend fun getAdminDashboard(): Response<AdminDashboardResponse>

    @GET("/api/admin/reports")
    suspend fun getAdminReports(
        @Query("type") type: String? = "overview"
    ): Response<AdminReportsResponse>

    // Marketplace / Public Catalog Endpoint
    @GET("/api/products")
    suspend fun getMarketplaceProducts(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("status") status: String? = "published"
    ): Response<ProductResponse>
}
