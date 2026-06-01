package cr.una.example.pai.domain.repository

import cr.una.example.pai.data.remote.StudyBlockCreateDto
import cr.una.example.pai.data.remote.StudyBlockDto

interface StudyBlockRepository {
    suspend fun getStudyBlocksByUser(userId: String): Result<List<StudyBlockDto>>
    suspend fun createStudyBlock(request: StudyBlockCreateDto): Result<StudyBlockDto>
}
