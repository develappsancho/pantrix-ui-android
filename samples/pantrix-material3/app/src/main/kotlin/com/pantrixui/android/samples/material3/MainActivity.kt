package com.pantrixui.android.samples.material3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

/**
 * The sample's app, drawn from edge to edge. The system bars' icons follow the app's dark switch by themselves: the
 * outermost Pantrix theme sets them, in either of the app's two themes.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { Material3SampleApp() }
    }
}
