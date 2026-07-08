package com.fachriyabdul.httpinspector.core.presentation

public enum class HttpStatusCategory {
    SUCCESS,
    REDIRECT,
    CLIENT_ERROR,
    SERVER_ERROR,
    FAILED,
    PENDING;

    public companion object {
        public fun from(statusCode: Int?, hasError: Boolean): HttpStatusCategory = when {
            hasError -> FAILED
            statusCode == null -> PENDING
            statusCode in 200..299 -> SUCCESS
            statusCode in 300..399 -> REDIRECT
            statusCode in 400..499 -> CLIENT_ERROR
            statusCode in 500..599 -> SERVER_ERROR
            else -> PENDING
        }
    }
}
