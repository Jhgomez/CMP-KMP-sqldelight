package com.demo.websharedsql

@OptIn(ExperimentalWasmJsInterop::class)
//val url: String = js("""new URL("@cashapp/sqldelight-sqljs-worker/sqljs.worker.js", import.meta.url)""")

actual suspend fun initDb() {
//    val driver: SqlDriver = WebWorkerDriver(
//        Worker(url)
//    )
//
//    HockeyDb.Schema.awaitCreate(driver)
//
//    val db = HockeyDb(
//        driver = driver,
//        playerAdapter = Player.Adapter(
//            shootsAdapter = EnumColumnAdapter<PlayerVals.Shoots>(),
//            positionAdapter = EnumColumnAdapter<PlayerVals.Position>(),
//            numberAdapter = IntColumnAdapter,
//            ageAdapter = IntColumnAdapter,
//            weightAdapter = FloatColumnAdapter,
//        ),
//    )
//
//    seedData(db)
//
//    MainScope().launch {
//        db.teamQueries.selectAll()
//    }
}