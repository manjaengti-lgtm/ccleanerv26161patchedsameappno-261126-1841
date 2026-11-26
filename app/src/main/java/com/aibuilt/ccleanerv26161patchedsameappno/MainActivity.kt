package com.aibuilt.ccleanerv26161patchedsameappno

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StorageHelperTheme {
                val screenModel: StorageHelperViewModel = viewModel()
                StorageHelperApp(screenModel)
            }
        }
    }
}

class StorageHelperViewModel : ViewModel() {
    private val _message =
        MutableStateFlow("Choose an Android settings page to manage storage.")
    val message: StateFlow<String> = _message.asStateFlow()

    fun reportLaunchFailure() {
        _message.value =
            "That settings page is unavailable on this device. Try the other option."
    }

    fun reportLaunchSuccess(label: String) {
        _message.value = "Opened $label. Changes are managed by Android."
    }
}

@Composable
private fun StorageHelperTheme(content: @Composable () -> Unit) {
    val light = lightColorScheme()
    val dark = darkColorScheme()
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) dark else light,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StorageHelperApp(model: StorageHelperViewModel) {
    val context = LocalContext.current
    val message by model.message.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Storage helper") })
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Manage space with Android",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Review storage use and remove files or apps you no longer need. Android shows what is using space and lets you choose what to delete."
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Your choices stay in your hands",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "This helper opens Android settings. It does not scan, upload, or delete your files, and it does not change subscriptions or paid features in other apps."
                        )
                    }
                }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    onClick = {
                        openSettings(
                            context = context,
                            primary = Intent(Settings.ACTION_STORAGE_SETTINGS),
                            fallback = Intent(Settings.ACTION_SETTINGS),
                            label = "Storage settings",
                            onSuccess = model::reportLaunchSuccess,
                            onFailure = model::reportLaunchFailure
                        )
                    }
                ) {
                    Text("Open storage settings")
                }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    onClick = {
                        val appIntent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        )
                        openSettings(
                            context = context,
                            primary = appIntent,
                            fallback = Intent(Settings.ACTION_SETTINGS),
                            label = "this app’s settings",
                            onSuccess = model::reportLaunchSuccess,
                            onFailure = model::reportLaunchFailure
                        )
                    }
                ) {
                    Text("Open this app’s settings")
                }

                Spacer(Modifier.height(2.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun openSettings(
    context: Context,
    primary: Intent,
    fallback: Intent,
    label: String,
    onSuccess: (String) -> Unit,
    onFailure: () -> Unit
) {
    try {
        context.startActivity(primary)
        onSuccess(label)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(fallback)
            onSuccess("general settings")
        } catch (_: ActivityNotFoundException) {
            onFailure()
        } catch (_: SecurityException) {
            onFailure()
        }
    } catch (_: SecurityException) {
        onFailure()
    }
}
