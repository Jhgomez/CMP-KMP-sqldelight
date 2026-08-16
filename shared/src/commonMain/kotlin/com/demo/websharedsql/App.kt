package com.demo.websharedsql

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import coil3.Image
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.compose.setSingletonImageLoaderFactory
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.NetworkHeaders
import coil3.network.cachecontrol.CacheControlCacheStrategy
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.demo.com.demo.websharedsql.hockey.HockeyDb
import com.demo.websharedsql.sqldelight.hockey.data.Team
import io.ktor.client.HttpClient
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.imageResource
import websharedsql.shared.generated.resources.Res
import websharedsql.shared.generated.resources.error
import websharedsql.shared.generated.resources.fallback
import websharedsql.shared.generated.resources.placeholder

@Composable
fun App(db: HockeyDb) {
    val defaultError = imageResource(Res.drawable.error) as Image
    val defaultPlaceholder = imageResource(Res.drawable.placeholder) as Image // loading
    val defaultFallback = imageResource(Res.drawable.fallback) as Image // response is null
    val headers = NetworkHeaders.Builder()
        .set("Cache-Control", "no-cache")
        .build()

    // you could also use SingletonImageLoader.setSafe with PlatformContext.INSTANCE or
    // LocalPlatformContext.current
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .maxSizePercent(0.02)
                    .build()
            }
            .components {
                add(KtorNetworkFetcherFactory(
                    httpClient = {
                        return@KtorNetworkFetcherFactory HttpClient {
                            defaultRequest {
                                header("Cache-Control", "no-cache")
                            }
                        }
                    },
                    cacheStrategy = { CacheControlCacheStrategy() }
                ))
            }
            .error(defaultError)
            .fallback(defaultFallback)
            .placeholder(defaultPlaceholder)
            .crossfade(true)
            .build()
    }

    val scope = rememberCoroutineScope { Dispatchers.Default }
    var teams = rememberSaveable() { emptyList<Team>() }

//    can I filter out the keys I'm from the existing fallback, removing duplicates so only my keys  are
    val customFactory = viewModelFactory {
        initializer {
            MainVm(db)
        }
    }

    val vm: MainVm = viewModel(factory = customFactory)

//    scope.launch {
//        db.teamQueries.selectAll().asFlow().mapToList(scope.coroutineContext)
//            .collect { teamsResponse ->
//                teams = teamsResponse
//            }
//    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
//                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val state = vm.uiState.collectAsStateWithLifecycle()

            Button(onClick = {
                scope.launch {
                    vm.addTeamOne()
                }
            }) {
                Text("Add team one")
            }

            Button(onClick = {
                scope.launch {
                    vm.addTeamTwo()
                }
            }) {
                Text("Add team two")
            }

            Button(onClick = {
                scope.launch {
                    vm.addPlayersOne()
                }
            }) {
                Text("Add players one")
            }

            Button(onClick = {
                scope.launch {
                    vm.addPlayersTwo()
                }
            }) {
                Text("Add players two")
            }


            AnimatedVisibility(state.value.shouldShow) {
                var placeholder: MemoryCache.Key? = remember { null }

                AsyncImage(
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data("https://images.unsplash.com/photo-1550973886-796d048c599f?ixlib=rb-1.2.1&q=80&fm=jpg&crop=entropy&cs=tinysrgb&w=1080&fit=max&ixid=eyJhcHBfaWQiOjU4MjM5fQ")
                        .build(),
                    contentDescription = null,
                    onSuccess = { placeholder = it.result.memoryCacheKey },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .clickable { placeholder },
                )

                LazyColumn (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    if (!state.value.teams.isNullOrEmpty()) {
                        item {
                            Text("Teams")
                        }

                        items(items = state.value.teams!!) {
                            Text(it.toString())
                        }
                    }

                    if (!state.value.players.isNullOrEmpty()) {
                        item {
                            Text("Players")
                        }

                        items(items = state.value.players!!) {
                            Text(it.toString())
                        }
                    }
                }
            }
        }
    }
}