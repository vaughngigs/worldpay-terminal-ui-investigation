package com.worldpay.printsdk

import android.content.Context

/**
 * Stub implementation of PrinterSDK to prevent NoClassDefFoundError
 * when the actual Worldpay Printer SDK AAR is not available.
 *
 * This allows Terminal UI to function without printing capabilities.
 * Replace this with the actual printsdk-release.aar if printing is needed.
 *
 * NOTE: This uses Kotlin 'object' pattern to match the INSTANCE field
 * that the Terminal UI SDK expects in the bytecode.
 */
object PrinterSDK {

    @JvmStatic
    fun getInstance(context: Context): PrinterSDK {
        return this
    }

    @JvmStatic
    fun getInstance(): PrinterSDK {
        return this
    }

    @JvmStatic
    fun initialize(context: Context) {
        // Stub - no-op
        println("PrinterSDK: initialize() called (stub implementation - printing disabled)")
    }

    @JvmStatic
    fun isInitialized(): Boolean {
        return false
    }

    // Note: This method is called as an instance method by Terminal UI SDK,
    // so it must NOT have @JvmStatic annotation
    fun isSDKInitialized(): Boolean {
        return false
    }

    @JvmStatic
    fun isPrinterAvailable(): Boolean {
        return false
    }

    @JvmStatic
    fun printReceipt(receiptData: Any?) {
        // Stub - no-op
        println("PrinterSDK: printReceipt() called (stub implementation - printing disabled)")
    }

    @JvmStatic
    fun printText(text: String?) {
        // Stub - no-op
        println("PrinterSDK: printText() called (stub implementation - printing disabled)")
    }

    @JvmStatic
    fun setPrinterEnabled(enabled: Boolean) {
        // Stub - no-op
    }

    @JvmStatic
    fun getPrinterStatus(): Int {
        return -1 // Not available
    }
}

