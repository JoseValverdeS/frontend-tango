package cr.una.example.pai.domain.repository

import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.domain.model.Subject

interface SubjectRepository {
    suspend fun getSubjectsByUser(userId: String, authorization: String? = null): List<SubjectDto>
    suspend fun createSubject(subject: Subject, authorization: String? = null): Subject
}
