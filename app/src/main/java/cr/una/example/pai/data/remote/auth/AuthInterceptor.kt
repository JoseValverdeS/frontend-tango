package cr.una.example.pai.data.remote.auth

import cr.una.example.pai.SessionManager
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.firstOrNull

class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // Si ya viene un header Authorization explícito, respetarlo
        if (original.header("Authorization")?.isNotBlank() == true) {
            return chain.proceed(original)
        }

        val session = runBlocking { sessionManager.sessionState.firstOrNull() }
        val token = session?.token?.takeIf { it.isNotBlank() }

        val request = if (token != null) {
            original.newBuilder()
                .addHeader("Authorization", "Bearer ${token.trim()}")
                .build()
        } else original

        return chain.proceed(request)
    }
}
