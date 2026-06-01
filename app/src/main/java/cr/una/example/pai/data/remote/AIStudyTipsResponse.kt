package cr.una.example.pai.data.remote

import com.google.gson.annotations.SerializedName

data class AIAdviceResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("userId") val userId: String,
    @SerializedName("advice") val advice: String,
    @SerializedName("customMessage") val customMessage: String?,
    @SerializedName("generatedAt") val generatedAt: String?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)
