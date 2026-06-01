package cr.una.example.pai.data.remote

import retrofit2.http.GET
import retrofit2.http.Header

interface PeriodService {
    @GET("periods")
    suspend fun getPeriods(
        @Header("Authorization") authorization: String? = null
    ): List<PeriodDto>
}

