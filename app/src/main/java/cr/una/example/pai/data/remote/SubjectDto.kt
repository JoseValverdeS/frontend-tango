package cr.una.example.pai.data.remote

import com.google.gson.annotations.SerializedName

data class SubjectDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String?,
    @SerializedName("professor") val professor: String?,
    @SerializedName("weeklyHours") val weeklyHours: Int?,
    @SerializedName("startDate") val startDate: String?,
    @SerializedName("endDate") val endDate: String?,
    @SerializedName("userId") val userId: String,
    @SerializedName("periodId") val periodId: String
)
