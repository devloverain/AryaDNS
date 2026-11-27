package com.example.aryadns

import android.app.Activity
import android.content.Context
import com.example.aryadns.MainViewModel
// Poolakey imports commented out for GitHub release
// import ir.cafebazaar.poolakey.Connection
// import ir.cafebazaar.poolakey.Payment
// import ir.cafebazaar.poolakey.config.PaymentConfiguration
// import ir.cafebazaar.poolakey.config.SecurityCheck
// import ir.cafebazaar.poolakey.request.PurchaseRequest

/**
 * BillingManager handles Cafe Bazaar in-app purchases.
 * Currently disabled for GitHub release.
 */
class BillingManager(private val context: Context, private val viewModel: MainViewModel) {

    // private val rsaPublicKey = "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwCcXpGToRl3hnqDEdGWhRI+Hk7UID8PbbEGWVOXM4NOrbAW2FDl06WhlQbUw56amCeWXtkEPPjZyGv0M/GXH/QjVQ92x/IiGIGWQ3xg+QmUB7JUlqypwUEPnq9x1/GEn7dHNDAi5QUoSqdGt2esDz06eu4f/flDdLusJOapN7TMuhBw0IFWZ+wcZhfjsbYwexnfPnx9JcbBu/GRCnPQj7jl/kDdWAUDK9LAWm2plksCAwEAAQ=="
    // private val securityCheck = SecurityCheck.Enable(rsaPublicKey)
    // private val paymentConfiguration = PaymentConfiguration(securityCheck)
    // private val payment = Payment(context, paymentConfiguration)
    // private var paymentConnection: Connection? = null

    fun connect() {
        // Billing system disabled for GitHub release
        /*
        paymentConnection = payment.connect {
            connectionSucceed {
                checkPremiumStatus()
            }
            connectionFailed {
                viewModel.updatePremiumStatus(false)
            }
            disconnected {
            }
        }
        */
    }

    fun disconnect() {
        // paymentConnection?.disconnect()
    }

    fun checkPremiumStatus() {
        /*
        payment.getPurchasedProducts {
            querySucceed { purchasedProducts ->
                val isPremium = purchasedProducts.any { it.productId == "DTfzY4nXPdTDUXdrNibaBoZuhtbb3z2sN1_vbcJoQ2o" }
                viewModel.updatePremiumStatus(isPremium)
            }
            queryFailed {
                viewModel.updatePremiumStatus(false)
            }
        }
        payment.getSubscribedProducts {
            querySucceed { subscribedProducts ->
                val isPremium = subscribedProducts.any { it.productId == "DTfzY4nXPdTDUXdrNibaBoZuhtbb3z2sN1_vbcJoQ2o" }
                if (isPremium) viewModel.updatePremiumStatus(true)
            }
        }
        */
    }

    fun purchasePremium(activity: Activity) {
        /*
        val purchaseRequest = PurchaseRequest(
            productId = "DTfzY4nXPdTDUXdrNibaBoZuhtbb3z2sN1_vbcJoQ2o",
            payload = "premium_upgrade"
        )
        payment.purchaseProduct(
            registry = (activity as androidx.activity.ComponentActivity).activityResultRegistry,
            request = purchaseRequest
        ) {
            purchaseSucceed {
                viewModel.updatePremiumStatus(true)
            }
            purchaseFailed {
            }
        }
        */
    }
}
