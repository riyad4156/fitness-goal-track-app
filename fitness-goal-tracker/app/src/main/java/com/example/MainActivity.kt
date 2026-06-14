package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.FitnessDatabase
import com.example.data.FitnessRepository
import com.example.ui.FitnessScreen
import com.example.ui.FitnessViewModel
import com.example.ui.FitnessViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Instantiate our local offline-first persistent Room database
    val database = FitnessDatabase.getDatabase(this)
    val dao = database.fitnessDao()
    val repository = FitnessRepository(dao)
    
    // Core VM factory instantiation
    val viewModel = ViewModelProvider(
      this, 
      FitnessViewModelFactory(repository)
    )[FitnessViewModel::class.java]

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        FitnessScreen(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}

