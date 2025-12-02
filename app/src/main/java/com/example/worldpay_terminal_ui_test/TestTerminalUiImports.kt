package com.example.worldpay_terminal_ui_test

/**
 * Test file to verify if Terminal UI SDK composables are accessible
 * If this file compiles without errors, the composables are public
 * If it shows errors, the composables are internal/inaccessible
 */

// Test 1: Try to import TerminalActivity (this should work)
import com.fis.tripos.terminalui.TerminalActivity

// Test 2: Try to import screen composables
// Testing if they're accessible:

import com.fis.tripos.terminalui.composables.ScreenPinpadKt
import com.fis.tripos.terminalui.composables.ScreenSwipeCardKt
import com.fis.tripos.terminalui.composables.ScreenBusyKt
import com.fis.tripos.terminalui.composables.KeypadKt
import com.fis.tripos.terminalui.composables.ButtonsKt

// Test 3: Try to use them in a function
import androidx.compose.runtime.Composable

@Composable
fun TestComposableAccess() {
    // This will fail if composables are internal or if signature is wrong
    ScreenPinpadKt.ScreenPinpad(
        "25.99",
        false,
        "****1234",
        0,
        androidx.compose.runtime.currentComposer,
        0,
        0
    )
}

class TestTerminalUiImports {
    // Test if we can reference TerminalActivity class
    fun testActivityAccess() {
        val activityClass = TerminalActivity::class.java
        println("TerminalActivity is accessible: ${activityClass.name}")
    }
}
