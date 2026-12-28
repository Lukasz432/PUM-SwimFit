package com.example.swimfit

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SwimWorkout(
    val id: Long = System.currentTimeMillis(),
    val date: String = getCurrentDateFormatted(),
    val style: String,
    val distanceMeters: Int,
    val durationSeconds: Long,
    val calories: Int,
    val notes: String = ""
)

data class TrainingPlan(
    val id: Int,
    val title: String,
    val level: String,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val description: String,
    val steps: List<String>
)

val swimStyles = listOf("Kraul", "Żabka", "Grzbiet", "Motylek", "Zmienny")

val defaultTrainingPlans = listOf(
    TrainingPlan(
        id = 1,
        title = "Rozruch na start",
        level = "Początkujący",
        distanceMeters = 500,
        durationMinutes = 20,
        description = "Spokojny trening wprowadzający dla poprawy techniki i oddechu.",
        steps = listOf(
            "100 m – spokojna rozgrzewka (dowolny styl)",
            "4 × 50 m – kraul z przerwą 30 s",
            "100 m – żabka w równym tempie",
            "100 m – luźne rozpływanie na plecach"
        )
    ),
    TrainingPlan(
        id = 2,
        title = "Wytrzymałość w kraulu",
        level = "Średniozaawansowany",
        distanceMeters = 1200,
        durationMinutes = 35,
        description = "Budowanie bazy tlenowej i utrzymanie równego tempa na dłuższym dystansie.",
        steps = listOf(
            "200 m – rozgrzewka (100 m kraul + 100 m grzbiet)",
            "4 × 150 m – kraul w umiarkowanym tempie (przerwa 25 s)",
            "200 m – same nogi z deską lub spokojna żabka",
            "200 m – schłodzenie w wolnym tempie"
        )
    ),
    TrainingPlan(
        id = 3,
        title = "Interwały szybkościowe",
        level = "Zaawansowany",
        distanceMeters = 1800,
        durationMinutes = 45,
        description = "Dynamiczny trening interwałowy poprawiający prędkość i wydolność.",
        steps = listOf(
            "300 m – rozgrzewka stylem zmiennym",
            "8 × 100 m – mocny kraul (przerwa 20 s)",
            "4 × 100 m – styl zmienny w średnim tempie (przerwa 30 s)",
            "300 m – spokojne rozpływanie na koniec"
        )
    ),
    TrainingPlan(
        id = 4,
        title = "Zdrowy kręgosłup",
        level = "Początkujący",
        distanceMeters = 700,
        durationMinutes = 25,
        description = "Trening odciążający plecy z naciskiem na styl grzbietowy.",
        steps = listOf(
            "100 m – spokojna rozgrzewka na plecach",
            "6 × 50 m – grzbiet z długim pociągnięciem (przerwa 20 s)",
            "200 m – kraul z regularnym oddechem na obie strony",
            "100 m – luźny grzbiet na rozluźnienie"
        )
    )
)

fun getCurrentDateFormatted(): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date())
}

fun formatDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format(Locale.getDefault(), "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    }
}

fun calculateCalories(style: String, durationSeconds: Long): Int {
    val minutes = durationSeconds / 60.0
    val kcalPerMinute = when (style) {
        "Motylek" -> 11.5
        "Kraul" -> 9.5
        "Zmienny" -> 9.0
        "Żabka" -> 8.0
        "Grzbiet" -> 7.5
        else -> 8.0
    }
    return (minutes * kcalPerMinute).toInt()
}

class WorkoutRepository(private val context: Context) {
    private val prefs by lazy {
        context.getSharedPreferences("swimfit_prefs", Context.MODE_PRIVATE)
    }
    private val keyWorkouts = "workouts_json"

    fun loadWorkouts(): List<SwimWorkout> {
        return try {
            val jsonString = prefs.getString(keyWorkouts, null) ?: return emptyList()
            val list = mutableListOf<SwimWorkout>()
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    SwimWorkout(
                        id = obj.getLong("id"),
                        date = obj.getString("date"),
                        style = obj.getString("style"),
                        distanceMeters = obj.getInt("distanceMeters"),
                        durationSeconds = obj.getLong("durationSeconds"),
                        calories = obj.getInt("calories"),
                        notes = obj.optString("notes", "")
                    )
                )
            }
            list.sortedByDescending { it.id }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveWorkouts(workouts: List<SwimWorkout>) {
        val jsonArray = JSONArray()
        workouts.forEach { workout ->
            val obj = JSONObject().apply {
                put("id", workout.id)
                put("date", workout.date)
                put("style", workout.style)
                put("distanceMeters", workout.distanceMeters)
                put("durationSeconds", workout.durationSeconds)
                put("calories", workout.calories)
                put("notes", workout.notes)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(keyWorkouts, jsonArray.toString()).apply()
    }

    fun addWorkout(workout: SwimWorkout): List<SwimWorkout> {
        val updated = listOf(workout) + loadWorkouts()
        saveWorkouts(updated)
        return updated
    }

    fun deleteWorkout(id: Long): List<SwimWorkout> {
        val updated = loadWorkouts().filterNot { it.id == id }
        saveWorkouts(updated)
        return updated
    }
}