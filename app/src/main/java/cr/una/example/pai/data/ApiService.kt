package cr.una.example.pai.data

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Define aquí los endpoints de tu API simulada
interface ApiService {
    @GET("eventos")
    suspend fun getEventos(): Response<List<Evento>>

    @GET("data")
    suspend fun getData(): Response<JsonElement>

    @POST("eventos")
    suspend fun addEvento(@Body evento: Evento): Response<Evento>
}

// Modelo de datos para eventos
data class Evento(
    val titulo: String,
    val fecha: String? = null,
    val hora: String,
    val tipo: String, // "clase", "tarea", "examen"
    val id: String? = null
)

// Ejemplo de modelo de datos
// Modifica según la respuesta de tu API
data class MyData(
    val id: Int,
    val name: String
)
