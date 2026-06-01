package cr.una.example.pai.data.remote.security

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Header
import retrofit2.http.Path

interface RoleService {
    @POST("roles/user/{userId}/role/{roleId}")
    suspend fun assignRoleToUser(
        @Path("userId") userId: String,
        @Path("roleId") roleId: String
    ): Response<Unit>

    @GET("roles/user/{userId}/roles")
    suspend fun getUserRoles(
        @Path("userId") userId: String,
        @Header("Authorization") authorization: String? = null
    ): Response<List<UserRoleDto>>
}

data class UserRoleDto(
    @SerializedName("name") val name: String? = null
)
