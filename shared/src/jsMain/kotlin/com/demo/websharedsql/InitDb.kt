package com.demo.websharedsql

import app.cash.sqldelight.EnumColumnAdapter
import app.cash.sqldelight.adapter.primitive.FloatColumnAdapter
import app.cash.sqldelight.adapter.primitive.IntColumnAdapter
import app.cash.sqldelight.async.coroutines.awaitCreate
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import com.demo.websharedsql.data.DateAdapter
import com.demo.websharedsql.data.PlayerVals
import com.demo.websharedsql.hockey.HockeyDb
import com.demo.websharedsql.sqldelight.hockey.data.Player
import com.demo.websharedsql.sqldelight.hockey.data.Team
import js.globals.GlobalScope
import js.globals.internal.getGlobalScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.w3c.dom.Worker
import kotlin.js.Date


suspend fun initDb() {
    val driver: SqlDriver = WebWorkerDriver(
        Worker(js("""new URL("@cashapp/sqldelight-sqljs-worker/sqljs.worker.js", import.meta.url)""")),
    )

    HockeyDb.Schema.awaitCreate(driver)

    val db = HockeyDb(
        driver = driver,
        teamAdapter = Team.Adapter(
            foundedAdapter = DateAdapter(),
        ),
        playerAdapter = Player.Adapter(
            shootsAdapter = EnumColumnAdapter(),
            positionAdapter = EnumColumnAdapter(),
            birth_dateAdapter = DateAdapter(),
            numberAdapter = IntColumnAdapter,
            ageAdapter = IntColumnAdapter,
            weightAdapter = FloatColumnAdapter,
        ),
    )

    seedData(db)

    MainScope().launch {
        db.teamQueries.selectAll()
    }
}

private suspend fun seedData(db: HockeyDb) = db.apply {
    // Seed data time!
    val ducks = "Anaheim Ducks"
    val pens = "Pittsburgh Penguins"
    val sharks = "San Jose Sharks"
    val sens = "Ottawa Senators"

    // Populate teams.
    teamQueries.insertTeam(ducks, Date(1993, 3, 1), "Randy Carlyle", true)
    teamQueries.insertTeam(pens, Date(1966, 2, 8), "Mike Sullivan", true)
    teamQueries.insertTeam(sharks, Date(1990, 5, 5), "Peter DeBoer", false)
    teamQueries.insertTeam(sens, Date(1992, 10, 8), "D. J. Smith", false)

    playerQueries.insertPlayer(
        "Corey", "Perry", 10, ducks, 30, 210F, Date(1985, 5, 16),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.RIGHT_WING,
    )
    playerQueries.insertPlayer(
        "Ryan", "Getzlaf", 15, ducks, 30, 221F, Date(1985, 5, 10),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.CENTER,
    )
    teamQueries.setCaptain(15, ducks)

    playerQueries.insertPlayer(
        "Sidney", "Crosby", 87, pens, 28, 200F, Date(1987, 8, 7),
        PlayerVals.Shoots.LEFT, PlayerVals.Position.CENTER,
    )
    teamQueries.setCaptain(87, pens)

    playerQueries.insertPlayer(
        "Erik", "Karlsson", 65, sharks, 28, 190F, Date(1990, 5, 31),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.DEFENSE,
    )

    playerQueries.insertPlayer(
        "Joe", "Pavelski", 8, sharks, 31, 194F, Date(1984, 7, 18),
        PlayerVals.Shoots.RIGHT, PlayerVals.Position.CENTER,
    )
    teamQueries.setCaptain(8, sharks)

    playerQueries.insertPlayer(
        "Brady", "Tkachuk", 7, sens, 24, 221F, Date(1999, 9, 16), PlayerVals.Shoots.LEFT, PlayerVals.Position.LEFT_WING,
    )
    teamQueries.setCaptain(7, sens)
}