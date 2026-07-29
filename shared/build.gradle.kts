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
            packageName.set("com.demo.websharedsql.hockey")
            // if not set it defaults to an "old" version(3.18) of sqlite dialect, you can use
            // other dialects like, postgres, MySql, etc
//            dialect(libs.cashapp.sqldelight.dialect)

            generateAsync.set(true)


//            schemaOutputDirectory = file("src/main/sqldelight/migrations")

//            deriveSchemaFromMigrations = false
//            treatNullAsUnknownForEquality = true
//            generateAsync = true
        }
    }
}

kotlin {
    js {
        browser()
        binaries.executable()
        useCommonJs()
    }

//    @OptIn(ExperimentalWasmDsl::class)
//    wasmJs {
//        browser()
//        binaries.executable()
//        useCommonJs()
//    }

    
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
        }

        jsMain.dependencies {
            implementation(libs.wrappers.browser)
            implementation("app.cash.sqldelight:web-worker-driver:2.3.2")
            implementation("app.cash.sqldelight:primitive-adapters:2.3.2")
            implementation("org.jetbrains.kotlinx:kotlinx-html-js:0.12.0")
            implementation(devNpm("copy-webpack-plugin", "9.1.0"))
            implementation(npm("dateformat", "3.0.3"))
//            implementation(npm("sql.js", "1.8.0"))


            val sqljsWorker = File("${rootDir.path}/sqljs")
            implementation(npm("@cashapp/sqldelight-sqljs-worker", sqljsWorker))

        }
    }
}