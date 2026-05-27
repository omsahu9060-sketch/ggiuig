package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.AppDatabase
import com.example.data.repository.RozsathiRepository
import com.example.ui.RozsathiViewModel
import com.example.ui.RozsathiViewModelFactory
import com.example.ui.screens.RozsathiAppContent
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize local persistent SQLite database & repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = RozsathiRepository(database.userDao(), database.bookingDao())

        // 2. Instantiate state ViewModel
        val viewModel = ViewModelProvider(
            this, 
            RozsathiViewModelFactory(repository)
        )[RozsathiViewModel::class.java]

        // 3. Render modern Jetpack Compose Edge-To-Edge User Interface
        setContent {
            MyApplicationTheme {
                RozsathiAppContent(viewModel = viewModel)
            }
        }
    }
}
