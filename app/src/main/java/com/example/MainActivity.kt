package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.ConcordDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.ConcordRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.theme.ChatCanvasBg
import com.example.ui.theme.ConcordBlurple
import com.example.ui.theme.ConcordTheme
import com.example.ui.workspace.ConcordWorkspaceScreen
import com.example.ui.workspace.WorkspaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ConcordTheme {
                ConcordAppRoot()
            }
        }
    }
}

private sealed interface SessionGate {
    data object Loading : SessionGate
    data object Unauthenticated : SessionGate
    data class Authenticated(val userId: String) : SessionGate
}

@Composable
private fun ConcordAppRoot() {
    val context = LocalContext.current
    val repository = remember(context.applicationContext) {
        val appContext = context.applicationContext
        ConcordRepository(
            db = ConcordDatabase.getInstance(appContext),
            sessionPrefs = SessionPreferences(appContext)
        )
    }

    val currentUserId by repository.currentUserIdFlow
        .collectAsStateWithLifecycle(initialValue = "__LOADING__")

    val gate = when (val uid = currentUserId) {
        "__LOADING__" -> SessionGate.Loading
        null, "" -> SessionGate.Unauthenticated
        else -> SessionGate.Authenticated(uid)
    }

    when (gate) {
        SessionGate.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ChatCanvasBg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ConcordBlurple)
            }
        }
        SessionGate.Unauthenticated -> {
            val authViewModel: AuthViewModel = viewModel(
                key = "auth_vm",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val repo = ConcordRepository(
                            ConcordDatabase.getInstance(app),
                            SessionPreferences(app)
                        )
                        AuthViewModel(repo)
                    }
                }
            )
            AuthScreen(viewModel = authViewModel)
        }
        is SessionGate.Authenticated -> {
            key(gate.userId) {
                val workspaceViewModel: WorkspaceViewModel = viewModel(
                    key = gate.userId,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val repo = ConcordRepository(
                                ConcordDatabase.getInstance(app),
                                SessionPreferences(app)
                            )
                            WorkspaceViewModel(repo, gate.userId)
                        }
                    }
                )
                ConcordWorkspaceScreen(viewModel = workspaceViewModel)
            }
        }
    }
}
