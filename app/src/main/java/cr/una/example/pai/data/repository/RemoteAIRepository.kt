package cr.una.example.pai.data.repository

import cr.una.example.pai.data.remote.AIAdviceRequest
import cr.una.example.pai.data.remote.AIAdviceResponse
import cr.una.example.pai.data.remote.AIService
import cr.una.example.pai.domain.repository.AIRepository
import javax.inject.Inject

class RemoteAIRepository @Inject constructor(
    private val service: AIService
) : AIRepository {

    override suspend fun generateAdvice(userId: String, customMessage: String?, authorization: String?): AIAdviceResponse {
        val request = AIAdviceRequest(userId = userId, customMessage = customMessage)
        return service.generateAdvice(request, authorization)
    }

    override suspend fun getAdviceByUser(userId: String, authorization: String?): AIAdviceResponse {
        return service.getAdviceByUser(userId, authorization)
    }
}
