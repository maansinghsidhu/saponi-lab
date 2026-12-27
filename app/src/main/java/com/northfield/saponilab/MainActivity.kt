package com.northfield.saponilab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.saponilab.domain.model.BatchMode
import com.northfield.saponilab.ui.SaponiLabRoot
import com.northfield.saponilab.ui.state.SaponiViewModel
import com.northfield.saponilab.ui.state.StudioTab
import com.northfield.saponilab.ui.theme.SaponiLabTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SaponiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleLaunchIntent(intent)
        }

        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.onResumeLifecycle()
                }
            },
        )

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SaponiLabTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
                SaponiLabRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(launchIntent: Intent?) {
        when (launchIntent?.action) {
            ACTION_OPEN_CURE_TRACKER -> viewModel.selectTab(StudioTab.CURE_COGS)
            ACTION_START_FRESH_BATCH -> viewModel.startFreshBatchFlow()
            ACTION_NEW_SOAP_BATCH -> {
                viewModel.setBatchMode(BatchMode.SOAP)
                viewModel.startFreshBatchFlow()
            }
            ACTION_NEW_CANDLE_POUR -> {
                viewModel.setBatchMode(BatchMode.CANDLE)
                viewModel.startFreshBatchFlow()
            }
        }
    }

    companion object {
        const val ACTION_OPEN_CURE_TRACKER = "com.northfield.saponilab.ACTION_OPEN_CURE_TRACKER"
        const val ACTION_START_FRESH_BATCH = "com.northfield.saponilab.ACTION_START_FRESH_BATCH"
        const val ACTION_NEW_SOAP_BATCH = "com.northfield.saponilab.ACTION_NEW_SOAP_BATCH"
        const val ACTION_NEW_CANDLE_POUR = "com.northfield.saponilab.ACTION_NEW_CANDLE_POUR"
    }
}
