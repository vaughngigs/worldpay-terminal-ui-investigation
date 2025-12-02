package com.example.worldpay_terminal_ui_test

import android.content.Context
import com.fis.tripos.terminalui.UiDeviceListener
import com.vantiv.triposmobilesdk.SaleRequestListener
import com.vantiv.triposmobilesdk.requests.SaleRequest
import com.vantiv.triposmobilesdk.responses.SaleResponse
import java.math.BigDecimal

/**
 * Factory for creating UiDeviceListener instances for testing Terminal UI
 */
object SimpleDeviceListener {

    /**
     * Create a new UiDeviceListener for a Sale transaction
     */
    fun create(context: Context, transactionAmount: String = "10.00"): UiDeviceListener {
        println("Creating UiDeviceListener for Sale with amount: $transactionAmount")

        val saleRequest = SaleRequest()
        saleRequest.setTransactionAmount(BigDecimal(transactionAmount))

        val saleListener = object : SaleRequestListener {
            override fun onSaleRequestCompleted(response: SaleResponse?) {
                println("Sale transaction completed")
                println("Response: $response")
            }

            override fun onSaleRequestError(exception: Exception?) {
                println("Sale error: ${exception?.message}")
                exception?.printStackTrace()
            }
        }

        return UiDeviceListener(context, saleRequest, saleListener)
    }
}

