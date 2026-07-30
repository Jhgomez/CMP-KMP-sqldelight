package com.demo.websharedsql

import com.demo.com.demo.websharedsql.hockey.HockeyDb
import com.demo.websharedsql.data.PlayerVals

import kotlinx.datetime.LocalDate


expect suspend fun initDb(): HockeyDb

internal suspend fun seedData(db: HockeyDb) = db.apply {
    // Seed data time!
    val ducks = "Anaheim Ducks"
    val pens = "Pittsburgh Penguins"
    val sharks = "San Jose Sharks"
    val sens = "Ottawa Senators"

    // Populate teams.
    teamQueries.insertTeam(ducks, LocalDate(1993, 3, 1), "Randy Carlyle", true)
    teamQueries.insertTeam(pens, LocalDate(1966, 2, 8), "Mike Sullivan", true)
    teamQueries.insertTeam(sharks, LocalDate(1990, 5, 5), "Peter DeBoer", false)
    teamQueries.insertTeam(sens, LocalDate(1992, 10, 8), "D. J. Smith", false)

    playerQueries.insertPlayer(
        "Corey", "Perry", 10, ducks, 30, 210F, LocalDate(1985, 5, 16),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.RIGHT_WING,
    )
    playerQueries.insertPlayer(
        "Ryan", "Getzlaf", 15, ducks, 30, 221F, LocalDate(1985, 5, 10),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.CENTER,
    )
    teamQueries.setCaptain(15, ducks)

    playerQueries.insertPlayer(
        "Sidney", "Crosby", 87, pens, 28, 200F, LocalDate(1987, 8, 7),
        PlayerVals.Shoots.LEFT, PlayerVals.Position.CENTER,
    )
    teamQueries.setCaptain(87, pens)

    playerQueries.insertPlayer(
        "Erik", "Karlsson", 65, sharks, 28, 190F, LocalDate(1990, 5, 31),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.DEFENSE,
    )

    playerQueries.insertPlayer(
        "Joe", "Pavelski", 8, sharks, 31, 194F, LocalDate(1984, 7, 18),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.CENTER,
    )
    teamQueries.setCaptain(8, sharks)

    playerQueries.insertPlayer(
        "Brady", "Tkachuk", 7, sens, 24, 221F, LocalDate(1999, 9, 16), PlayerVals.Shoots.LEFT, PlayerVals.Position.LEFT_WING,
    )
    teamQueries.setCaptain(7, sens)
}