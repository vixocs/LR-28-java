@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.a26_rpmy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.a26_rpmy.ui.theme._26RPMYTheme
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _26RPMYTheme {
                val navController = rememberNavController()
                NavGraph(navController, modifier = Modifier)
            }
        }
    }
}
@Composable
fun MainScreen(navController: NavController) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp
    val smallestWidth = configuration.smallestScreenWidthDp

    // Комбинированная проверка для точного определения планшетов
    val isTabletLayout = smallestWidth >= 600 ||
            (screenWidth >= 600 && screenHeight >= 600)

    if (isTabletLayout) {
        TabletWorkoutScreen(navController)
    } else {
        PhoneWorkoutScreen(navController)
    }
}

@Composable
fun PhoneWorkoutScreen(navController: NavController) {
    Scaffold(
        contentColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Workout") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            WorkoutList(
                navController = navController,
                isTabletMode = false
            )
        }
    }
}

@Composable
fun TabletWorkoutScreen(navController: NavController) {
    var selectedWorkout by remember { mutableStateOf<Workout?>(null) }
    var isTimerExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // Список тренировок - левая часть
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(text = "Workout List") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                ) { padding ->
                    WorkoutList(
                        navController = navController,
                        onWorkoutSelected = { workout ->
                            selectedWorkout = workout
                        },
                        selectedWorkout = selectedWorkout,
                        modifier = Modifier.padding(padding),
                        isTabletMode = true
                    )
                }
            }

            // Разделитель
            Spacer(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color.Gray.copy(alpha = 0.3f))
            )

            // Детали тренировки - правая часть
            Column(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight()
            ) {
                if (selectedWorkout != null) {
                    TabletWorkoutDetail(
                        workout = selectedWorkout!!,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Выберите тренировку",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // Секундомер для планшета
        TimerFAB(
            isExpanded = isTimerExpanded,
            onToggle = { isTimerExpanded = !isTimerExpanded },
            modifier = Modifier.align(Alignment.BottomEnd),
            fixedWidthInTablet = 280.dp // Фиксированный размер для планшета
        )
    }
}

@Composable
fun WorkoutList(
    navController: NavController,
    onWorkoutSelected: (Workout) -> Unit = {},
    selectedWorkout: Workout? = null,
    modifier: Modifier = Modifier,
    isTabletMode: Boolean = false
) {
    val workouts = remember { WorkoutRepository.workouts }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        items(workouts) { workout ->
            WorkoutItem(
                workout = workout,
                isSelected = workout == selectedWorkout,
                onClick = {
                    if (isTabletMode) {
                        onWorkoutSelected(workout)
                    } else {
                        navController.navigate(SealedScreens.Details.createRout(workout.name, workout.exercises))
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun WorkoutItem(
    workout: Workout,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = workout.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${workout.exercises.size} упражнений",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun TabletWorkoutDetail(
    workout: Workout,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = workout.name) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Упражнения:",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            workout.exercises.forEachIndexed { index, exercise ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = exercise,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemInfo(
    navController: NavController,
    name: String = "Тестовое название",
    list: ArrayList<String> = arrayListOf("dsa", "dsad")
) {
    var isTimerExpanded by remember { mutableStateOf(false) }
    Scaffold(
        contentColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            TimerFAB(
                isExpanded = isTimerExpanded,
                onToggle = { isTimerExpanded = !isTimerExpanded }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.padding(top = 15.dp))
            Text(
                text = "Упражнения:",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 25.dp, bottom = 16.dp)
            )

            list.forEachIndexed { index, exercise ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = exercise,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimerPanel(
    width: Dp,
    onClose: () -> Unit,
    modifier: Modifier
){
    var isRunning by remember { mutableStateOf(false) }
    var timerMillis by remember { mutableStateOf(0L) }

    LaunchedEffect(isRunning) {
        while (isRunning){
            delay(10)
            timerMillis += 10
        }
    }

    Card (
        modifier = modifier.width(width),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ){
        Column (
            modifier = Modifier.padding(16.dp)
        ){
            Row(
                modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = "секундомер",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = formatTimer(timerMillis),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.align ( Alignment.CenterHorizontally )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ){
                Button(
                    onClick = {isRunning = !isRunning},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if(isRunning) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(text = if(isRunning) "Пауза" else "Старт")
                }

                Button(
                    onClick = {
                        isRunning = false
                        timerMillis = 0L
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text(text = "Сброс")}
            }
        }
    }
}

@Composable
fun TimerFAB(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    widthInPhonePortrait: Dp = 300.dp,
    fixedWidthInTablet: Dp = 250.dp,
){
    val configuration = LocalConfiguration.current
    val isTabletLayout = configuration.smallestScreenWidthDp>= 600

    val timerWidth = if (isTabletLayout){
        fixedWidthInTablet
    }
    else{
        if(configuration.screenWidthDp < configuration.screenHeightDp){
            widthInPhonePortrait
        }
        else{
            (configuration.screenWidthDp * 0.7f).dp
        }
    }

    Box(
        modifier = modifier
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(
                expandFrom = Alignment.Bottom
            ),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Bottom
            )
        ) {
            TimerPanel(
                width = timerWidth,
                onClose = onToggle,
                modifier = Modifier.padding(end = 16.dp, bottom = 16.dp)
            )
        }

        AnimatedVisibility(
            visible = !isExpanded,
            enter = expandVertically(
                expandFrom = Alignment.Bottom
            ),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Bottom
            )
        ) {
            FloatingActionButton(
                onClick = onToggle,
                modifier = Modifier
                    .padding(end = 16.dp, bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Секундомер")
            }
        }
    }
}

fun formatTimer(millis: Long): String{
    val hours = TimeUnit.MILLISECONDS.toHours(millis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
    val milliseconds = (millis%1000)/10

    return if(hours > 0 ){
        String.format("%02d:%02d:%02d", hours,minutes,seconds)
    }else{
        String.format("%02d:%02d:%02d", minutes,seconds,milliseconds)
    }
}
