package com.northfield.hearthcycle

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.hearthcycle.ui.screens.HearthCycleAppRoot
import com.northfield.hearthcycle.ui.theme.HearthCycleTheme
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: HearthCycleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.pendingShareUri, state.pendingShareMime) {
                val uri = state.pendingShareUri
                val mime = state.pendingShareMime
                if (uri != null && mime != null) {
                    val shareIntent =
                        Intent(Intent.ACTION_SEND).apply {
                            type = mime
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                    runCatching {
                        startActivity(Intent.createChooser(shareIntent, getString(R.string.app_name)))
                    }
                    viewModel.clearTransient(share = true)
                }
            }

            HearthCycleTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
                HearthCycleAppRoot(
                    state = state,
                    viewModel = viewModel,
                    activity = this,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
