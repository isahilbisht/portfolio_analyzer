package com.sahil.portfolioanalyzer.data.remote

import com.sahil.portfolioanalyzer.util.AppError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Maps exceptions from the network stack to typed, user-presentable errors. */
fun Throwable.toAppError(): AppError = when (this) {
    is HttpException -> AppError.Http(code())
    is SocketTimeoutException -> AppError.Timeout
    is InterruptedIOException -> AppError.Timeout
    is UnknownHostException -> AppError.Network
    is SerializationException -> AppError.MalformedResponse(message ?: "Invalid JSON")
    is IOException -> AppError.Network
    else -> AppError.Unknown(message)
}
