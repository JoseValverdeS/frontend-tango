package cr.una.example.pai.data.remote

import retrofit2.http.*

interface StudyBlockService {

    @GET("study-blocks/user/{userId}")
    suspend fun getByUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    ): List<StudyBlockDto>

    @POST("study-blocks")
    suspend fun create(
        @Header("Authorization") authorization: String? = null,
        @Body studyBlock: StudyBlockCreateDto
    ): StudyBlockDto
}
