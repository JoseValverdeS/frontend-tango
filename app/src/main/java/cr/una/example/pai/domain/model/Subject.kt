package cr.una.example.pai.domain.model

data class Subject(
    val id: String? = null,
    val name: String,
    val code: String? = null,
    val professor: String? = null,
    val weeklyHours: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val userId: String,
    val periodId: String
)

