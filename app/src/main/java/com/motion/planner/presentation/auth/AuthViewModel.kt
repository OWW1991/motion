package com.motion.planner.presentation.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.api.services.calendar.CalendarScopes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun buildSignInIntent(signInClient: GoogleSignInClient): Intent =
        signInClient.signInIntent

    fun handleSignInResult(data: Intent?) {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        try {
            val account = task.getResult(ApiException::class.java)
            _authState.value = AuthState.Authenticated(account)
        } catch (e: ApiException) {
            _authState.value = AuthState.Error("Logowanie nieudane: ${e.statusCode}")
        }
    }

    fun checkExistingAccount(account: GoogleSignInAccount?) {
        if (account != null) {
            _authState.value = AuthState.Authenticated(account)
        }
    }

    fun signOut(signInClient: GoogleSignInClient) {
        signInClient.signOut().addOnCompleteListener {
            _authState.value = AuthState.Unauthenticated
        }
    }
}

sealed class AuthState {
    data object Unauthenticated : AuthState()
    data class Authenticated(val account: GoogleSignInAccount) : AuthState()
    data class Error(val message: String) : AuthState()
}
