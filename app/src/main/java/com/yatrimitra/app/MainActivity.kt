package com.yatrimitra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yatrimitra.app.navigation.YatriMitraNavGraph
import com.yatrimitra.app.ui.theme.YatriMitraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { YatriMitraTheme { YatriMitraNavGraph() } }
    }
}
