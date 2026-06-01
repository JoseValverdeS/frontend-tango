package cr.una.example.pai.data.remote.auth

import cr.una.example.pai.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

class TokenAuthenticator @Inject constructor(
    private val authService: AuthService,
    private val sessionManager: SessionManager
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Evitar loop de reintentos: si ya intentamos con un nuevo token, no insista
        if (response.request.header("X-Auth-Retry") == "1") return null

        val session = runBlocking { sessionManager.sessionState.firstOrNull() } ?: return null
        val refreshToken = session.refreshToken?.takeIf { it.isNotBlank() } ?: return null

        val refreshResult = runBlocking {
            try {
                val apiResponse = authService.refresh(RefreshRequestDto(refreshToken = refreshToken))
                if (!apiResponse.isSuccessful) return@runBlocking null
                apiResponse.body()
            } catch (_: Exception) {
                null
            }
        } ?: return null

        // Guardar nueva sesión con los tokens actualizados
        runBlocking {
            try {
                sessionManager.saveSession(refreshResult, null, session.roles)
            } catch (_: Exception) {
                return@runBlocking
            }
        }

        val newAccess = refreshResult.accessToken.takeIf { it.isNotBlank() } ?: return null
        return response.request.newBuilder()
            .header("Authorization", "Bearer ${newAccess.trim()}")
            .header("X-Auth-Retry", "1")
            .build()
    }
}
