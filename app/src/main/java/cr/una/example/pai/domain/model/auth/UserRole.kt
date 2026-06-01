package cr.una.example.pai.domain.model.auth

/**
 * Roles soportados por la aplicación para habilitar características específicas.
 */
enum class UserRole {
    ADMIN,
    USER,
    UNKNOWN;

    companion object {
        private fun from(roleName: String?): UserRole {
            val normalized = roleName?.trim()?.uppercase().orEmpty()
            return when {
                normalized.contains("ADMIN") -> ADMIN
                normalized.isNotEmpty() -> USER
                else -> UNKNOWN
            }
        }

        fun fromRoles(roleNames: List<String>): UserRole {
            if (roleNames.isEmpty()) return UNKNOWN
            val parsedRoles = roleNames.map { from(it) }
            return when {
                parsedRoles.contains(ADMIN) -> ADMIN
                parsedRoles.any { it == USER } -> USER
                else -> UNKNOWN
            }
        }
    }
}
