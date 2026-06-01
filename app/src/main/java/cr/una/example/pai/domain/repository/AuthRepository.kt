package cr.una.example.pai.domain.repository

import cr.una.example.pai.domain.model.auth.LoginResult
import cr.una.example.pai.domain.model.auth.LogoutRequest
import cr.una.example.pai.domain.model.auth.SignupRequest
import cr.una.example.pai.domain.model.auth.SignupResponse

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<LoginResult>
    suspend fun signup(request: SignupRequest): Result<SignupResponse>
    suspend fun logout(request: LogoutRequest): Result<Unit>
}

