package cr.una.example.pai.data

import com.google.gson.Gson
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET

class MockApiService : ApiService {
    private val eventos = mutableListOf(
        Evento("Matemáticas", "26 Ago", "08:00", "clase"),
        Evento("Entrega Ensayo Historia", "28 Ago", "23:59", "tarea"),
        Evento("Historia", "29 Ago", "10:00", "clase"),
        Evento("Examen Ciencias", "30 Ago", "14:00", "examen"),
        Evento("Literatura", "2 Sep", "13:00", "clase")
    )

    override suspend fun getEventos(): Response<List<Evento>> {
        // Simula éxito
        return Response.success(eventos)
    }

    override suspend fun addEvento(evento: Evento): Response<Evento> {
        // Simula éxito y agrega el evento
        eventos.add(evento)
        return Response.success(evento)
    }

    // Métodos de ejemplo existentes
    override suspend fun getData(): Response<JsonElement> {
        val mockData = MyData(id = 1, name = "Mock User")
        val gson = Gson()
        // Devolvemos un array con el objeto para simular la respuesta remota que puede ser un array
        val element: JsonElement = gson.toJsonTree(listOf(mockData))
        return Response.success(element)
    }
}
