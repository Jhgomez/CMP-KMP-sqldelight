import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("app.cash.sqldelight")
}

sqldelight {
    databases {
        register("HockeyDb") {
            // this package name has to mimic the directory struture where you will declare your
            // tables/db schemas
            packageName.set("com.demo.com.demo.websharedsql.hockey")
            // if not set it defaults to an "old" version(3.18) of sqlite dialect, you can use
            // other dialects like, postgres, MySql, etc
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.3.2")

            generateAsync.set(true)

            deriveSchemaFromMigrations = false
            treatNullAsUnknownForEquality = true
        }
    }
}

kotlin {
    js {
        browser()
        binaries.executable()
        useCommonJs()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
        useCommonJs()
    }

    
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")

            implementation("app.cash.sqldelight:runtime:2.3.2")
            implementation("app.cash.sqldelight:coroutines-extensions:2.3.2")
            implementation("app.cash.sqldelight:primitive-adapters:2.3.2")

            implementation(libs.coil.compose)
            implementation(libs.coil.ktor)
            implementation(libs.coil.cache.control)
            implementation(libs.ktor.client.cio.engine)

        }

        // it is important to add the webpack configuration directoy in all modules involved in packing web targets
        webMain.dependencies {
            implementation("app.cash.sqldelight:web-worker-driver:2.3.2")
            implementation(npm("@cashapp/sqldelight-sqljs-worker", "2.3.2"))
            implementation("app.cash.sqldelight:primitive-adapters:2.3.2")
            implementation(devNpm("copy-webpack-plugin", "9.1.0"))
            implementation(npm("dateformat", "3.0.3"))
            implementation(npm("sql.js", "1.8.0"))
        }

        jsMain.dependencies {
            implementation(libs.wrappers.browser)
            implementation("org.jetbrains.kotlinx:kotlinx-html-js:0.12.0")
        }

    }
}
