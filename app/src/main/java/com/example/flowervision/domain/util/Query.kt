package com.example.flowervision.domain.util

sealed class Query<T>(val data: T? = null, val error: String? = null) {
    class Success<T>(data: T) : Query<T>(data)
    class Failed<T>(error: String): Query<T>(error = error)
}