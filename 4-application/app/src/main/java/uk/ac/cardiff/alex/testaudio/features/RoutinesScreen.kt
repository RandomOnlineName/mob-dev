package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.cardiff.alex.testaudio.R
import uk.ac.cardiff.alex.testaudio.data.repo.Routine
import uk.ac.cardiff.alex.testaudio.ui.components.RoutineEntryCard
import uk.ac.cardiff.alex.testaudio.ui.components.RoutineScreenContainer
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.RoutineViewModel

@Composable
fun RoutinesScreen(
    onEntryClick: (Int) -> Unit,
    routineViewModel: RoutineViewModel = viewModel()
) {
    val routinesState by routineViewModel.routineState.collectAsState()

    RoutineScreenContainer(
        title = stringResource(R.string.routines_title),
        routineState = routinesState,
        onRetry = routineViewModel::loadItems
    ) {
        RoutineList(
            routines = routinesState.routines,
            onEntryClick = onEntryClick
        )
    }
}

@Composable
private fun RoutineList(
    routines: List<Routine>,
    onEntryClick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(routines, key = { _, routine -> routine.id }) { index, routine ->
            RoutineEntryCard(routine = routine, onClickRoutine = onEntryClick)
        }
    }
}
