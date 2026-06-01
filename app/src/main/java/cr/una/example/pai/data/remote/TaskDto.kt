package cr.una.example.pai.data.remote

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class TaskDto(
    @SerializedName(value = "id", alternate = ["taskId", "task_id"])
    val id: String?,
    @SerializedName(value = "title", alternate = ["name", "taskTitle"])
    val title: String?,
    @SerializedName(value = "description", alternate = ["details", "notes", "taskDescription"])
    val description: String?,
    @SerializedName(value = "priority", alternate = ["priority_level", "priorityValue"])
    val priority: JsonElement?,
    @SerializedName(value = "priorityLevel", alternate = ["priority_value", "importanceLevel"])
    val priorityLevel: JsonElement?,
    @SerializedName(value = "priorityLabel", alternate = ["priorityName", "priorityText", "priority_label"])
    val priorityLabel: String?,
    @SerializedName(value = "status", alternate = ["taskStatus", "state", "task_status"])
    val status: String?,
    @SerializedName(value = "dueDate", alternate = ["deadline", "due_date"])
    val dueDate: String?,
    @SerializedName(value = "createdAt", alternate = ["createdOn", "created_at"])
    val createdAt: String?,
    @SerializedName(value = "updatedAt", alternate = ["updatedOn", "modifiedAt", "updated_at"])
    val updatedAt: String?,
    @SerializedName(value = "subjectId", alternate = ["subject_id", "subjectIdFk"])
    val subjectId: String?,
    @SerializedName(value = "userId", alternate = ["user_id", "userIdFk"])
    val userId: String?
)

data class TaskCreateDto(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("priority") val priority: Int,
    @SerializedName("deadline") val deadline: String?, // yyyy-MM-dd
    @SerializedName("status") val status: String?,     // "PENDING", etc.
    @SerializedName("userId") val userId: String,
    @SerializedName("subjectId") val subjectId: String
)