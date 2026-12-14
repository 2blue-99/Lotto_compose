package com.lucky_lotto.mvi_test.util

import android.app.Activity
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

sealed interface BillingState {
    data object Idle : BillingState
    data object Loading : BillingState
    data object Success : BillingState
    /** 나중에 결제되는 수단 — 결제가 끝나면 처리된다(0009) */
    data object Pending : BillingState
    data object Canceled : BillingState
    data class Error(val message: String) : BillingState
}

/**
 * 커피 후원(여러 번 살 수 있는 상품. 가격은 Play Console에서 정한다).
 * 2.0: 대기 결제도 완료되면 소진하고, 앱을 켤 때 처리 안 된 구매를 확인한다(ads-billing.md 3절).
 */
class BillingManager(private val activity: Activity) {
    private val _state = MutableStateFlow<BillingState>(BillingState.Idle)
    val state: StateFlow<BillingState> = _state.asStateFlow()

    private val client: BillingClient = BillingClient.newBuilder(activity)
        .setListener { result, purchases -> onPurchases(result, purchases) }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    /** 앱을 켤 때: 처리 안 된 구매 확인 */
    fun checkUnfinished() = connect {
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { r, list ->
            if (r.responseCode == BillingClient.BillingResponseCode.OK) {
                list.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { consume(it, silent = true) }
            }
        }
    }

    fun startPurchase() {
        _state.value = BillingState.Loading
        connect(onFail = { _state.value = BillingState.Error("결제 서비스에 연결하지 못했습니다") }) { launch() }
    }

    fun resetState() { _state.value = BillingState.Idle }

    private fun connect(onFail: () -> Unit = {}, block: () -> Unit) {
        if (client.isReady) { block(); return }
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(r: BillingResult) {
                if (r.responseCode == BillingClient.BillingResponseCode.OK) block()
                else { Timber.e("결제 연결 실패 ${r.debugMessage}"); onFail() }
            }

            override fun onBillingServiceDisconnected() {
                if (_state.value == BillingState.Loading) _state.value = BillingState.Idle
            }
        })
    }

    private fun launch() {
        val params = QueryProductDetailsParams.newBuilder().setProductList(
            listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(PRODUCT_ID)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
        ).build()
        client.queryProductDetailsAsync(params) { r, found ->
            val list = found.productDetailsList
            if (r.responseCode == BillingClient.BillingResponseCode.OK && list.isNotEmpty()) {
                val flow = BillingFlowParams.newBuilder().setProductDetailsParamsList(
                    listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(list[0]).build())
                ).build()
                activity.runOnUiThread { client.launchBillingFlow(activity, flow) }
            } else {
                Timber.e("상품 정보 실패 ${r.debugMessage}")
                _state.value = BillingState.Error("상품 정보를 불러오지 못했습니다")
            }
        }
    }

    private fun onPurchases(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> purchases.orEmpty().forEach { p ->
                when (p.purchaseState) {
                    Purchase.PurchaseState.PURCHASED -> consume(p, silent = false)
                    Purchase.PurchaseState.PENDING -> _state.value = BillingState.Pending
                    else -> Unit
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> _state.value = BillingState.Canceled
            else -> {
                Timber.e("결제 실패 ${result.debugMessage}")
                _state.value = BillingState.Error("결제하지 못했습니다")
            }
        }
    }

    private fun consume(p: Purchase, silent: Boolean) {
        client.consumeAsync(ConsumeParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) { r, _ ->
            if (r.responseCode == BillingClient.BillingResponseCode.OK) {
                if (!silent || _state.value == BillingState.Pending) _state.value = BillingState.Success
            } else if (!silent) {
                _state.value = BillingState.Error("결제를 마무리하지 못했습니다")
            }
        }
    }

    fun endConnection() = client.endConnection()

    companion object {
        const val PRODUCT_ID = "com.lucky_lotto.mvi_test.coffee"
    }
}
