package cr.una.example.pai.data.repository

import cr.una.example.pai.data.mapper.TaskMapper
import cr.una.example.pai.data.remote.TaskService
import cr.una.example.pai.domain.model.Task
import cr.una.example.pai.domain.repository.TaskRepository
import javax.inject.Inject

class RemoteTaskRepository @Inject constructor(
    private val service: TaskService
) : TaskRepository {

    override suspend fun getTasksByUser(userId: String, authorization: String?): List<Task> =
        service.getTasksByUser(userId = userId, authorization = authorization)
            .map(TaskMapper::toDomain)

    override suspend fun getTaskById(taskId: String, authorization: String?): Task =
        TaskMapper.toDomain(service.getTaskById(id = taskId, authorization = authorization))

    override suspend fun createTask(task: Task, authorization: String?): Task {
        // Si en el dominio guardas dueDate como "dd/MM/yyyy", conviértelo antes:
        val deadlineIso = task.dueDate // lo convertiremos en el VM (ver abajo)
        val createDto = TaskMapper.toCreateDto(task, deadlineIso)
        val response = service.createTask(authorization = authorization, task = createDto)
        return TaskMapper.toDomain(response)
    }

    override suspend fun deleteTask(taskId: String, authorization: String?) {
        service.deleteTask(taskId, authorization)
    }

    override suspend fun updateTaskStatus(taskId: String, status: String, authorization: String?): Task {
        val request = mapOf("status" to status)
        val response = service.updateTaskStatus(taskId, request, authorization)
        return TaskMapper.toDomain(response)
    }
}
