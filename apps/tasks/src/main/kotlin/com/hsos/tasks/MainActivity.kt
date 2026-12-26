package com.hsos.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.hsos.designsystem.HSOSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = TasksRepository(applicationContext)
        setContent {
            HSOSTheme {
                TasksScreen(repository)
            }
        }
    }
}
