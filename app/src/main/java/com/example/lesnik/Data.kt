package com.example.lesnik

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class Vertex(val lat: Double, val lon: Double)
data class Animal(val name: String, val category: String, val season: String, val active: Boolean)
data class HuntingArea(
    val id: Int, val name: String, val area: Int, val distance: Int,
    val boundary: List<Vertex>, val contact: String, val animals: List<Animal>
) {
    val isOpen get() = animals.any { it.active }
}

sealed interface UiState {
    data object Loading : UiState
    data object Empty : UiState
    data object Error : UiState
    data class Success(val areas: List<HuntingArea>) : UiState
}

object DataRepository {
    const val DELAY_MS = 2000L
    const val NEAR_DISTANCE = 20
    const val MODE = "normal" // error, empty

    suspend fun loadAreas(context: Context, areaId: Int? = null): List<HuntingArea> =
        withContext(Dispatchers.IO) {
            delay(DELAY_MS)
            if (MODE == "error") error("Demo")
            if (MODE == "empty") return@withContext emptyList<HuntingArea>()
            val data = JSONArray(context.assets.open("areas.json").bufferedReader().use { it.readText() })
            List(data.length()) { i ->
                val item = data.getJSONObject(i)
                val points = item.getJSONArray("boundary")
                val animals = item.getJSONArray("animals")
                require(points.length() >= 3)
                HuntingArea(
                    id = item.getInt("id"),
                    name = item.getString("name"),
                    area = item.getInt("area"),
                    distance = item.getInt("distance"),
                    contact = item.getString("contact"),
                    boundary = List(points.length()) { j ->
                        val point = points.getJSONArray(j)
                        Vertex(point.getDouble(0), point.getDouble(1))
                    },
                    animals = List(animals.length()) { j ->
                        val a = animals.getJSONObject(j)
                        Animal(a.getString("name"), a.getString("category"),
                            a.getString("season"), a.getBoolean("active"))
                    }
                )
            }.filter { areaId == null || areaId == it.id }
        }
}
