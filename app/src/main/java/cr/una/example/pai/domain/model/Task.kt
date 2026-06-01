package cr.una.example.pai.domain.model

data class Task(
    val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val title: String = "",
    val description: String? = null,
    val priority: Int? = null,
    val priorityLabel: String? = null,
    val status: String? = null,
    val dueDate: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
