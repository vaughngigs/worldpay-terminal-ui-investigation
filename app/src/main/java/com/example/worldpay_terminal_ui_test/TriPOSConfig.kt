package com.example.worldpay_terminal_ui_test

import com.vantiv.triposmobilesdk.ApplicationConfiguration
import com.vantiv.triposmobilesdk.Configuration
import com.vantiv.triposmobilesdk.DeviceConfiguration
import com.vantiv.triposmobilesdk.HostConfiguration
import com.vantiv.triposmobilesdk.StoreAndForwardConfiguration
import com.vantiv.triposmobilesdk.TransactionConfiguration
import com.vantiv.triposmobilesdk.enums.AddressVerificationCondition
import com.vantiv.triposmobilesdk.enums.ApplicationMode
import com.vantiv.triposmobilesdk.enums.CurrencyCode
import com.vantiv.triposmobilesdk.enums.DeviceType
import com.vantiv.triposmobilesdk.enums.PaymentProcessor
import com.vantiv.triposmobilesdk.enums.TerminalType
import com.vantiv.triposmobilesdk.enums.TipSelectionType
import java.math.BigDecimal

/**
 * Configuration class for triPOS SDK initialization
 * Uses test credentials from the sample app
 */
object TriPOSConfig {

    // Test credentials from sample app
    private const val ACCOUNT_ID = "1001182"
    private const val ACCOUNT_TOKEN = "B0A8F8BD6BE2F9F710ECF248CF62439794BF87DBFC997E5BADEF75255689065A88132F01"
    private const val ACCEPTOR_ID = "123"
    private const val APPLICATION_ID = "8414"
    private const val APPLICATION_NAME = "Worldpay Terminal UI Test"
    private const val APPLICATION_VERSION = "1.0.0"
    private const val TERMINAL_ID = "1234"
    private const val VAULT_ID = "174"
    private const val STORE_CARD_ID = "631522003"
    private const val STORE_CARD_PASSWORD = "xyz"

    private var configuration: Configuration? = null

    /**
     * Get the shared triPOS configuration
     * Initializes if not already done
     */
    fun getSharedConfig(): Configuration {
        if (configuration == null) {
            configuration = Configuration().apply {
                setupApplicationConfiguration(this)
                setupHostConfiguration(this)
                setupDeviceConfiguration(this)
                setupTransactionConfiguration(this)
                setupStoreAndForwardConfiguration(this)
            }
        }
        return configuration!!
    }

    /**
     * Setup application configuration
     */
    private fun setupApplicationConfiguration(config: Configuration) {
        val appConfig = ApplicationConfiguration()
        appConfig.setIdlePrompt("Worldpay Terminal UI Test")
        appConfig.setApplicationMode(ApplicationMode.TestCertification)
        config.setApplicationConfiguration(appConfig)
    }

    /**
     * Setup host configuration with test credentials
     */
    private fun setupHostConfiguration(config: Configuration) {
        val hostConfig = HostConfiguration()

        // Set test credentials
        hostConfig.setAcceptorId(ACCEPTOR_ID)
        hostConfig.setAccountId(ACCOUNT_ID)
        hostConfig.setAccountToken(ACCOUNT_TOKEN)

        // Set application info
        hostConfig.setApplicationId(APPLICATION_ID)
        hostConfig.setApplicationName(APPLICATION_NAME)
        hostConfig.setApplicationVersion(APPLICATION_VERSION)

        // Optional configurations
        hostConfig.setVaultId(VAULT_ID)
        hostConfig.setStoreCardId(STORE_CARD_ID)
        hostConfig.setStoreCardPassword(STORE_CARD_PASSWORD)

        // Set payment processor
        hostConfig.setPaymentProcessor(PaymentProcessor.Worldpay)

        config.setHostConfiguration(hostConfig)
    }

    /**
     * Setup device configuration
     * Using Null device type for testing without physical hardware
     */
    private fun setupDeviceConfiguration(config: Configuration) {
        val deviceConfig = DeviceConfiguration()

        deviceConfig.setDeviceType(DeviceType.Null)
        deviceConfig.setTerminalId(TERMINAL_ID)
        deviceConfig.setTerminalType(TerminalType.Mobile)

        // Enable various input methods
        deviceConfig.setContactlessAllowed(true)
        deviceConfig.setKeyedEntryAllowed(true)
        deviceConfig.setHeartbeatEnabled(true)
        deviceConfig.setBarcodeReaderEnabled(true)

        // Sleep timeout (5 minutes)
        deviceConfig.setSleepTimeoutSeconds(BigDecimal(300))

        config.setDeviceConfiguration(deviceConfig)
    }

    /**
     * Setup transaction configuration
     */
    private fun setupTransactionConfiguration(config: Configuration) {
        val transactionConfig = TransactionConfiguration()

        transactionConfig.setAddressVerificationCondition(AddressVerificationCondition.Keyed)
        transactionConfig.setAmountConfirmationEnabled(true)
        transactionConfig.setConvenienceFeeConfirmationEnabled(false)
        transactionConfig.setEmvAllowed(true)

        // Tip configuration
        transactionConfig.setTipAllowed(true)
        transactionConfig.setTipEntryAllowed(true)
        transactionConfig.setTipSelectionType(TipSelectionType.Amount)
        transactionConfig.setTipOptions(arrayOf(
            BigDecimal("1.00"),
            BigDecimal("2.00"),
            BigDecimal("3.00")
        ))

        // Debit and cashback
        transactionConfig.setDebitAllowed(true)
        transactionConfig.setCashbackAllowed(true)
        transactionConfig.setCashbackEntryAllowed(true)
        transactionConfig.setCashbackEntryIncrement(5)
        transactionConfig.setCashbackEntryMaximum(100)
        transactionConfig.setCashbackOptions(arrayOf(
            BigDecimal("5.00"),
            BigDecimal("10.00"),
            BigDecimal("15.00")
        ))

        // Additional features
        transactionConfig.setGiftCardAllowed(true)
        transactionConfig.setQuickChipAllowed(true)
        transactionConfig.setPreReadQuickChipPlaceHolderAmount(BigDecimal.ONE)
        transactionConfig.setDuplicateTransactionsAllowed(true)
        transactionConfig.setShouldConfirmSurchargeAmount(true)
        transactionConfig.setPartialApprovalAllowed(false)

        // Currency
        transactionConfig.setCurrencyCode(CurrencyCode.USD)

        config.setTransactionConfiguration(transactionConfig)
    }

    /**
     * Setup store and forward configuration
     */
    private fun setupStoreAndForwardConfiguration(config: Configuration) {
        val storeAndForwardConfig = StoreAndForwardConfiguration()

        storeAndForwardConfig.setNumberOfDaysToRetainProcessedTransactions(1)
        storeAndForwardConfig.setShouldTransactionsBeAutomaticallyForwarded(false)
        storeAndForwardConfig.setTransactionAmountLimit(50)
        storeAndForwardConfig.setUnprocessedTotalAmountLimit(100)

        config.setStoreAndForwardConfiguration(storeAndForwardConfig)
    }

    /**
     * Clear the configuration (useful for testing)
     */
    fun clearConfig() {
        configuration = null
    }
}

