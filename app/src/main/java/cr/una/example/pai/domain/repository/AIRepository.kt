package cr.una.example.pai.domain.repository

import cr.una.example.pai.data.remote.AIAdviceRequest
import cr.una.example.pai.data.remote.AIAdviceResponse

interface AIRepository {
    suspend fun generateAdvice(userId: String, customMessage: String? = null, authorization: String? = null): AIAdviceResponse
    suspend fun getAdviceByUser(userId: String, authorization: String? = null): AIAdviceResponse
}
