package com.veterinaria.vetapp.data.remote.util

import retrofit2.Response

suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Result<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Result.success(body)
            else Result.failure(Exception("Respuesta vacía"))
        } else {
            Result.failure(Exception("Error ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}