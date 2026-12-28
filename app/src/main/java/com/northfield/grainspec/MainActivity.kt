package com.northfield.grainspec

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.grainspec.ui.GrainSpecApp
import com.northfield.grainspec.ui.state.GrainSpecViewModel
import com.northfield.grainspec.ui.state.GrainWorkspace

class MainActivity : ComponentActivity() {
    private val viewModel: GrainSpecViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleLaunchIntent(intent)
        }
        setContent {
            GrainSpecApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeLifecycle()
    }

    private fun handleLaunchIntent(launchIntent: Intent?) {
        when (launchIntent?.action) {
            "com.northfield.grainspec.action.OPEN_LOUPE" -> {
                viewModel.selectWorkspace(GrainWorkspace.LOUPE)
            }
            "com.northfield.grainspec.action.OPEN_MOVEMENT" -> {
                viewModel.selectWorkspace(GrainWorkspace.MOVEMENT)
            }
            Intent.ACTION_SEND -> {
                val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    launchIntent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    launchIntent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (uri != null) {
                    viewModel.handleIncomingPhotoUri(uri)
                }
            }
        }
    }
}
