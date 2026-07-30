package com.demo.websharedsql

import app.cash.sqldelight.EnumColumnAdapter
import app.cash.sqldelight.adapter.primitive.FloatColumnAdapter
import app.cash.sqldelight.adapter.primitive.IntColumnAdapter
import app.cash.sqldelight.async.coroutines.awaitCreate
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import com.demo.com.demo.websharedsql.hockey.HockeyDb
import com.demo.websharedsql.data.DateAdapter
import com.demo.websharedsql.data.PlayerVals
import com.demo.websharedsql.sqldelight.hockey.data.Player
import com.demo.websharedsql.sqldelight.hockey.data.Team
import org.w3c.dom.MODULE
import org.w3c.dom.Worker
import org.w3c.dom.WorkerOptions
import org.w3c.dom.WorkerType

@OptIn(ExperimentalWasmJsInterop::class)
val url: String = js("""new URL("@cashapp/sqldelight-sqljs-worker/sqljs.worker.js", import.meta.url)""")
val worker = Worker(url, WorkerOptions().apply {
    type = WorkerType.MODULE
})

actual suspend fun initDb() {
    val driver: SqlDriver = WebWorkerDriver(worker)

    HockeyDb.Schema.create(driver).await()

    val db = HockeyDb(
        driver = driver,
        teamAdapter = Team.Adapter(
            foundedAdapter = DateAdapter(),
        ),
        playerAdapter = Player.Adapter(
            shootsAdapter = EnumColumnAdapter<PlayerVals.Shoots>(),
            positionAdapter = EnumColumnAdapter<PlayerVals.Position>(),
            birth_dateAdapter = DateAdapter(),
            numberAdapter = IntColumnAdapter,
            ageAdapter = IntColumnAdapter,
            weightAdapter = FloatColumnAdapter,
        ),
    )

    seedData(db)
}