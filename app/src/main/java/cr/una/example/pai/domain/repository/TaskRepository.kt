package cr.una.example.pai.domain.repository

import cr.una.example.pai.domain.model.Task

interface TaskRepository {
    suspend fun getTasksByUser(userId: String, authorization: String? = null): List<Task>
    suspend fun getTaskById(taskId: String, authorization: String? = null): Task

    suspend fun createTask(task: Task, authorization: String? = null): Task

    suspend fun deleteTask(taskId: String, authorization: String?)

    suspend fun updateTaskStatus(taskId: String, status: String, authorization: String?): Task
}

