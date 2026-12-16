package vn.edu.uit.skindisease.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

expect fun platformHttpClient(config: HttpClientConfig<*>.() -> Unit): HttpClient

expect fun platformApiBaseUrl(): String
