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
import org.w3c.dom.Worker

// The whole `new Worker(new URL(...))` expression must be inside a single js() call so that
// webpack statically detects it and bundles the worker (resolving its `import "sql.js"`).
// Splitting the URL and Worker creation causes webpack to emit the raw file as an asset,
// whose bare `import initSqlJs from "sql.js"` cannot be resolved by the browser.
@OptIn(ExperimentalWasmJsInterop::class)
private fun createWorker(): Worker =
    js("""new Worker(new URL("@cashapp/sqldelight-sqljs-worker/sqljs.worker.js", import.meta.url))""")

val worker: Worker = createWorker()

actual suspend fun initDb(): HockeyDb {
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

    return db
}