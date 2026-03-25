package com.example.gymtracker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.gymtracker.ui.theme.GymTrackerTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GymTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GymTrackerApp()
                }
            }
        }
    }
}

data class ExerciseItem(
    val name: String,
    val reps: String,
    val completed: Boolean = false
)

data class DayWorkout(
    var focus: String = "",
    val exercises: List<ExerciseItem> = emptyList()
)

fun defaultWorkoutMap(): MutableMap<String, DayWorkout> {
    return mutableMapOf(
        "Monday" to DayWorkout(),
        "Tuesday" to DayWorkout(),
        "Wednesday" to DayWorkout(),
        "Thursday" to DayWorkout(),
        "Friday" to DayWorkout(),
        "Saturday" to DayWorkout(),
        "Sunday" to DayWorkout()
    )
}

fun loadWorkouts(context: Context): MutableMap<String, DayWorkout> {
    val sharedPreferences = context.getSharedPreferences("gym_tracker_prefs", Context.MODE_PRIVATE)
    val json = sharedPreferences.getString("workout_data", null) ?: return defaultWorkoutMap()

    return try {
        val type = object : TypeToken<MutableMap<String, DayWorkout>>() {}.type
        Gson().fromJson<MutableMap<String, DayWorkout>>(json, type) ?: defaultWorkoutMap()
    } catch (_: Exception) {
        defaultWorkoutMap()
    }
}

fun saveWorkouts(context: Context, data: Map<String, DayWorkout>) {
    val sharedPreferences = context.getSharedPreferences("gym_tracker_prefs", Context.MODE_PRIVATE)
    val json = Gson().toJson(data)
    sharedPreferences.edit().putString("workout_data", json).apply()
}

@Composable
fun GymTrackerApp() {
    val context = LocalContext.current

    val bgTop = Color(0xFF0F172A)
    val bgBottom = Color(0xFF1E293B)
    val cardColor = Color(0xFF1F2937)
    val accent = Color(0xFFF97316)
    val success = Color(0xFF16A34A)
    val softText = Color(0xFFD1D5DB)
    val white = Color(0xFFF8FAFC)

    val days = listOf(
        "Monday", "Tuesday", "Wednesday",
        "Thursday", "Friday", "Saturday", "Sunday"
    )

    var selectedDay by remember { mutableStateOf("Monday") }
    var exerciseName by remember { mutableStateOf("") }
    var exerciseReps by remember { mutableStateOf("") }
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    val workoutData = remember {
        mutableStateMapOf<String, DayWorkout>().apply {
            putAll(loadWorkouts(context))
        }
    }

    val currentWorkout = workoutData[selectedDay] ?: DayWorkout()
    val completedCount = currentWorkout.exercises.count { it.completed }
    val totalCount = currentWorkout.exercises.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&w=1200&q=80",
                        contentDescription = "Workout banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0x990F172A)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Train With Purpose",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Stay consistent. Build strength. Own each workout.",
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Gym Tracker",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = white
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Plan your workouts, day by day.",
                    color = softText
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Selected Day: $selectedDay",
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Progress: $completedCount / $totalCount completed",
                    color = if (completedCount > 0) success else softText,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Weekly Calendar",
                style = MaterialTheme.typography.titleMedium,
                color = white,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                days.forEach { day ->
                    val isSelected = day == selectedDay
                    val hasExercises = workoutData[day]?.exercises?.isNotEmpty() == true

                    Card(
                        modifier = Modifier
                            .width(110.dp)
                            .clickable {
                                selectedDay = day
                                editingIndex = null
                                exerciseName = ""
                                exerciseReps = ""
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) accent else Color(0xFF273449)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = day.take(3),
                                color = white,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (hasExercises) "Workout added" else "No plan",
                                color = if (hasExercises) Color(0xFFBBF7D0) else softText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Workout Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = white,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = currentWorkout.focus,
                    onValueChange = {
                        workoutData[selectedDay] = currentWorkout.copy(focus = it)
                        saveWorkouts(context, workoutData)
                    },
                    label = { Text("Workout Focus") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors()
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    label = { Text("Exercise Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors()
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = exerciseReps,
                    onValueChange = { exerciseReps = it },
                    label = { Text("Sets / Reps") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            if (exerciseName.isNotBlank() || exerciseReps.isNotBlank()) {
                                val updatedExercises = currentWorkout.exercises.toMutableList()

                                if (editingIndex != null) {
                                    updatedExercises[editingIndex!!] = ExerciseItem(
                                        name = exerciseName,
                                        reps = exerciseReps,
                                        completed = updatedExercises[editingIndex!!].completed
                                    )
                                    editingIndex = null
                                } else {
                                    updatedExercises.add(
                                        ExerciseItem(
                                            name = exerciseName,
                                            reps = exerciseReps,
                                            completed = false
                                        )
                                    )
                                }

                                workoutData[selectedDay] =
                                    currentWorkout.copy(exercises = updatedExercises)
                                saveWorkouts(context, workoutData)

                                exerciseName = ""
                                exerciseReps = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (editingIndex != null) "Update" else "Add", color = white)
                    }

                    Button(
                        onClick = {
                            workoutData[selectedDay] = DayWorkout()
                            saveWorkouts(context, workoutData)
                            editingIndex = null
                            exerciseName = ""
                            exerciseReps = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Clear", color = white)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "$selectedDay Plan",
            style = MaterialTheme.typography.titleLarge,
            color = white,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (currentWorkout.focus.isNotBlank()) {
            Text(
                text = "Focus: ${currentWorkout.focus}",
                color = softText
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (currentWorkout.exercises.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF223047))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "No exercises added yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = white,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Add your first workout item for $selectedDay.",
                        color = softText
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                currentWorkout.exercises.forEachIndexed { index, exercise ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (exercise.completed) Color(0xFF1D3A2A) else Color(0xFF273449)
                        )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = white,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = exercise.reps,
                                color = softText
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (exercise.completed) "Completed" else "Not completed",
                                color = if (exercise.completed) success else softText,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        val updatedExercises = currentWorkout.exercises.toMutableList()
                                        updatedExercises[index] = updatedExercises[index].copy(
                                            completed = !updatedExercises[index].completed
                                        )
                                        workoutData[selectedDay] =
                                            currentWorkout.copy(exercises = updatedExercises)
                                        saveWorkouts(context, workoutData)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (exercise.completed) Color(0xFF475569) else success
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (exercise.completed) "Undo" else "Done", color = white)
                                }

                                Button(
                                    onClick = {
                                        exerciseName = exercise.name
                                        exerciseReps = exercise.reps
                                        editingIndex = index
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Edit", color = white)
                                }

                                Button(
                                    onClick = {
                                        val updatedExercises = currentWorkout.exercises.toMutableList()
                                        updatedExercises.removeAt(index)
                                        workoutData[selectedDay] =
                                            currentWorkout.copy(exercises = updatedExercises)
                                        saveWorkouts(context, workoutData)

                                        if (editingIndex == index) {
                                            exerciseName = ""
                                            exerciseReps = ""
                                            editingIndex = null
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Delete", color = white)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Color(0xFFF97316),
    unfocusedBorderColor = Color(0xFF64748B),
    focusedLabelColor = Color(0xFFF97316),
    unfocusedLabelColor = Color(0xFFD1D5DB),
    cursorColor = Color(0xFFF97316)
)
