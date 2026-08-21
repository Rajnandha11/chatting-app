package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.GlassChatDatabase
import com.example.data.repository.CallRepository
import com.example.data.repository.ChatRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CallViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = GlassChatDatabase.getDatabase(applicationContext)
        val chatRepository = ChatRepository(database)
        val callRepository = CallRepository(chatRepository)

        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val customization by themeViewModel.customization.collectAsStateWithLifecycle()

            val chatViewModel = remember { ChatViewModel(chatRepository) }
            val callViewModel = remember { CallViewModel(callRepository, chatRepository) }

            MyApplicationTheme(customization = customization) {
                MainScreen(
                    chatViewModel = chatViewModel,
                    callViewModel = callViewModel,
                    themeViewModel = themeViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
