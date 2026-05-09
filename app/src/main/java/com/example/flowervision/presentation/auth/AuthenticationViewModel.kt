package com.example.flowervision.presentation.auth

import android.util.Log
import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.MainApplication
import com.example.flowervision.domain.interfaces.AuthService
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthenticationViewModel @Inject constructor (
    private val auth: AuthService
): ViewModel() {

    val authState = MainApplication.AuthState.userState.asStateFlow()

    fun signInAnonymous(error: (String?) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                auth.createAnonymousAccount()
            }
            if(result.isFailure){
                Log.e(TAG, result.exceptionOrNull().toString())
                error.invoke(result.exceptionOrNull()?.message)
            }
        }
    }

    fun signInWithGoogle(credential: Credential) {
        viewModelScope.launch {
            try {
                if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential
                        .createFrom(credential.data)
                    auth.signInWithGoogle(googleIdTokenCredential.idToken)
                } else {
                    Log.e(TAG, "Invalid type of credential.")
                }
            } catch (ex: Exception) {
                Log.e(TAG, ex.message ?: "An unknown error has occurred.")
            }
        }
    }

    private companion object {
        const val TAG = "AuthenticationViewModel"
    }
}
