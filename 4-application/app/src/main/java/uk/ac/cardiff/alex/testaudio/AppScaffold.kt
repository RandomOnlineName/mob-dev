package uk.ac.cardiff.alex.testaudio

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import uk.ac.cardiff.alex.testaudio.features.PracticeScreen
import uk.ac.cardiff.alex.testaudio.features.RoutinePage
import uk.ac.cardiff.alex.testaudio.features.RoutinesScreen
import uk.ac.cardiff.alex.testaudio.features.ScoreScreen
import uk.ac.cardiff.alex.testaudio.features.TunerScreen

@Composable
fun OnLifecycleEvent(onEvent: (owner: LifecycleOwner, event: Lifecycle.Event) -> Unit) {
    val eventHandler = rememberUpdatedState(onEvent)
    val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)

    DisposableEffect(lifecycleOwner.value) {
        val lifecycle = lifecycleOwner.value.lifecycle
        val observer = LifecycleEventObserver { owner, event ->
            eventHandler.value(owner, event)
        }

        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
        }
    }
}

fun onClickRoutine(id: Int, navController: NavHostController){
    Log.d("routine-ui", "routine clicks " + id)
    if(id == 0){
        throw IllegalStateException("id was 0")
    }

    navController.navigate(NavPage.ROUTINE_PAGE.pageName + "/" + id)
}

fun onStartRoutine(routine: Routine, duration: Duration, isRandom: Boolean, practiceViewModel: PracticeUIViewModel, navController: NavHostController){
    Log.d("routine-ui", "routine started " + routine.id)

    practiceViewModel.start(routine, isRandom, duration)

    navController.navigate(NavPage.PRACTICE_PAGE.pageName + "/" + routine.id + "/" + duration.ordinal + "/" + isRandom)
}

@Composable
fun AppNavGraph(navController: NavHostController, recorderService: RecorderService, routineViewModel: RoutineViewModel, practiceViewModel: PracticeUIViewModel, changePageCallback: (String?) -> Unit, modifier: Modifier) {
    NavHost(navController, startDestination = NavPage.TUNER_PAGE.pageName) {
        composable(route = NavPage.TUNER_PAGE.pageName) {
            TunerScreen(recorderService)
        }

        composable(route = NavPage.ROUTINES_PAGE.pageName) {
            RoutinesScreen({ routineId ->
                onClickRoutine(routineId, navController)
                           }, routineViewModel)
        }

        composable(route = NavPage.SCORE_PAGE.pageName) {
            ScoreScreen()
        }

        composable(
            route = "${NavPage.ROUTINE_PAGE.pageName}/{routineId}",
            arguments = listOf(navArgument("routineId") {type = NavType.IntType})
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getInt("routineId") ?: 0
            RoutinePage(routine = routineViewModel.getRoutine(routineId), { startingRoutineID, duration, isRandom ->
                onStartRoutine(startingRoutineID, duration, isRandom, practiceViewModel, navController)
            })
        }

        composable(
            route = "${NavPage.PRACTICE_PAGE.pageName}/{routineId}/{durationOrdinal}/{isRandom}",
            arguments = listOf(navArgument("routineId") {type = NavType.IntType}, navArgument("durationOrdinal") {type = NavType.IntType}, navArgument("isRandom") {type = NavType.BoolType})
        ) { backStackEntry ->
            val routineId: Int = backStackEntry.arguments?.getInt("routineId") ?: 0
            val duration: Duration = Duration.entries[backStackEntry.arguments?.getInt("durationOrdinal") ?: 0]
            val isRandom: Boolean = backStackEntry.arguments?.getBoolean("isRandom") ?: false
            PracticeScreen(routine = routineViewModel.getRoutine(routineId), duration, isRandom, recorderService, practiceViewModel)
        }

        navController.addOnDestinationChangedListener { controller, destination, bundle ->  changePageCallback(destination.route)}
    }
}

@Composable
fun AppScaffold(navController: NavHostController, recorderService: RecorderService, routineViewModel: RoutineViewModel, practiceViewModel: PracticeUIViewModel, changePageCallback: (String?) -> Unit) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = navBackStackEntry?.destination?.route

    val navOptions: List<NavPage> = listOf(NavPage.ROUTINES_PAGE, NavPage.SCORE_PAGE, NavPage.TUNER_PAGE)

    Scaffold(modifier = Modifier.fillMaxSize())
    { innerPadding ->
        Scaffold(bottomBar = {
            NavigationBar () {
                navOptions.forEach { page ->
                    NavigationBarItem(
                        label = { Text(page.pageName) },
                        selected = currentScreen == page.pageName,
                        onClick = {
                            navController.navigate(page.pageName)
                        },
                        icon = page.icon
                    )
                }
            }
        }, modifier = Modifier.padding(0.dp, innerPadding.calculateTopPadding(), 0.dp, 0.dp)) { qwerty ->
            AppNavGraph(navController, recorderService, routineViewModel, practiceViewModel, changePageCallback, Modifier.padding(qwerty))
        }
    }
}