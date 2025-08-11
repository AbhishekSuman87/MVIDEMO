package com.cap.mvi_demo.core.domain.exceptions

/**
 * Network-specific exception for handling network-related errors
 * Part of the domain exception hierarchy
 */
class NetworkException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    companion object {
        fun noConnection(): NetworkException =
            NetworkException("No internet connection available")

        fun timeout(): NetworkException =
            NetworkException("Network request timed out")

        fun serverError(statusCode: Int): NetworkException =
            NetworkException("Server error with status code: $statusCode")

        fun unknownHost(): NetworkException =
            NetworkException("Unable to resolve host")
    }
}
