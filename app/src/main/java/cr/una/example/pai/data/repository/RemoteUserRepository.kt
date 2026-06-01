package cr.una.example.pai.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import cr.una.example.pai.data.mapper.UserMapper
import cr.una.example.pai.data.remote.user.CreateUserDto
import cr.una.example.pai.data.remote.user.UserDto
import cr.una.example.pai.data.remote.user.UserService
import cr.una.example.pai.domain.model.User
import cr.una.example.pai.domain.model.CreateUserRequest
import cr.una.example.pai.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Named

class RemoteUserRepository @Inject constructor(
    private val service: UserService,
    @Named("mockGson") private val gson: Gson
) : UserRepository {
    override suspend fun listUsers(authorization: String?): List<User> {
        val json = service.listUsers(authorization)
        return when {
            json.isJsonArray -> {
                val type = object : TypeToken<List<UserDto>>() {}.type
                val dtos: List<UserDto> = gson.fromJson(json, type)
                dtos.map(UserMapper::toDomain)
            }
            json.isJsonObject -> {
                val dto: UserDto = gson.fromJson(json, UserDto::class.java)
                listOf(dto).map(UserMapper::toDomain)
            }
            else -> emptyList()
        }
    }

    override suspend fun getUserById(userId: String, authorization: String?): User =
        UserMapper.toDomain(service.getUserById(userId, authorization))

    override suspend fun getUserByEmail(email: String, authorization: String?): User =
        UserMapper.toDomain(service.getUserByEmail(email, authorization))

    override suspend fun createUser(request: CreateUserRequest, authorization: String?): User =
        UserMapper.toDomain(
            service.createUser(
                authorization = authorization,
                user = CreateUserDto(
                    fullName = request.fullName,
                    email = request.email,
                    password = request.password,
                    degree = request.degree,
                    yearOfStudy = request.yearOfStudy,
                    university = request.university,
                    roleIds = request.roleIds
                )
            )
        )

    override suspend fun signupUser(request: CreateUserRequest, authorization: String?): User =
        UserMapper.toDomain(
            service.signupUser(
                authorization = authorization,
                user = CreateUserDto(
                    fullName = request.fullName,
                    email = request.email,
                    password = request.password,
                    degree = request.degree,
                    yearOfStudy = request.yearOfStudy,
                    university = request.university,
                    roleIds = request.roleIds
                )
            )
        )

    override suspend fun updateUser(userId: String, user: User, authorization: String?): User =
        UserMapper.toDomain(service.updateUser(userId, authorization, UserMapper.toDto(user)))

    override suspend fun patchUser(userId: String, user: User, authorization: String?): User =
        UserMapper.toDomain(service.patchUser(userId, authorization, UserMapper.toDto(user)))

    override suspend fun deleteUser(userId: String, authorization: String?) {
        service.deleteUser(userId, authorization)
    }
}
