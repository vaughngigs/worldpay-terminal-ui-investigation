package com.example.worldpay_terminal_ui_test

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.worldpay_terminal_ui_test.ui.theme.WorldpayTerminalUITestTheme
import com.fis.tripos.terminalui.TerminalActivity

class MainActivity : ComponentActivity() {

    private var isTriPOSInitialized by mutableStateOf(false)
    private var isInitializing by mutableStateOf(false)
    private var initializationError by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize triPOS SDK with test credentials
        initializeTriPOS()

        enableEdgeToEdge()
        setContent {
            WorldpayTerminalUITestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TerminalUIDemo(
                        modifier = Modifier.padding(innerPadding),
                        onLaunchTerminalActivity = { launchTerminalActivity() },
                        isTriPOSInitialized = isTriPOSInitialized,
                        isInitializing = isInitializing,
                        initializationError = initializationError,
                        onRetryInitialization = { initializeTriPOS() }
                    )
                }
            }
        }
    }

    private fun initializeTriPOS() {
        isInitializing = true
        initializationError = null

        TriPOSManager.initialize(
            context = this,
            onSuccess = {
                isTriPOSInitialized = true
                isInitializing = false
                println("triPOS SDK initialized successfully with test credentials!")
            },
            onError = { error ->
                isTriPOSInitialized = false
                isInitializing = false
                initializationError = error
                println("triPOS SDK initialization failed: $error")
            }
        )
    }

    private fun launchTerminalActivity() {
        // Check if triPOS SDK is initialized
        if (!isTriPOSInitialized) {
            showErrorDialog("Not Ready", "triPOS SDK is not initialized yet. Please wait for initialization to complete.")
            return
        }

        try {
            // Set up the device listener in the singleton holder
            val transactionAmount = "10.00"
            DeviceListenerHolder.setListener(this, transactionAmount)

            // Create intent for TerminalActivity
            val intent = Intent(this, TerminalActivity::class.java).apply {
                // Pass transaction configuration as primitives (these can be serialized)
                putExtra("AMOUNT", transactionAmount)
                putExtra("TRANSACTION_TYPE", "SALE")
            }

            // Launch the Terminal UI
            startActivityForResult(intent, REQUEST_CODE_TERMINAL_UI)

            println("TerminalActivity launched successfully with amount: $transactionAmount")

        } catch (e: Exception) {
            println("Error launching Terminal UI: ${e.message}")
            e.printStackTrace()
            showErrorDialog("Launch Error", e.message ?: "Unknown error occurred")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_TERMINAL_UI) {
            when (resultCode) {
                RESULT_OK -> {
                    println("Terminal UI completed successfully")
                    showResultDialog("Success", "Terminal UI completed")
                }
                RESULT_CANCELED -> {
                    println("Terminal UI was cancelled")
                    showResultDialog("Cancelled", "Terminal UI was cancelled")
                }
                else -> {
                    println("Terminal UI finished with code: $resultCode")
                    showResultDialog("Finished", "Terminal UI finished with code: $resultCode")
                }
            }
        }
    }

    private fun showErrorDialog(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showResultDialog(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up triPOS SDK when app is destroyed
        if (isTriPOSInitialized) {
            TriPOSManager.deinitialize()
        }
    }

    companion object {
        private const val REQUEST_CODE_TERMINAL_UI = 1001
    }
}

@Composable
fun TerminalUIDemo(
    modifier: Modifier = Modifier,
    onLaunchTerminalActivity: () -> Unit = {},
    isTriPOSInitialized: Boolean = false,
    isInitializing: Boolean = false,
    initializationError: String? = null,
    onRetryInitialization: () -> Unit = {}
) {
    var selectedDemo by remember { mutableStateOf<DemoScreen?>(null) }

    when (selectedDemo) {
        DemoScreen.KEYPAD -> KeypadDemoScreen(onBack = { selectedDemo = null })
        DemoScreen.PIN_ENTRY -> PinEntryDemoScreen(onBack = { selectedDemo = null })
        else -> DemoSelectionScreen(
            modifier = modifier,
            onLaunchTerminalActivity = onLaunchTerminalActivity,
            onSelectKeypadDemo = { selectedDemo = DemoScreen.KEYPAD },
            onSelectPinEntryDemo = { selectedDemo = DemoScreen.PIN_ENTRY },
            isTriPOSInitialized = isTriPOSInitialized,
            isInitializing = isInitializing,
            initializationError = initializationError,
            onRetryInitialization = onRetryInitialization
        )
    }
}

enum class DemoScreen {
    KEYPAD,
    PIN_ENTRY
}

@Composable
fun DemoSelectionScreen(
    modifier: Modifier = Modifier,
    onLaunchTerminalActivity: () -> Unit = {},
    onSelectKeypadDemo: () -> Unit = {},
    onSelectPinEntryDemo: () -> Unit = {},
    isTriPOSInitialized: Boolean = false,
    isInitializing: Boolean = false,
    initializationError: String? = null,
    onRetryInitialization: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Worldpay Terminal UI Test",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "FIS TriPOS Terminal UI SDK Demo",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Initialization Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    initializationError != null -> MaterialTheme.colorScheme.errorContainer
                    isInitializing -> MaterialTheme.colorScheme.primaryContainer
                    isTriPOSInitialized -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "triPOS SDK Status: ",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (isInitializing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when {
                        initializationError != null -> "❌ Failed: $initializationError"
                        isInitializing -> "⏳ Initializing with test credentials..."
                        isTriPOSInitialized -> "✅ Initialized and Ready"
                        else -> "⚠️ Not Initialized"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )

                if (initializationError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRetryInitialization,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retry Initialization")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Demo buttons
        DemoButton(
            text = "Launch Terminal Activity",
            description = "Full terminal UI flow",
            onClick = onLaunchTerminalActivity,
            enabled = isTriPOSInitialized
        )

        Spacer(modifier = Modifier.height(16.dp))

        DemoButton(
            text = "Keypad Component Demo",
            description = "Test numeric keypad",
            onClick = onSelectKeypadDemo,
            enabled = true // Standalone component, doesn't need SDK
        )

        Spacer(modifier = Modifier.height(16.dp))

        DemoButton(
            text = "PIN Entry Screen Demo",
            description = "Test PIN entry UI",
            onClick = onSelectPinEntryDemo,
            enabled = true // Standalone component, doesn't need SDK
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "SDK Info",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Using test credentials from sample app",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Account ID: 1001182",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Mode: TestCertification",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Package: com.fis.tripos.terminalui\nVersion: Release\nMin SDK: 29",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun DemoButton(
    text: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun KeypadDemoScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopAppBar(
            title = { Text("Keypad Demo") },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("← Back")
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Here we would use the actual Keypad composable from Terminal UI SDK
        // import com.fis.tripos.terminalui.composables.Keypad
        // Keypad(onKeyPressed = { key -> /* handle key */ })

        Text(
            text = "Keypad Component",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Terminal UI Keypad would render here",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "To use: Import and call the Keypad composable from com.fis.tripos.terminalui.composables",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PinEntryDemoScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopAppBar(
            title = { Text("PIN Entry Demo") },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("← Back")
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Here we would use the actual ScreenPinpad composable from Terminal UI SDK
        // import com.fis.tripos.terminalui.composables.ScreenPinpad
        // ScreenPinpad(state = pinEntryState)

        Text(
            text = "PIN Entry Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Terminal UI PIN Entry screen would render here",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "To use: Import and call ScreenPinpad from com.fis.tripos.terminalui.composables",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        navigationIcon()
        Spacer(modifier = Modifier.width(16.dp))
        title()
    }
}