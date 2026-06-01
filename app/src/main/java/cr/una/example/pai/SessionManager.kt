package cr.una.example.pai

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

import androidx.datastore.preferences.preferencesDataStore
import cr.una.example.pai.domain.model.auth.AuthUser
import cr.una.example.pai.domain.model.auth.LoginResponse
import cr.una.example.pai.domain.model.auth.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.text.Charsets
import org.json.JSONArray
import org.json.JSONObject

private val Context.sessionDataStore by preferencesDataStore("session_prefs")

data class AuthSession(
    val token: String? = null,
    val tokenType: String? = null,
    val expiresAtMillis: Long? = null,
    val refreshToken: String? = null,
    val refreshTokenHeader: String? = null,
    val refreshExpiresAtMillis: Long? = null,
    val user: AuthUser? = null,
    val roles: List<String> = emptyList(),
    val role: UserRole = UserRole.UNKNOWN,
    val isLoggedIn: Boolean = false
)

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val dataStore: DataStore<androidx.datastore.preferences.core.Preferences>
        get() = context.sessionDataStore

    private val keyLoggedIn = booleanPreferencesKey("logged_in")
    private val keyAccessToken = stringPreferencesKey("access_token")
    private val keyTokenType = stringPreferencesKey("token_type")
    private val keyTokenExpiration = longPreferencesKey("access_token_expiration")
    private val keyRefreshToken = stringPreferencesKey("refresh_token")
    private val keyRefreshTokenHeader = stringPreferencesKey("refresh_token_header")
    private val keyRefreshTokenExpiration = longPreferencesKey("refresh_token_expiration")
    private val keyUserId = stringPreferencesKey("user_id")
    private val keyUserName = stringPreferencesKey("user_name")
    private val keyUserEmail = stringPreferencesKey("user_email")
    private val keyUserRoles = stringPreferencesKey("user_roles")

    val sessionState: Flow<AuthSession> = dataStore.data.map { preferences ->
        val token = preferences[keyAccessToken]
        val tokenType = preferences[keyTokenType]
        val expiration = preferences[keyTokenExpiration]
        val isTokenValid = !token.isNullOrBlank() && (expiration == null || expiration > System.currentTimeMillis())
        val refreshToken = preferences[keyRefreshToken]
        val refreshExpiration = preferences[keyRefreshTokenExpiration]
        val refreshHeader = preferences[keyRefreshTokenHeader]
        val isRefreshValid = !refreshToken.isNullOrBlank() && (refreshExpiration == null || refreshExpiration > System.currentTimeMillis())
        val user = buildUser(preferences)
        val roles = parseRoles(preferences)
        val primaryRole = UserRole.fromRoles(roles)

        AuthSession(
            token = if (isTokenValid) token else null,
            tokenType = tokenType,
            expiresAtMillis = expiration,
            refreshToken = if (isRefreshValid) refreshToken else null,
            refreshTokenHeader = if (isRefreshValid) refreshHeader?.takeIf { it.isNotBlank() } else null,
            refreshExpiresAtMillis = if (isRefreshValid) refreshExpiration else null,
            user = if (isTokenValid) user else null,
            roles = if (isTokenValid) roles else emptyList(),
            role = if (isTokenValid) primaryRole else UserRole.UNKNOWN,
            isLoggedIn = isTokenValid
        )
    }

    fun isLoggedIn(): Flow<Boolean> = sessionState.map { it.isLoggedIn }

    fun userRoles(): Flow<List<String>> = sessionState.map { it.roles }

    fun userRole(): Flow<UserRole> = sessionState.map { it.role }

    suspend fun saveSession(
        response: LoginResponse,
        refreshTokenHeader: String? = null,
        roles: List<String> = emptyList()
    ) {
        val token = response.accessToken
        if (token.isBlank()) return

        val expiration = response.expiresIn?.takeIf { it > 0 }?.let { expiresInSeconds ->
            System.currentTimeMillis() + expiresInSeconds * 1000
        } ?: decodeJwtExpiration(token)

        val refreshToken = response.refreshToken
        val refreshExpiration = refreshToken?.let { tokenValue ->
            response.refreshExpiresIn?.takeIf { it > 0 }?.let { expiresInSeconds ->
                System.currentTimeMillis() + expiresInSeconds * 1000
            } ?: decodeJwtExpiration(tokenValue)
        }

        val user = response.user ?: throw IllegalStateException("El backend no envió la información del usuario")
        if (user.id.isBlank()) {
            throw IllegalStateException("El backend devolvió datos incompletos del usuario")
        }

        val sanitizedName = user.name.takeIf { it.isNotBlank() }
            ?: user.email.takeIf { it.isNotBlank() }
            ?: user.id
        val sanitizedEmail = user.email.takeIf { it.isNotBlank() }
        val sanitizedRoles = roles
            .mapNotNull { it.takeIf { roleName -> roleName.isNotBlank() } }
            .distinct()
        val serializedRoles = serializeRoles(sanitizedRoles)

        dataStore.edit { prefs ->
            prefs[keyAccessToken] = token
            response.tokenType?.takeIf { it.isNotBlank() }?.let { type ->
                prefs[keyTokenType] = type
            } ?: prefs.remove(keyTokenType)
            if (expiration != null) {
                prefs[keyTokenExpiration] = expiration
            } else {
                prefs.remove(keyTokenExpiration)
            }
            refreshToken?.let { tokenValue ->
                prefs[keyRefreshToken] = tokenValue
            } ?: prefs.remove(keyRefreshToken)
            refreshTokenHeader?.takeIf { it.isNotBlank() }?.let { header ->
                prefs[keyRefreshTokenHeader] = header
            } ?: prefs.remove(keyRefreshTokenHeader)
            if (refreshExpiration != null) {
                prefs[keyRefreshTokenExpiration] = refreshExpiration
            } else {
                prefs.remove(keyRefreshTokenExpiration)
            }
            prefs[keyUserId] = user.id
            prefs[keyUserName] = sanitizedName
            sanitizedEmail?.let { email ->
                prefs[keyUserEmail] = email
            } ?: prefs.remove(keyUserEmail)
            serializedRoles?.let { storedRoles ->
                prefs[keyUserRoles] = storedRoles
            } ?: prefs.remove(keyUserRoles)
            prefs[keyLoggedIn] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun buildUser(prefs: androidx.datastore.preferences.core.Preferences): AuthUser? {
        val id = prefs[keyUserId]?.takeIf { it.isNotBlank() } ?: return null
        val email = prefs[keyUserEmail]?.takeIf { it.isNotBlank() }
        val name = prefs[keyUserName]?.takeIf { it.isNotBlank() }
            ?: email?.takeIf { it.isNotBlank() }
            ?: id
        return AuthUser(id = id, name = name, email = email ?: "")
    }

    private fun parseRoles(prefs: androidx.datastore.preferences.core.Preferences): List<String> {
        val raw = prefs[keyUserRoles]?.takeIf { it.isNotBlank() } ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val roles = mutableListOf<String>()
            for (index in 0 until array.length()) {
                val roleName = array.optString(index).takeIf { it.isNotBlank() } ?: continue
                roles.add(roleName)
            }
            roles
        }.getOrElse { emptyList() }
    }

    private fun serializeRoles(roles: List<String>): String? = runCatching {
        if (roles.isEmpty()) return@runCatching null
        val array = JSONArray()
        roles.forEach { role -> array.put(role) }
        array.toString()
    }.getOrNull()

    private fun decodeJwtExpiration(token: String): Long? {
        return try {
            val parts = token.split('.')
            if (parts.size < 2) {
                return null
            }
            val payload = parts[1]
            val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            val payloadJson = JSONObject(String(decoded, Charsets.UTF_8))
            payloadJson.optLong("exp", 0L).takeIf { it > 0 }?.let { it * 1000 }
        } catch (_: Exception) {
            null
        }
    }
}

