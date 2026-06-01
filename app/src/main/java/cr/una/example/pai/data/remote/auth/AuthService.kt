package cr.una.example.pai.data.remote.auth

import cr.una.example.pai.domain.model.auth.LoginRequest
import cr.una.example.pai.domain.model.auth.LoginResponse
import cr.una.example.pai.domain.model.auth.SignupRequest
import cr.una.example.pai.domain.model.auth.SignupResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("users/signup")
    suspend fun signup(@Body request: SignupRequest): Response<SignupResponse>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: LogoutRequestDto,
        @Header("Authorization") authorization: String? = null,
        @Header("X-Refresh-Token") refreshHeader: String? = null
    ): Response<Unit>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequestDto): Response<LoginResponse>
}

data class LogoutRequestDto(
    val refreshToken: String
)

data class RefreshRequestDto(
    val refreshToken: String
)
