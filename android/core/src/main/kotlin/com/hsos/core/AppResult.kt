package com.hsos.core

/** Explicit result type for app-facing operations. */
sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val code: String, val message: String) : AppResult<Nothing>
}
