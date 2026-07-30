package com.demo.websharedsql

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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

    scope.launch {
        db.teamQueries.selectAll().asFlow().mapToList(scope.coroutineContext)
            .collect { teamsResponse ->
                teams = teamsResponse
            }
    }

    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = { showContent = !showContent }) {
                Text("Click me!")
            }
            AnimatedVisibility(showContent) {

                LazyColumn (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = teams,
                        key = Team::id
                    ) { team ->
                        Text(team.toString())
                    }
                }
            }
        }
    }
}