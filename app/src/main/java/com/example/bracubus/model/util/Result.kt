package com.example.bracubus.model.util

sealed class Result<out T> {
    data class Success<T>(val data: T): Result<T>()
    data class Error(val message: String, val cause: Throwable? = null): Result<Nothing>()
}

inline fun <T> tryResult(block: () -> T): Result<T> = try {
    Result.Success(block())
} catch (t: Throwable) {
    Result.Error(t.message ?: "Unknown error", t)
}
