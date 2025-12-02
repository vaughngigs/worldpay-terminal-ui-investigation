package com.example.worldpay_terminal_ui_test

import android.content.Context
import com.fis.tripos.terminalui.UiDeviceListener

/**
 * Singleton to hold the current UiDeviceListener instance
 * This allows sharing the listener between activities without serialization
 */
object DeviceListenerHolder {
    private var listener: UiDeviceListener? = null

    fun setListener(context: Context, transactionAmount: String): UiDeviceListener {
        // Create listener using the SimpleDeviceListener factory
        listener = SimpleDeviceListener.create(context, transactionAmount)
        return listener!!
    }

    fun getListener(): UiDeviceListener? {
        return listener
    }

    fun clear() {
        listener = null
    }
}

