package cr.una.example.pai.domain.model.auth

import com.google.gson.annotations.SerializedName

/**
 * Request body para la autenticación del usuario.
 */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Información básica del usuario autenticado que devuelve el backend.
 */
data class AuthUser(
    val id: String,
    val name: String,
    val email: String
)

data class LoginUserDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("fullName") val fullName: String? = null,
    @SerializedName("email") val email: String? = null
) {
    fun toDomain(): AuthUser = AuthUser(
        id = listOfNotNull(id, userId, email).firstOrNull { it.isNotBlank() }.orEmpty(),
        name = when {
            !name.isNullOrBlank() -> name
            !fullName.isNullOrBlank() -> fullName
            !email.isNullOrBlank() -> email.substringBefore('@', email)
            else -> ""
        },
        email = email.orEmpty()
    )
}

/**
 * Respuesta del backend para el inicio de sesión. El backend puede devolver "token" o
 * "accessToken" junto con metadatos de expiración y el usuario autenticado.
 */
data class LoginResponse(
    @SerializedName("token")
    private val tokenField: String? = null,
    @SerializedName("accessToken")
    private val accessTokenField: String? = null,
    @SerializedName("refreshToken")
    private val refreshTokenField: String? = null,
    @SerializedName("tokenType")
    private val tokenTypeField: String? = null,
    @SerializedName("expiresIn")
    private val expiresInField: Long? = null,
    @SerializedName("accessTokenExpiresIn")
    private val accessTokenExpiresInField: Long? = null,
    @SerializedName("refreshTokenExpiresIn")
    private val refreshTokenExpiresInField: Long? = null,
    @SerializedName("user")
    private val userField: LoginUserDto? = null,
    @SerializedName("userDto")
    private val userDtoField: LoginUserDto? = null
) {
    val token: String
        get() = tokenField?.takeIf { it.isNotBlank() }
            ?: accessTokenField?.takeIf { it.isNotBlank() }
            ?: ""

    val accessToken: String
        get() = token

    val refreshToken: String?
        get() = refreshTokenField?.takeIf { it.isNotBlank() }

    val tokenType: String?
        get() = tokenTypeField?.takeIf { it.isNotBlank() }

    val expiresIn: Long?
        get() = accessTokenExpiresInField?.takeIf { it > 0 }
            ?: expiresInField?.takeIf { it > 0 }

    val refreshExpiresIn: Long?
        get() = refreshTokenExpiresInField?.takeIf { it > 0 }

    val user: AuthUser?
        get() = (userField ?: userDtoField)?.toDomain()

    @Transient
    var refreshTokenHeader: String? = null
}

data class LoginResult(
    val response: LoginResponse,
    val refreshTokenHeader: String?,
    val roles: List<String> = emptyList()
)

data class LogoutRequest(
    val accessToken: String?,
    val tokenType: String?,
    val refreshToken: String?,
    val refreshTokenHeader: String?
)

data class SignupRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val degree: String,
    val yearOfStudy: Int?,
    val university: String,
    val roleIds: List<String> = emptyList()
)

data class SignupResponse(
    val id: String,
    val fullName: String,
    val email: String,
    val degree: String?,
    val yearOfStudy: Int?,
    val university: String?,
    val roles: List<SignupRole> = emptyList(),
    val roleIds: List<String> = emptyList()
)

data class SignupRole(
    val id: String?,
    val name: String?
)
