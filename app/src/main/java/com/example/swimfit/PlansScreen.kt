package com.example.swimfit

import android.widget.Toast
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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

private data class SwimStyleGuide(
    val name: String,
    val kcalPerMin: String,
    val tip: String
)

private val swimStyleGuides = listOf(
    SwimStyleGuide(
        name = "Kraul",
        kcalPerMin = "~9,5 kcal/min",
        tip = "Najszybszy styl. Utrzymuj biodra wysoko i bierz oddech regularnie co 2 lub 3 ruchy."
    ),
    SwimStyleGuide(
        name = "Żabka",
        kcalPerMin = "~8,0 kcal/min",
        tip = "Dobry styl na dłuższe pływanie. Pamiętaj o fazie poślizgu i nie zadzieraj głowy zbyt wysoko."
    ),
    SwimStyleGuide(
        name = "Grzbiet",
        kcalPerMin = "~7,5 kcal/min",
        tip = "Świetnie odciąża kręgosłup. Patrz prosto w sufit i pracuj równo nogami z bioder."
    ),
    SwimStyleGuide(
        name = "Motylek",
        kcalPerMin = "~11,5 kcal/min",
        tip = "Najbardziej wymagający styl. Ruch zaczynaj od klatki piersiowej i wykonuj falę całym ciałem."
    ),
    SwimStyleGuide(
        name = "Zmienny",
        kcalPerMin = "~9,0 kcal/min",
        tip = "Łączy wszystkie cztery style, dzięki czemu równomiernie angażuje całe ciało."
    )
)

@Composable
fun PlansScreen(
    onCompletePlan: (SwimWorkout) -> Unit,
    onNavigateToStopwatch: () -> Unit
) {
    val context = LocalContext.current
    val levels = listOf("Wszystkie", "Początkujący", "Średniozaawansowany", "Zaawansowany")
    var selectedLevel by remember { mutableStateOf("Wszystkie") }
    var expandedPlanId by remember { mutableStateOf<Int?>(null) }

    val filteredPlans = if (selectedLevel == "Wszystkie") {
        defaultTrainingPlans
    } else {
        defaultTrainingPlans.filter { it.level == selectedLevel }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Plany treningowe",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(levels) { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = { selectedLevel = level },
                        label = { Text(level) }
                    )
                }
            }
        }

        items(filteredPlans, key = { it.id }) { plan ->
            val isExpanded = expandedPlanId == plan.id
            TrainingPlanCard(
                plan = plan,
                isExpanded = isExpanded,
                onToggleExpand = {
                    expandedPlanId = if (isExpanded) null else plan.id
                },
                onComplete = {
                    val durationSeconds = plan.durationMinutes * 60L
                    val style = when (plan.id) {
                        4 -> "Grzbiet"
                        3 -> "Zmienny"
                        else -> "Kraul"
                    }
                    val workout = SwimWorkout(
                        style = style,
                        distanceMeters = plan.distanceMeters,
                        durationSeconds = durationSeconds,
                        calories = calculateCalories(style, durationSeconds),
                        notes = "Plan: ${plan.title}"
                    )
                    onCompletePlan(workout)
                    Toast.makeText(
                        context,
                        "Zapisano trening: ${plan.title}",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onStartStopwatch = onNavigateToStopwatch
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Poradnik stylów pływania",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(swimStyleGuides) { guide ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = guide.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = guide.kcalPerMin,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = guide.tip,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainingPlanCard(
    plan: TrainingPlan,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onComplete: () -> Unit,
    onStartStopwatch: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${plan.level} • ${plan.distanceMeters} m • ~${plan.durationMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (isExpanded) "Zwiń plan" else "Rozwiń plan"
                )
            }

            Text(
                text = plan.description,
                style = MaterialTheme.typography.bodyMedium
            )

            if (isExpanded) {
                HorizontalDivider()
                Text(
                    text = "Przebieg treningu:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                plan.steps.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Wykonano")
                    }

                    OutlinedButton(
                        onClick = onStartStopwatch,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Stoper")
                    }
                }
            }
        }
    }
}