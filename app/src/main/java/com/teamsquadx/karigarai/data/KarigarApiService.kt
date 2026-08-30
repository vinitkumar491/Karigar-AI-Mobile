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
}
