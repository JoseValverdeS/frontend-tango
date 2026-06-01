package cr.una.example.pai.data.repository

import cr.una.example.pai.data.mapper.SubjectMapper
import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.data.remote.SubjectService
import cr.una.example.pai.domain.model.Subject
import cr.una.example.pai.domain.repository.SubjectRepository
import javax.inject.Inject

class RemoteSubjectRepository @Inject constructor(
    private val service: SubjectService
) : SubjectRepository {
    override suspend fun getSubjectsByUser(userId: String, authorization: String?): List<SubjectDto> {
        return service.getSubjectsByUser(userId, authorization)
    }

    override suspend fun createSubject(subject: Subject, authorization: String?): Subject {
        val createDto = SubjectMapper.toCreateDto(subject)
        val response = service.createSubject(authorization = authorization, subject = createDto)
        return SubjectMapper.toDomain(response)
    }
}
