package cr.una.example.pai.data.repository

import cr.una.example.pai.data.remote.auth.AuthService
import cr.una.example.pai.data.remote.auth.LogoutRequestDto
import cr.una.example.pai.data.remote.security.RoleService
import cr.una.example.pai.domain.model.auth.LoginRequest
import cr.una.example.pai.domain.model.auth.LoginResult
import cr.una.example.pai.domain.model.auth.LogoutRequest
import cr.una.example.pai.domain.model.auth.RoleDefaults
import cr.una.example.pai.data.remote.security.UserRoleDto
import cr.una.example.pai.domain.model.auth.SignupRequest
import cr.una.example.pai.domain.model.auth.SignupResponse
import cr.una.example.pai.domain.model.auth.SignupRole
import cr.una.example.pai.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONObject

@Singleton
class RemoteAuthRepository @Inject constructor(
    private val authService: AuthService,
    private val roleService: RoleService
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<LoginResult> =
        runCatching {
            val response = authService.login(LoginRequest(email = email, password = password))
            if (response.isSuccessful) {
                val body = response.body() ?: throw IllegalStateException("Respuesta vacía del servidor")
                if (body.token.isBlank()) {
                    throw IllegalStateException("El servidor no envió un token válido")
                }
                if (body.user == null) {
                    throw IllegalStateException("El servidor no envió los datos del usuario")
                }
                val userId = body.user?.id?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("El servidor no envió el identificador del usuario")
                val rolesResponse = roleService.getUserRoles(
                    userId = userId,
                    authorization = buildAuthorizationHeader(body.tokenType, body.accessToken)
                )
                val roles = if (rolesResponse.isSuccessful) {
                    rolesResponse.body()
                        ?.mapNotNull { it.name?.takeIf { roleName -> roleName.isNotBlank() } }
                        ?.distinct()
                        ?: emptyList()
                } else {
                    val errorMessage = rolesResponse.errorBody()?.string()?.let { raw ->
                        parseErrorMessage(raw)
                    } ?: "Error ${rolesResponse.code()} al obtener los roles del usuario"
                    throw IllegalStateException(errorMessage)
                }
                val refreshHeader = response.headers()[REFRESH_TOKEN_HEADER]?.takeIf { it.isNotBlank() }
                body.refreshTokenHeader = refreshHeader
                LoginResult(response = body, refreshTokenHeader = refreshHeader, roles = roles)
            } else {
                val errorMessage = response.errorBody()?.string()?.let { raw ->
                    parseErrorMessage(raw)
                } ?: "Error ${response.code()} al autenticarse"
                throw IllegalStateException(errorMessage)
            }
        }

    override suspend fun signup(request: SignupRequest): Result<SignupResponse> =
        runCatching {
            val response = authService.signup(request)
            if (response.isSuccessful) {
                val body = response.body() ?: throw IllegalStateException("Respuesta vacía del servidor")
                val userId = body.id.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("El registro no devolvió un ID de usuario")

                val hasDefaultRole =
                    body.roleIds.contains(RoleDefaults.DEFAULT_USER_ROLE_ID) ||
                        body.roles.any { it.id == RoleDefaults.DEFAULT_USER_ROLE_ID } ||
                        request.roleIds.contains(RoleDefaults.DEFAULT_USER_ROLE_ID)

                if (!hasDefaultRole) {
                    val roleResponse = roleService.assignRoleToUser(
                        userId = userId,
                        roleId = RoleDefaults.DEFAULT_USER_ROLE_ID
                    )

                    if (!roleResponse.isSuccessful) {
                        val errorMessage = roleResponse.errorBody()?.string()?.let { raw ->
                            parseErrorMessage(raw)
                        } ?: "Error ${roleResponse.code()} al asignar el rol por defecto"
                        throw IllegalStateException(errorMessage)
                    }
                }

                body.copy(
                    roleIds = (body.roleIds + RoleDefaults.DEFAULT_USER_ROLE_ID).distinct(),
                    roles = (
                        body.roles + SignupRole(
                            id = RoleDefaults.DEFAULT_USER_ROLE_ID,
                            name = RoleDefaults.DEFAULT_USER_ROLE_NAME
                        )
                        ).distinctBy { it.id ?: it.name }
                )
            } else {
                val errorMessage = response.errorBody()?.string()?.let { raw ->
                    parseErrorMessage(raw)
                } ?: "Error ${response.code()} al registrar el usuario"
                throw IllegalStateException(errorMessage)
            }
        }

    override suspend fun logout(request: LogoutRequest): Result<Unit> =
        runCatching {
            val refreshToken = request.refreshToken?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("No se encontró un refresh token para cerrar sesión")

            val response = authService.logout(
                request = LogoutRequestDto(refreshToken = refreshToken),
                authorization = buildAuthorizationHeader(request.tokenType, request.accessToken),
                refreshHeader = request.refreshTokenHeader?.takeIf { it.isNotBlank() }
            )

            if (response.isSuccessful) {
                Unit
            } else {
                val errorMessage = response.errorBody()?.string()?.let { raw ->
                    parseErrorMessage(raw)
                } ?: "Error ${response.code()} al cerrar sesión"
                throw IllegalStateException(errorMessage)
            }
        }

    private fun parseErrorMessage(raw: String): String = try {
        val json = JSONObject(raw)
        when {
            json.has("message") -> json.getString("message")
            json.has("error") -> json.getString("error")
            else -> raw
        }
    } catch (_: Exception) {
        raw
    }

    private fun buildAuthorizationHeader(tokenType: String?, accessToken: String?): String? {
        val token = accessToken?.takeIf { it.isNotBlank() } ?: return null
        val type = tokenType?.takeIf { it.isNotBlank() } ?: "Bearer"
        return "$type $token"
    }

    companion object {
        private const val REFRESH_TOKEN_HEADER = "X-Refresh-Token"
    }
}

