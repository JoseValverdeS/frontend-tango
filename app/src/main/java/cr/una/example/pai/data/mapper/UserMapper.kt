package cr.una.example.pai.data.mapper

import cr.una.example.pai.data.remote.user.UserDto
import cr.una.example.pai.domain.model.User
import cr.una.example.pai.domain.model.auth.SignupRole

object UserMapper {
    fun toDomain(dto: UserDto): User = User(
        id = listOfNotNull(dto.id, dto.email).firstOrNull { !it.isNullOrBlank() }?.trim().orEmpty(),
        fullName = (dto.fullName ?: dto.email?.substringBefore('@') ?: "").trim(),
        email = dto.email?.trim().orEmpty(),
        degree = dto.degree,
        yearOfStudy = dto.yearOfStudy,
        university = dto.university,
        roles = dto.roles?.map { SignupRole(id = it.id, name = it.name) } ?: emptyList(),
        roleIds = dto.roleIds,
        active = dto.active
    )

    fun toDto(user: User): UserDto = UserDto(
        id = user.id.takeIf { it.isNotBlank() },
        fullName = user.fullName,
        email = user.email,
        degree = user.degree,
        yearOfStudy = user.yearOfStudy,
        university = user.university,
        roles = user.roles.map { cr.una.example.pai.data.remote.user.RoleDto(id = it.id, name = it.name) },
        roleIds = user.roleIds,
        active = user.active
    )
}

