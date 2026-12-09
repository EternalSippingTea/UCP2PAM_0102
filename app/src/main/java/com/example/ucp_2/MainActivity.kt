package com.example.ucp_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp_2.uicontroller.TernakApp
import com.example.ucp_2.ui.theme.UCP_2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP_2Theme {
                TernakApp()
            }
        }
    }
}
