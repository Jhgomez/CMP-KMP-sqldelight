package com.demo.websharedsql

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

@OptIn(ExperimentalComposeUiApi::class)
suspend fun main() {
    val db = initDb()

    ComposeViewport {
        App(db)
    }
}