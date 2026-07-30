package com.demo.websharedsql.data

import app.cash.sqldelight.ColumnAdapter
import kotlinx.datetime.LocalDate

class DateAdapter : ColumnAdapter<LocalDate, Long> {
    override fun encode(value: LocalDate) = value.toEpochDays()
    override fun decode(databaseValue: Long) = LocalDate.fromEpochDays(databaseValue)
}