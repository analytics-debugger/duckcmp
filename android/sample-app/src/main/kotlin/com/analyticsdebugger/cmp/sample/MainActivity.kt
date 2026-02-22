package com.analyticsdebugger.cmp.sample

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.analyticsdebugger.cmp.ConsentCallback
import com.analyticsdebugger.cmp.DuckCMP
import com.analyticsdebugger.cmp.model.ConsentButton
import com.analyticsdebugger.cmp.model.ConsentConfig
import com.analyticsdebugger.cmp.model.ConsentLayout
import com.analyticsdebugger.cmp.model.ConsentResult
import com.analyticsdebugger.cmp.model.ConsentStatus
import com.analyticsdebugger.cmp.model.ConsentTheme

// Uses the 4 default categories from ConsentCategory.defaults():
// 1. Necessary (required), 2. Analytics, 3. Marketing, 4. Preferences

private val customTheme = ConsentTheme(
    primaryColor = 0xFF6200EE,
    backgroundColor = 0xFFFFFFFF,
    textColor = 0xFF333333,
    titleColor = 0xFF111111,
    buttonTextColor = 0xFFFFFFFF,
    secondaryButtonTextColor = 0xFF6200EE,
    cornerRadius = 16f,
    overlayColor = 0x99000000
)

private fun buildConfig(layout: ConsentLayout, requireConsent: Boolean = true) = ConsentConfig(
    dialogTitle = "Your Privacy Matters",
    dialogMessage = "We value your privacy. Choose which data categories you allow us to use. You can change your preferences at any time.",
    acceptAllLabel = "Allow All",
    rejectAllLabel = "Deny All",
    saveChoicesLabel = "Confirm My Choices",
    manageLabel = "Manage Preferences",
    requireConsent = requireConsent,
    buttons = listOf(
        ConsentButton.MANAGE,
        ConsentButton.SAVE_CHOICES,
        ConsentButton.ACCEPT_ALL,
        ConsentButton.REJECT_ALL
    ),
    layout = layout,
    theme = customTheme
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DuckCMP.initialize(this, buildConfig(ConsentLayout.POPUP))

        setContent {
            MaterialTheme {
                SampleScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SampleScreen() {
    val activity = LocalContext.current as ComponentActivity
    var consentStatus by remember { mutableStateOf(DuckCMP.getConsentStatus().name) }
    var categoryStates by remember { mutableStateOf(getCategoryStates()) }
    var showWebView by remember { mutableStateOf(false) }
    var selectedLayout by remember { mutableStateOf(ConsentLayout.POPUP) }

    DisposableEffect(Unit) {
        val callback = object : ConsentCallback {
            override fun onConsentGiven(result: ConsentResult) {
                consentStatus = result.status.name
                categoryStates = getCategoryStates()
            }
            override fun onConsentRevoked() {
                consentStatus = ConsentStatus.UNKNOWN.name
                categoryStates = getCategoryStates()
            }
            override fun onDialogDismissed() {}
        }
        DuckCMP.addCallback(callback)
        onDispose { DuckCMP.removeCallback(callback) }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("DuckCMP Sample") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Consent Status: $consentStatus", style = MaterialTheme.typography.titleMedium)

            // Layout picker
            Text("Layout:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConsentLayout.entries.forEach { layout ->
                    FilterChip(
                        selected = selectedLayout == layout,
                        onClick = {
                            selectedLayout = layout
                            DuckCMP.updateConfig(buildConfig(layout))
                        },
                        label = { Text(layout.name) }
                    )
                }
            }

            // Show dialog with selected layout
            Button(
                onClick = {
                    DuckCMP.updateConfig(buildConfig(selectedLayout))
                    DuckCMP.showConsentDialog(activity)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Show ${selectedLayout.name} Dialog")
            }

            OutlinedButton(
                onClick = {
                    DuckCMP.reset()
                    consentStatus = ConsentStatus.UNKNOWN.name
                    categoryStates = getCategoryStates()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Consent")
            }

            HorizontalDivider()

            // Per-category status
            categoryStates.forEach { (name, granted) ->
                Text("$name: ${if (granted) "Granted" else "Denied"}")
            }

            HorizontalDivider()

            Button(
                onClick = { showWebView = !showWebView },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (showWebView) "Hide WebView" else "Show WebView Test")
            }

            if (showWebView) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewClient = WebViewClient()
                            DuckCMP.attachToWebView(this)
                            loadUrl("file:///android_asset/test_consent.html")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                )
            }
        }
    }
}

private fun getCategoryStates(): List<Pair<String, Boolean>> {
    val config = DuckCMP.getConfig()
    return config.categories.map { cat ->
        cat.name to DuckCMP.hasConsent(cat.id)
    }
}
