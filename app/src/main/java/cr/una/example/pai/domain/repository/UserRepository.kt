package cr.una.example.pai.domain.repository

import cr.una.example.pai.domain.model.User
import cr.una.example.pai.domain.model.CreateUserRequest

interface UserRepository {
    suspend fun listUsers(authorization: String? = null): List<User>
    suspend fun getUserById(userId: String, authorization: String? = null): User
    suspend fun getUserByEmail(email: String, authorization: String? = null): User
    suspend fun createUser(request: CreateUserRequest, authorization: String? = null): User
    suspend fun signupUser(request: CreateUserRequest, authorization: String? = null): User
    suspend fun updateUser(userId: String, user: User, authorization: String? = null): User
    suspend fun patchUser(userId: String, user: User, authorization: String? = null): User
    suspend fun deleteUser(userId: String, authorization: String? = null)
}
