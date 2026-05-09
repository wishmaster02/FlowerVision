package com.example.flowervision.presentation

import android.app.Application
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowervision.MainApplication
import com.example.flowervision.R
import com.example.flowervision.domain.interfaces.AuthService
import com.google.firebase.FirebaseException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor (
    private val auth: AuthService,
    private val context: Application,
) : ViewModel() {

    val authState = MainApplication.AuthState.userState.asStateFlow()
    private var _isIncognitoModeEnabled = MutableLiveData(false)
    val isIncognitoModeEnabled: LiveData<Boolean> = _isIncognitoModeEnabled

    init {
        checkIncognitoModeIsEnabled()
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                auth.signOut()
                val clearRequest = ClearCredentialStateRequest()
                CredentialManager.Companion.create(context).clearCredentialState(clearRequest)
            } catch (ex: ClearCredentialException){
                Log.e(TAG, "Couldn't clear user credentials: ${ex.localizedMessage}")
            } catch (ex: FirebaseException) {
                Log.e(TAG, "An error has occurred when trying to logout user: ${ex.message}")
            }
        }
    }

    fun deleteAccount(error: (String) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                auth.deleteAccount()
            }
            if(result.isFailure){
                Log.e(TAG, result.exceptionOrNull().toString())
                error.invoke(context.getString(R.string.default_error))
            }
        }
    }

    private fun checkIncognitoModeIsEnabled() {
        viewModelScope.launch {
            _isIncognitoModeEnabled.value = auth.userIsAnonymous()
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}