package cr.una.example.pai.data.remote.user

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName(value = "id", alternate = ["userId"]) val id: String? = null,
    @SerializedName(value = "fullName", alternate = ["name", "full_name"]) val fullName: String? = null,
    @SerializedName(value = "email") val email: String? = null,
    @SerializedName(value = "password") val password: String? = null,
    @SerializedName(value = "degree") val degree: String? = null,
    @SerializedName(value = "yearOfStudy", alternate = ["year_of_study"]) val yearOfStudy: Int? = null,
    @SerializedName(value = "university") val university: String? = null,
    @SerializedName(value = "roles") val roles: List<RoleDto>? = null,
    @SerializedName(value = "roleIds", alternate = ["role_ids"]) val roleIds: List<String> = emptyList(),
    @SerializedName(value = "active", alternate = ["enabled", "isActive"]) val active: Boolean? = null
)

data class RoleDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null
)

// Payload específico para creación/registro de usuario
// Incluye contraseña y permite enviar roleIds

data class CreateUserDto(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("degree") val degree: String? = null,
    @SerializedName("yearOfStudy") val yearOfStudy: Int? = null,
    @SerializedName("university") val university: String? = null,
    @SerializedName("roleIds") val roleIds: List<String> = emptyList()
)
