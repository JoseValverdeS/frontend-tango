package cr.una.example.pai.data.remote

import retrofit2.http.*

interface TaskService {
    @GET("tasks/user/{userId}")
    suspend fun getTasksByUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    ): List<TaskDto>

    @GET("tasks/{taskId}")
    suspend fun getTaskById(
        @Path("taskId") id: String,
        @Header("Authorization") authorization: String? = null
    ): TaskDto

    @POST("tasks")
    suspend fun createTask(
        @Header("Authorization") authorization: String? = null,
        @Body task: TaskCreateDto    // ⬅️ ahora usamos TaskCreateDto
    ): TaskDto

    @DELETE("tasks/{id}")
    suspend fun deleteTask(
        @Path("id") id: String,
        @Header("Authorization") authorization: String?
    )

    @PATCH("tasks/{id}/status")
    suspend fun updateTaskStatus(
        @Path("id") id: String,
        @Body statusUpdate: Map<String, String>,
        @Header("Authorization") authorization: String?
    ): TaskDto

}

