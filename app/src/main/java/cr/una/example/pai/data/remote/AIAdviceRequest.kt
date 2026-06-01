package cr.una.example.pai.data.remote

import com.google.gson.annotations.SerializedName

data class AIAdviceRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("customMessage") val customMessage: String? = null
)

