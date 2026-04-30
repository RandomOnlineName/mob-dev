package uk.ac.cardiff.alex.testaudio

import android.util.Log
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import uk.ac.cardiff.alex.testaudio.core.RecorderService
import uk.ac.cardiff.alex.testaudio.data.db.ScoreEntry
import uk.ac.cardiff.alex.testaudio.data.repo.Duration
import uk.ac.cardiff.alex.testaudio.data.repo.Routine
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.RoutineViewModel
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.ScoreDatabaseViewModel
import uk.ac.cardiff.alex.testaudio.features.PracticeScreen
import uk.ac.cardiff.alex.testaudio.features.PracticeScreenState
import uk.ac.cardiff.alex.testaudio.features.ResultsScreen
import uk.ac.cardiff.alex.testaudio.features.RoutinePage
import uk.ac.cardiff.alex.testaudio.features.RoutinesScreen
import uk.ac.cardiff.alex.testaudio.features.ScoresScreen
import uk.ac.cardiff.alex.testaudio.features.SettingsPage
import uk.ac.cardiff.alex.testaudio.features.TunerScreen
import java.util.Date

fun onClickRoutine(id: Int, navController: NavHostController){
    Log.d("routine-ui", "routine clicks " + id)
    if(id == 0){
        throw IllegalStateException("id was 0")
    }

    navController.navigate(NavPage.ROUTINE_PAGE.pageName + "/" + id)
}

fun onStartRoutine(routine: Routine, duration: Duration, isRandom: Boolean, navController: NavHostController){
    navController.navigate(NavPage.PRACTICE_PAGE.pageName + "/" + routine.id + "/" + duration.ordinal + "/" + isRandom)
}

fun onFinishedPracticeRoutine(navController: NavHostController, practiceScreenState: PracticeScreenState, scoreDatabase: ScoreDatabaseViewModel){
    scoreDatabase.addScore(
        ScoreEntry(
            uid = 0,
            scoreTimestamp = Date.from(practiceScreenState.startTime),
            routineId = practiceScreenState.activeRoutine.id,
            scoreDurationOrdinal = practiceScreenState.durationSetting.ordinal,
            scoreType = if (practiceScreenState.isRandom) "random" else "ordered",
            scoreList = practiceScreenState.completedTimeStamps.map { instant -> (instant.toEpochMilli() - practiceScreenState.startTime.toEpochMilli()).toFloat() / 1000.0f },
            scoreTotal = practiceScreenState.completedTimeStamps.size
        )
    )
    navController.navigate(NavPage.RESULTS_PAGE.pageName + "/" + practiceScreenState.activeRoutine.id) {
        popUpTo("${NavPage.PRACTICE_PAGE.pageName}/{routineId}/{durationOrdinal}/{isRandom}") {
            inclusive = true
        }
    }
}

fun navigateToResultsPage(routineId: Int, navController: NavHostController){
    navController.navigate(NavPage.RESULTS_PAGE.pageName + "/" + routineId)
}

@Composable
fun AppNavGraph(navController: NavHostController, recorderService: RecorderService, routineViewModel: RoutineViewModel, scoreDatabase: ScoreDatabaseViewModel, modifier: Modifier = Modifier, changePageCallback: (String?) -> Unit) {
    NavHost(navController, startDestination = NavPage.TUNER_PAGE.pageName, modifier = modifier) {
        composable(route = NavPage.TUNER_PAGE.pageName) {
            TunerScreen(recorderService)
        }

        composable(route = NavPage.ROUTINES_PAGE.pageName) {
            RoutinesScreen({ routineId ->
                onClickRoutine(routineId, navController)
                           }, routineViewModel)
        }

        composable(route = NavPage.SCORE_PAGE.pageName) {
            ScoresScreen(routineViewModel, scoreDatabase, { routineId ->
                navigateToResultsPage(routineId, navController)
            })
        }

        composable(route = NavPage.SETTINGS_PAGE.pageName) {
            SettingsPage(recorderService.getViewModel())
        }

        composable(
            route = "${NavPage.ROUTINE_PAGE.pageName}/{routineId}",
            arguments = listOf(navArgument("routineId") {type = NavType.IntType})
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getInt("routineId") ?: 0
            RoutinePage(routine = routineViewModel.getRoutine(routineId), { startingRoutineID, duration, isRandom ->
                onStartRoutine(startingRoutineID, duration, isRandom, navController)
            })
        }

        composable(
            route = "${NavPage.PRACTICE_PAGE.pageName}/{routineId}/{durationOrdinal}/{isRandom}",
            arguments = listOf(navArgument("routineId") {type = NavType.IntType}, navArgument("durationOrdinal") {type = NavType.IntType}, navArgument("isRandom") {type = NavType.BoolType})
        ) { backStackEntry ->
            val routineId: Int = backStackEntry.arguments?.getInt("routineId") ?: 0
            val duration: Duration = Duration.entries[backStackEntry.arguments?.getInt("durationOrdinal") ?: 0]
            val isRandom: Boolean = backStackEntry.arguments?.getBoolean("isRandom") ?: false
            PracticeScreen(routine = routineViewModel.getRoutine(routineId), duration, isRandom, recorderService,
                { practiceUIState -> onFinishedPracticeRoutine(navController, practiceUIState, scoreDatabase) })
        }

        composable(
            route = "${NavPage.RESULTS_PAGE.pageName}/{routineId}",
            arguments = listOf(navArgument("routineId") {type = NavType.IntType})
        ) { backStackEntry ->
            val routineId: Int = backStackEntry.arguments?.getInt("routineId") ?: 0
            ResultsScreen(
                routine = routineViewModel.getRoutine(routineId), scoreDatabase,
            )
        }

        navController.addOnDestinationChangedListener { controller, destination, bundle ->  changePageCallback(destination.route)}
    }
}

@Composable
fun AppScaffold(navController: NavHostController, recorderService: RecorderService, routineViewModel: RoutineViewModel, scoreDatabase: ScoreDatabaseViewModel, changePageCallback: (String?) -> Unit) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = navBackStackEntry?.destination?.route

    val navOptions: List<NavPage> = listOf(NavPage.ROUTINES_PAGE, NavPage.SCORE_PAGE, NavPage.TUNER_PAGE, NavPage.SETTINGS_PAGE)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar() {
                navOptions.forEach { page ->
                    NavigationBarItem(
                        label = { Text(page.pageName) },
                        selected = currentScreen == page.pageName,
                        onClick = {
                            navController.navigate(page.pageName) {
                                popUpTo("${NavPage.PRACTICE_PAGE.pageName}/{routineId}/{durationOrdinal}/{isRandom}") {
                                    inclusive = true
                                }
                            }
                        },
                        icon = page.icon
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController,
            recorderService = recorderService,
            routineViewModel = routineViewModel,
            scoreDatabase = scoreDatabase,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            changePageCallback = changePageCallback
        )
    }
}