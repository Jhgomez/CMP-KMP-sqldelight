package com.demo.websharedsql

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.demo.com.demo.websharedsql.hockey.HockeyDb
import com.demo.websharedsql.data.PlayerVals
import com.demo.websharedsql.sqldelight.hockey.data.Player
import com.demo.websharedsql.sqldelight.hockey.data.Team
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate

class MainVm(private val db: HockeyDb) : ViewModel() {
    
    private val playerFlow: Flow<DbFlows.Players> = db
        .playerQueries
        .selectAll()
        .asFlow()
        .distinctUntilChanged()
        .mapToList(Dispatchers.Default)
        .map {
            DbFlows.Players(it)
        }

    private val teamFlow: Flow<DbFlows.Teams> = db
        .teamQueries
        .selectAll()
        .asFlow()
        .distinctUntilChanged()
        .mapToList(Dispatchers.Default)
        .map {
            DbFlows.Teams(it)
        }

    private val dbFlow = merge(
        playerFlow,
        teamFlow
    )

    private val userState = MutableStateFlow(
        UserState(shouldShow = true)
    )

    val uiState: StateFlow<UiState> = combine(
        dbFlow,
        userState
    ) { dbUpdates, userUpdates ->

        val isPlayerFlow = dbUpdates is DbFlows.Players

        UiState (
            shouldShow = userUpdates.shouldShow,
            teams = if (isPlayerFlow) {
                null
            } else if (userUpdates.shouldShow) {
                (dbUpdates as DbFlows.Teams).records
            } else {
                null
            },
            players = if (isPlayerFlow) {
                if (userUpdates.shouldShow) {
                    dbUpdates.records
                } else {
                    null
                }
            } else {
                null
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(
            shouldShow = true
        )
    )

    suspend fun addTeamOne() = db.apply {
        val ducks = "Anaheim Ducks"
        val pens = "Pittsburgh Penguins"

        transaction {
            // Populate teams.
            teamQueries.insertTeam(ducks, LocalDate(1993, 3, 1), "Randy Carlyle", true)
            teamQueries.insertTeam(pens, LocalDate(1966, 2, 8), "Mike Sullivan", true)
        }

    }

    suspend fun addTeamTwo() = db.apply {
        val sharks = "San Jose Sharks"
        val sens = "Ottawa Senators"

        transaction {
            teamQueries.insertTeam(sharks, LocalDate(1990, 5, 5), "Peter DeBoer", false)
            teamQueries.insertTeam(sens, LocalDate(1992, 10, 8), "D. J. Smith", false)
        }

    }

    suspend fun addPlayersOne() = db.apply {
        // Seed data time!
        val ducks = "Anaheim Ducks"

        transaction {
            playerQueries.insertPlayer(
                "Corey", "Perry", 10, ducks, 30, 210F, LocalDate(1985, 5, 16),
                PlayerVals.Shoots.RIGHT, PlayerVals.Position.RIGHT_WING,
            )
            playerQueries.insertPlayer(
                "Ryan", "Getzlaf", 15, ducks, 30, 221F, LocalDate(1985, 5, 10),
                PlayerVals.Shoots.RIGHT, PlayerVals.Position.CENTER,
            )
            teamQueries.setCaptain(15, ducks)

        }
    }

    suspend fun addPlayersTwo() = db.apply {
        val pens = "Pittsburgh Penguins"
        val sharks = "San Jose Sharks"

        transaction {
            playerQueries.insertPlayer(
                "Sidney", "Crosby", 87, pens, 28, 200F, LocalDate(1987, 8, 7),
                PlayerVals.Shoots.LEFT, PlayerVals.Position.CENTER,
            )
            teamQueries.setCaptain(87, pens)

            playerQueries.insertPlayer(
                "Erik", "Karlsson", 65, sharks, 28, 190F, LocalDate(1990, 5, 31),
                PlayerVals.Shoots.RIGHT, PlayerVals.Position.DEFENSE,
            )

        }

    }
}

data class UserState(
    val shouldShow: Boolean
)

data class UiState(
    val shouldShow: Boolean,
    val teams: List<Team>? = null,
    val players: List<Player>? = null
)

sealed interface DbFlows<T> {
    val records: List<T>

    class Teams(override val records: List<Team>): DbFlows<Team>

    class Players(override val records: List<Player>): DbFlows<Player>
}