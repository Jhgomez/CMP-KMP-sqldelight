package com.demo.websharedsql

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.demo.com.demo.websharedsql.hockey.HockeyDb
import com.demo.websharedsql.sqldelight.hockey.data.Team
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun App(db: HockeyDb) {
    val scope = rememberCoroutineScope { Dispatchers.Default }
    var teams = rememberSaveable() { emptyList<Team>() }

//    can I filter out the keys I'm from the existing fallback, removing duplicates so only my keys  are
    val customFactory = viewModelFactory {
        initializer {
            MainVm(db)
        }
    }

    val vm: MainVm = viewModel(factory = customFactory)

//    scope.launch {
//        db.teamQueries.selectAll().asFlow().mapToList(scope.coroutineContext)
//            .collect { teamsResponse ->
//                teams = teamsResponse
//            }
//    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
//                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val state = vm.uiState.collectAsStateWithLifecycle()

            Button(onClick = {
                scope.launch {
                    vm.addTeamOne()
                }
            }) {
                Text("Add team one")
            }

            Button(onClick = {
                scope.launch {
                    vm.addTeamTwo()
                }
            }) {
                Text("Add team two")
            }

            Button(onClick = {
                scope.launch {
                    vm.addPlayersOne()
                }
            }) {
                Text("Add players one")
            }

            Button(onClick = {
                scope.launch {
                    vm.addPlayersTwo()
                }
            }) {
                Text("Add players two")
            }


            AnimatedVisibility(state.value.shouldShow) {

                LazyColumn (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    if (!state.value.teams.isNullOrEmpty()) {
                        item {
                            Text("Teams")
                        }

                        items(items = state.value.teams!!) {
                            Text(it.toString())
                        }
                    }

                    if (!state.value.players.isNullOrEmpty()) {
                        item {
                            Text("Players")
                        }

                        items(items = state.value.players!!) {
                            Text(it.toString())
                        }
                    }
                }
            }
        }
    }
}