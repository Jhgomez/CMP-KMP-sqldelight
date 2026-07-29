package com.demo.websharedsql.data

import app.cash.sqldelight.ColumnAdapter
import kotlin.js.Date

actual typealias Date = kotlin.js.Date

actual class DateAdapter : ColumnAdapter<kotlin.js.Date, Long> {
    override fun encode(value: kotlin.js.Date) = value.getTime().toLong()
    override fun decode(databaseValue: Long) = Date(databaseValue)
}