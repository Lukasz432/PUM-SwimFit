package com.example.swimfit

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen(
    onSaveWorkout: (SwimWorkout) -> Unit
) {
    val context = LocalContext.current
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }
    var selectedStyle by remember { mutableStateOf(swimStyles.first()) }
    var poolLengthMeters by remember { mutableIntStateOf(25) }
    var lapTimes by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showSaveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            elapsedSeconds += 1L
        }
    }

    val calculatedDistance = lapTimes.size * poolLengthMeters
    val estimatedCalories = calculateCalories(selectedStyle, elapsedSeconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Stoper treningowy",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = when {
                        isRunning -> "Trening w trakcie"
                        elapsedSeconds > 0L -> "Wstrzymano"
                        else -> "Gotowy do startu"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = formatDuration(elapsedSeconds),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Baseny: ${lapTimes.size} ($calculatedDistance m) • ~$estimatedCalories kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Styl pływania",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(swimStyles) { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = { Text(style) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Długość basenu",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(25, 50).forEach { length ->
                    FilterChip(
                        selected = poolLengthMeters == length,
                        onClick = { poolLengthMeters = length },
                        label = { Text("$length m") }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier.weight(1f)
            ) {
                if (!isRunning) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    when {
                        isRunning -> "Pauza"
                        elapsedSeconds > 0L -> "Wznów"
                        else -> "Start"
                    }
                )
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    elapsedSeconds = 0L
                    lapTimes = emptyList()
                },
                enabled = elapsedSeconds > 0L || lapTimes.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledTonalButton(
                onClick = { lapTimes = listOf(elapsedSeconds) + lapTimes },
                enabled = elapsedSeconds > 0L,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("+1 basen")
            }

            Button(
                onClick = {
                    isRunning = false
                    showSaveDialog = true
                },
                enabled = elapsedSeconds > 0L,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Zapisz")
            }
        }

        if (lapTimes.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Międzyczasy basenów",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider()
                    lapTimes.forEachIndexed { index, splitTime ->
                        val lapNumber = lapTimes.size - index
                        val distanceAtLap = lapNumber * poolLengthMeters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Basen #$lapNumber ($distanceAtLap m)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = formatDuration(splitTime),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveStopwatchDialog(
            style = selectedStyle,
            durationSeconds = elapsedSeconds,
            suggestedDistance = if (calculatedDistance > 0) calculatedDistance else poolLengthMeters * 4,
            lapsCount = lapTimes.size,
            onDismiss = { showSaveDialog = false },
            onConfirm = { distance, notes ->
                val workout = SwimWorkout(
                    style = selectedStyle,
                    distanceMeters = distance,
                    durationSeconds = elapsedSeconds,
                    calories = calculateCalories(selectedStyle, elapsedSeconds),
                    notes = notes
                )
                onSaveWorkout(workout)
                Toast.makeText(
                    context,
                    "Zapisano trening ze stopera!",
                    Toast.LENGTH_SHORT
                ).show()
                elapsedSeconds = 0L
                lapTimes = emptyList()
                showSaveDialog = false
            }
        )
    }
}

@Composable
private fun SaveStopwatchDialog(
    style: String,
    durationSeconds: Long,
    suggestedDistance: Int,
    lapsCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (distanceMeters: Int, notes: String) -> Unit
) {
    var distanceText by remember { mutableStateOf(suggestedDistance.toString()) }
    var notesText by remember {
        mutableStateOf(
            if (lapsCount > 0) "Stoper ($lapsCount basenów)" else "Trening ze stopera"
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zapisz trening") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Styl: $style • Czas: ${formatDuration(durationSeconds)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Przepłynięty dystans (m)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Notatka (opcjonalnie)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val distance = distanceText.toIntOrNull()
                    if (distance == null || distance <= 0) {
                        errorMessage = "Wpisz dystans większy od zera."
                    } else {
                        onConfirm(distance, notesText.trim())
                    }
                }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}