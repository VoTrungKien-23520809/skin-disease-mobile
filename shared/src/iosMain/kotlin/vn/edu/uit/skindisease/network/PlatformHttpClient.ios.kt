package vn.edu.uit.skindisease.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.darwin.Darwin

actual fun platformHttpClient(config: HttpClientConfig<*>.() -> Unit): HttpClient =
    HttpClient(Darwin) {
        config(this)
    }

actual fun platformApiBaseUrl(): String = "http://127.0.0.1:8000"
