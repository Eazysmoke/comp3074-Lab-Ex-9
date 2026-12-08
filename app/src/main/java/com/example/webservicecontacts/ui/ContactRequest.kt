package com.example.webservicecontacts.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException

internal sealed interface ContactRequest<out T> {
    data object Loading : ContactRequest<Nothing>
    data class Success<T>(val data: T) : ContactRequest<T>
    data class Error(val message: String) : ContactRequest<Nothing>
}

@Composable
internal fun <T> loadContacts(
    key: Any?,
    errorMessage: String,
    request: suspend () -> T
): ContactRequest<T> {
    var state by remember(key) { mutableStateOf<ContactRequest<T>>(ContactRequest.Loading) }

    LaunchedEffect(key) {
        state = try {
            ContactRequest.Success(request())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            ContactRequest.Error(errorMessage)
        }
    }

    return state
}
