package cr.una.example.pai.domain.model

import cr.una.example.pai.domain.model.auth.SignupRole

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val degree: String? = null,
    val yearOfStudy: Int? = null,
    val university: String? = null,
    val roles: List<SignupRole> = emptyList(),
    val roleIds: List<String> = emptyList(),
    val active: Boolean? = null
) {
    val initials: String get() = fullName.split(" ")
        .filter { it.isNotBlank() }
        .map { it.trim().firstOrNull()?.uppercaseChar() ?: ' ' }
        .joinToString("")
        .take(2)
    val primaryRoleLabel: String get() =
        when {
            roles.any { (it.name ?: "").contains("ADMIN", ignoreCase = true) } -> "Administrador"
            else -> "Usuario"
        }
}

