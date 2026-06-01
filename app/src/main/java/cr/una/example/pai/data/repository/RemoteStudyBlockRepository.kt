package cr.una.example.pai.data.repository

import cr.una.example.pai.data.remote.StudyBlockCreateDto
import cr.una.example.pai.data.remote.StudyBlockDto
import cr.una.example.pai.data.remote.StudyBlockService
import cr.una.example.pai.domain.repository.StudyBlockRepository
import javax.inject.Inject

class RemoteStudyBlockRepository @Inject constructor(
    private val api: StudyBlockService
) : StudyBlockRepository {

    override suspend fun getStudyBlocksByUser(userId: String): Result<List<StudyBlockDto>> = try {
        val response = api.getByUser(userId)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun createStudyBlock(request: StudyBlockCreateDto): Result<StudyBlockDto> = try {
        val response = api.create(studyBlock = request)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
