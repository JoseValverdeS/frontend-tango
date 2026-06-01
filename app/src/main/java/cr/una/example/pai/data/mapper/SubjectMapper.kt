package cr.una.example.pai.data.mapper

import cr.una.example.pai.data.remote.SubjectCreateDto
import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.domain.model.Subject

object SubjectMapper {

    fun toDomain(dto: SubjectDto): Subject {
        return Subject(
            id = dto.id,
            name = dto.name,
            code = dto.code,
            professor = dto.professor,
            weeklyHours = dto.weeklyHours,
            startDate = dto.startDate,
            endDate = dto.endDate,
            userId = dto.userId,
            periodId = dto.periodId
        )
    }

    fun toCreateDto(subject: Subject): SubjectCreateDto {
        return SubjectCreateDto(
            name = subject.name,
            code = subject.code,
            professor = subject.professor,
            weeklyHours = subject.weeklyHours,
            startDate = subject.startDate,
            endDate = subject.endDate,
            userId = subject.userId,
            periodId = subject.periodId
        )
    }
}

