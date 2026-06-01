package cr.una.example.pai.domain.model

data class CreateUserRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val degree: String? = null,
    val yearOfStudy: Int? = null,
    val university: String? = null,
    val roleIds: List<String> = emptyList()
)

