package cr.una.example.pai.data.remote

import com.google.gson.annotations.SerializedName

data class StudyBlockDto(
    @SerializedName(value = "id", alternate = ["studyBlockId", "block_id"])
    val id: String?,

    @SerializedName(value = "startTime", alternate = ["start_time", "startDate"])
    val startTime: String?,

    @SerializedName(value = "endTime", alternate = ["end_time", "endDate"])
    val endTime: String?,

    @SerializedName(value = "priority", alternate = ["priority_level", "priorityValue"])
    val priority: Int?,

    @SerializedName(value = "status", alternate = ["state", "studyBlockStatus"])
    val status: String?,

    @SerializedName(value = "userId", alternate = ["user_id", "userIdFk"])
    val userId: String?,

    @SerializedName(value = "subjectId", alternate = ["subject_id", "subjectIdFk"])
    val subjectId: String?,

    @SerializedName(value = "taskId", alternate = ["task_id", "taskIdFk"])
    val taskId: String?
)

data class StudyBlockCreateDto(
    @SerializedName("startTime")
    val startTime: String, // formato ISO: "2025-11-06T08:00:00"

    @SerializedName("endTime")
    val endTime: String,   // formato ISO

    @SerializedName("priority")
    val priority: Int,

    @SerializedName("status")
    val status: String?,   // "PLANNED", "IN_PROGRESS", etc.

    @SerializedName("userId")
    val userId: String,

    @SerializedName("subjectId")
    val subjectId: String,

    @SerializedName("taskId")
    val taskId: String? = null
)
