package com.demo.websharedsql

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform