package com.example.projectexpo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.projectexpo.ui.navigation.SiagaNavGraph
import com.example.projectexpo.ui.theme.ProjectExpoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectExpoTheme {
                SiagaNavGraph()
            }
        }
    }
}
