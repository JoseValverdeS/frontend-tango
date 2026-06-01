package cr.una.example.pai.data.mapper

import cr.una.example.pai.data.remote.TaskDto
import cr.una.example.pai.domain.model.Task
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import cr.una.example.pai.data.remote.TaskCreateDto

object TaskMapper {
    fun toDomain(dto: TaskDto): Task =
        Task(
            id = dto.id.orEmpty(),
            title = dto.title?.takeIf { it.isNotBlank() } ?: "(sin título)",
            description = dto.description?.takeIf { it.isNotBlank() },
            priority = resolvePriority(dto) ?: 1,
            priorityLabel = dto.priorityLabel?.takeIf { it.isNotBlank() }?.replace('_', ' '),
            status = dto.status?.takeIf { it.isNotBlank() },
            dueDate = dto.dueDate?.takeIf { it.isNotBlank() },
            createdAt = dto.createdAt?.takeIf { it.isNotBlank() },
            updatedAt = dto.updatedAt?.takeIf { it.isNotBlank() },
            subjectId = dto.subjectId?.takeIf { it.isNotBlank() } ?: "",
            userId = dto.userId?.takeIf { it.isNotBlank() } ?: ""
        )


    private fun resolvePriority(dto: TaskDto): Int? {
        parseInt(dto.priority)?.let { return it }
        parseInt(dto.priorityLevel)?.let { return it }
        parseString(dto.priorityLevel)?.let { label ->
            label.toIntOrNull()?.let { return it }
            priorityFromLabel(label)?.let { return it }
        }
        parseString(dto.priority)?.let { label ->
            label.toIntOrNull()?.let { return it }
            priorityFromLabel(label)?.let { return it }
        }
        val normalized = dto.priorityLabel?.takeIf { it.isNotBlank() }?.trim()?.lowercase() ?: return null
        return priorityFromLabel(normalized) ?: normalized.toIntOrNull()
    }

    private fun parseInt(element: JsonElement?): Int? = when (val primitive = element.asPrimitiveOrNull()) {
        null -> null
        else -> primitive.intOrNull()
    }

    private fun parseString(element: JsonElement?): String? = when (val primitive = element.asPrimitiveOrNull()) {
        null -> null
        else -> try {
            primitive.asString
        } catch (_: UnsupportedOperationException) {
            primitive.toString()
        }
    }?.trim()?.takeIf { it.isNotEmpty() }

    private fun JsonElement?.asPrimitiveOrNull(): JsonPrimitive? = when {
        this == null || this.isJsonNull -> null
        this is JsonPrimitive -> this
        else -> null
    }

    private fun JsonPrimitive.intOrNull(): Int? = when {
        isNumber -> try {
            asNumber.toInt()
        } catch (_: NumberFormatException) {
            null
        }
        isString -> contentToString().toIntOrNull()
        else -> null
    }

    private fun JsonPrimitive.contentToString(): String = try {
        asString
    } catch (_: UnsupportedOperationException) {
        toString()
    }

    private fun priorityFromLabel(label: String): Int? = when (label.replace('_', ' ').trim().lowercase()) {
        "alta", "alto", "high" -> 3
        "media", "medio", "medium" -> 2
        "baja", "bajo", "low" -> 1
        else -> null
    }

    fun toDto(task: Task): TaskDto {
        return TaskDto(
            id = task.id,
            title = task.title,
            description = task.description,
            priority = task.priority?.let { JsonPrimitive(it) },
            priorityLevel = null,
            priorityLabel = task.priorityLabel,
            status = task.status,
            dueDate = task.dueDate,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt,
            subjectId = task.subjectId,
            userId = task.userId
        )
    }

    fun toCreateDto(task: Task, deadlineIso: String?): TaskCreateDto {
        return TaskCreateDto(
            title = task.title,
            description = task.description,
            priority = task.priority ?: 1,
            deadline = deadlineIso,               // yyyy-MM-dd
            status = task.status ?: "PENDING",
            userId = task.userId,
            subjectId = task.subjectId
        )
    }

}
