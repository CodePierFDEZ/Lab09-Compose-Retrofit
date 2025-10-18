package com.example.lab09

import retrofit2.http.GET
import com.google.gson.annotations.SerializedName

data class ProductResponse(
    @SerializedName("products") val products: List<ProductModel>
)

interface ProductApiService {
    @GET("products")
    suspend fun getAllProducts(): ProductResponse
}
