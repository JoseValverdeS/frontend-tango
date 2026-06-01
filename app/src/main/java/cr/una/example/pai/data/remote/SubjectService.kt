package cr.una.example.pai.data.remote

import retrofit2.http.*

interface SubjectService {

    @GET("subjects/user/{userId}")
    suspend fun getSubjectsByUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    ): List<SubjectDto>

    @POST("subjects")
    suspend fun createSubject(
        @Header("Authorization") authorization: String? = null,
        @Body subject: SubjectCreateDto
    ): SubjectDto
}
