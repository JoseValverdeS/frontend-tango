package cr.una.example.pai.data.remote

import com.google.gson.annotations.SerializedName

data class PeriodDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("year") val year: Int?,
    @SerializedName("startDate") val startDate: String?,
    @SerializedName("endDate") val endDate: String?
)

