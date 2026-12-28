package com.example.swimfit

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HistoryScreen(
    workouts: List<SwimWorkout>,
    onDeleteWorkout: (Long) -> Unit,
    onAddWorkout: (SwimWorkout) -> Unit
) {
    val context = LocalContext.current
    val styleFilters = listOf("Wszystkie") + swimStyles
    var selectedStyle by remember { mutableStateOf("Wszystkie") }
    var workoutToDelete by remember { mutableStateOf<SwimWorkout?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredWorkouts = if (selectedStyle == "Wszystkie") {
        workouts
    } else {
        workouts.filter { it.style == selectedStyle }
    }

    val filteredDistance = filteredWorkouts.sumOf { it.distanceMeters }
    val filteredDuration = filteredWorkouts.sumOf { it.durationSeconds }
    val filteredCalories = filteredWorkouts.sumOf { it.calories }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historia treningów",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dodaj")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(styleFilters) { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = { Text(style) }
                    )
                }
            }
        }

        if (filteredWorkouts.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (selectedStyle == "Wszystkie") {
                                "Podsumowanie wszystkich treningów (${filteredWorkouts.size})"
                            } else {
                                "Podsumowanie – $selectedStyle (${filteredWorkouts.size})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$filteredDistance m • ${formatDuration(filteredDuration)} • $filteredCalories kcal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            items(filteredWorkouts, key = { it.id }) { workout ->
                WorkoutHistoryCard(
                    workout = workout,
                    onDeleteClick = { workoutToDelete = workout }
                )
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (selectedStyle == "Wszystkie") {
                                "Brak zapisanych treningów."
                            } else {
                                "Brak treningów dla stylu: $selectedStyle."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Dodaj trening ręcznie, ukończ plan albo użyj stopera.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    if (workoutToDelete != null) {
        val target = workoutToDelete!!
        AlertDialog(
            onDismissRequest = { workoutToDelete = null },
            title = { Text("Usuń trening") },
            text = {
                Text("Czy na pewno chcesz usunąć trening: ${target.style} • ${target.distanceMeters} m (${target.date})?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWorkout(target.id)
                        workoutToDelete = null
                        Toast.makeText(context, "Usunięto trening", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(onClick = { workoutToDelete = null }) {
                    Text("Anuluj")
                }
            }
        )
    }

    if (showAddDialog) {
        AddWorkoutDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newWorkout ->
                onAddWorkout(newWorkout)
                showAddDialog = false
                Toast.makeText(context, "Dodano trening", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun WorkoutHistoryCard(
    workout: SwimWorkout,
    onDeleteClick: () -> Unit
) {
    val paceText = if (workout.distanceMeters > 0 && workout.durationSeconds > 0) {
        val secPer100m = (workout.durationSeconds * 100L) / workout.distanceMeters
        "${formatDuration(secPer100m)} / 100 m"
    } else {
        null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${workout.style} • ${workout.distanceMeters} m",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = workout.date,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Usuń trening",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = buildString {
                    append("Czas: ${formatDuration(workout.durationSeconds)}")
                    append(" • ${workout.calories} kcal")
                    if (paceText != null) {
                        append(" • Tempo: $paceText")
                    }
                },
                style = MaterialTheme.typography.bodyMedium
            )

            if (workout.notes.isNotBlank()) {
                Text(
                    text = "Notatka: ${workout.notes}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}