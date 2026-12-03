package com.example.recipeapp.ui.auth

import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _user = MutableStateFlow(auth.currentUser)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _user.value = firebaseAuth.currentUser
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    fun signIn(email: String, password: String) {
        runAuthTask(auth.signInWithEmailAndPassword(email.trim(), password))
    }

    fun signUp(email: String, password: String) {
        runAuthTask(auth.createUserWithEmailAndPassword(email.trim(), password))
    }

    fun signOut() {
        auth.signOut()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun runAuthTask(task: Task<AuthResult>) {
        _uiState.value = AuthUiState(isLoading = true)
        task.addOnCompleteListener { result ->
            _uiState.value = AuthUiState(
                isLoading = false,
                error = result.exception?.localizedMessage
            )
        }
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
    }
}
