package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.AtlasApp
import com.example.ui.AtlasViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: AtlasViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AtlasApp(viewModel = viewModel)
    }
  }
}
