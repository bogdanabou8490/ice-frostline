package com.Fumdami8.Qiwqum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.Fumdami8.Qiwqum.core.di.ServiceLocator
import com.Fumdami8.Qiwqum.core.theme.AppTheme
import com.Fumdami8.Qiwqum.presentation.app.AppRoot

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ServiceLocator.start(applicationContext)
        setContent {
            AppTheme {
                AppRoot()
            }
        }
    }
}
