package cr.una.example.pai.data.remote.user

import com.google.gson.JsonElement
import retrofit2.http.*

interface UserService {
    @GET("users")
    suspend fun listUsers(
        @Header("Authorization") authorization: String? = null
    ): JsonElement

    @GET("users/{userId}")
    suspend fun getUserById(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    ): UserDto

    @GET("users/email/{userEmail}")
    suspend fun getUserByEmail(
        @Path("userEmail") email: String,
        @Header("Authorization") authorization: String? = null
    ): UserDto

    @POST("users")
    suspend fun createUser(
        @Header("Authorization") authorization: String? = null,
        @Body user: CreateUserDto
    ): UserDto

    @POST("users/signup")
    suspend fun signupUser(
        @Header("Authorization") authorization: String? = null,
        @Body user: CreateUserDto
    ): UserDto

    @PUT("users/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null,
        @Body user: UserDto
    ): UserDto

    @PATCH("users/{userId}")
    suspend fun patchUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null,
        @Body user: UserDto
    ): UserDto

    @DELETE("users/{userId}")
    suspend fun deleteUser(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    )
}
