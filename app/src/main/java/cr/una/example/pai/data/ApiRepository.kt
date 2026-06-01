package cr.una.example.pai.data

import com.google.gson.Gson
import com.google.gson.JsonElement
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Named

class ApiRepository @Inject constructor(
    // Por defecto usamos el MOCK. Si quieres usar el real, cambia "mock" por "real".
    @Named("mock") private val apiService: ApiService
) {
    suspend fun fetchData(): Result<MyData> {
        try {
            val response: Response<JsonElement> = apiService.getData()
            if (!response.isSuccessful) return Result.failure(IllegalStateException("HTTP ${response.code()}"))
            val body = response.body() ?: return Result.failure(IllegalStateException("Respuesta vacía"))
            val gson = Gson()
            val myData: MyData = when {
                body.isJsonArray -> {
                    val arr = body.asJsonArray
                    if (arr.size() == 0) return Result.failure(IllegalStateException("Array vacío"))
                    gson.fromJson(arr[0], MyData::class.java)
                }
                body.isJsonObject -> gson.fromJson(body, MyData::class.java)
                else -> return Result.failure(IllegalStateException("Formato JSON inesperado"))
            }
            return Result.success(myData)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun eventos(): Result<List<Evento>> = try {
        apiService.getEventos().toResult()
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addEvento(evento: Evento): Result<Evento> = try {
        apiService.addEvento(evento).toResult()
    } catch (e: Exception) {
        Result.failure(e)
    }
}

private inline fun <reified T> Response<T>.toResult(): Result<T> =
    if (isSuccessful) {
        body()?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("Respuesta vacía"))
    } else {
        Result.failure(IllegalStateException("HTTP ${code()}"))
    }
