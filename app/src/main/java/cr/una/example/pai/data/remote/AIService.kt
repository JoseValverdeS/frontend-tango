package cr.una.example.pai.data.remote

import retrofit2.http.*

interface AIService {

    @POST("ai-advisor/advice")
    suspend fun generateAdvice(
        @Body request: AIAdviceRequest,
        @Header("Authorization") authorization: String? = null
    ): AIAdviceResponse

    @GET("ai-advisor/advice/{userId}")
    suspend fun getAdviceByUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    ): AIAdviceResponse
}
