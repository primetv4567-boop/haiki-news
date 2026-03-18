package com.tv.inapppurchases.amazon

import android.content.Context
import android.text.TextUtils
import android.util.Log
import com.amazon.device.iap.PurchasingListener
import com.amazon.device.iap.PurchasingService
import com.amazon.device.iap.model.FulfillmentResult
import com.amazon.device.iap.model.ProductDataResponse
import com.amazon.device.iap.model.ProductType
import com.amazon.device.iap.model.PurchaseResponse
import com.amazon.device.iap.model.PurchaseUpdatesResponse
import com.amazon.device.iap.model.UserDataResponse
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar

class SamplePurchasingListener (private val context: Context) {

    interface LocalAmazonPurchaseLister {
        fun onPurchaseSuccess(response: PurchaseResponse, isSVOD: Boolean)
        fun onAlreadyPurchaseSuccess(response: PurchaseResponse, isSVOD: Boolean)
        fun onPurchaseError(response: PurchaseResponse)
        fun onPurchaseUpdatesResponseError(response: PurchaseUpdatesResponse)
        fun onPurchaseUpdateResponse(response: PurchaseUpdatesResponse, isSVOD: Boolean)
        fun onGetProductData(response: ProductDataResponse)
    }

    fun amazonPurchaseItem(skuID: String?) {
        if (TextUtils.isEmpty(skuID).not()) {
            Utils.purchaseInProgress = true
            val requestId = PurchasingService.purchase(skuID)
        }
    }

    fun getProductData(skuSet: MutableSet<String>){
        PurchasingService.getProductData(skuSet)
    }

    fun setupAmazonIAP(localListener: LocalAmazonPurchaseLister){
        PurchasingService.registerListener(
            context,
            object : PurchasingListener {
                override fun onUserDataResponse(userDataResponse: UserDataResponse) {

                }

                override fun onProductDataResponse(productDataResponse: ProductDataResponse) {
                    Log.e("AMAZON_IAP","onProductDataResponse = ${productDataResponse.toJSON()}")
                    localListener.onGetProductData(productDataResponse)
                }

                override fun onPurchaseResponse(response: PurchaseResponse) {
                    Log.e("AMAZON_IAP","onPurchaseResponse = ${response.toJSON()}")
                    when (response.requestStatus) {
                        PurchaseResponse.RequestStatus.FAILED, PurchaseResponse.RequestStatus.INVALID_SKU -> {
                            Utils.purchaseType =""
                            Utils.purchaseInProgress = false
                            localListener.onPurchaseError(response)
                        }
                        PurchaseResponse.RequestStatus.SUCCESSFUL -> {
                            PurchasingService.notifyFulfillment(response.receipt.receiptId, FulfillmentResult.FULFILLED)
                            Utils.purchaseInProgress = false

                            val productType = response.receipt.productType
                            if (productType == ProductType.SUBSCRIPTION) {
                                PurchasingService.notifyFulfillment(
                                    response.receipt.receiptId,
                                    FulfillmentResult.FULFILLED
                                )
                                Utils.hasActiveSubscription = true

                                localListener.onPurchaseSuccess(response, true)

                            } else if (productType == ProductType.CONSUMABLE) {
                                localListener.onPurchaseSuccess(response, false)
                            }
                        }
                        PurchaseResponse.RequestStatus.ALREADY_PURCHASED -> {
                            PurchasingService.notifyFulfillment(response.receipt.receiptId, FulfillmentResult.FULFILLED)
                            Utils.purchaseInProgress = false

                            val productType = response.receipt.productType
                            if (productType == ProductType.SUBSCRIPTION ){
                                localListener.onAlreadyPurchaseSuccess(response, true)

                            }else if (productType == ProductType.CONSUMABLE ){
                                localListener.onAlreadyPurchaseSuccess(response, false)

                            }
                        }
                        PurchaseResponse.RequestStatus.NOT_SUPPORTED -> {
                            localListener.onPurchaseError(response)

                        }

                        PurchaseResponse.RequestStatus.PENDING -> {

                        }
                    }
                }

                override fun onPurchaseUpdatesResponse(purchaseUpdatesResponse: PurchaseUpdatesResponse) {
                    Log.e("AMAZON_IAP","onPurchaseUpdatesResponse = ${purchaseUpdatesResponse.toJSON()}")

                    val status: PurchaseUpdatesResponse.RequestStatus = purchaseUpdatesResponse.requestStatus
                    when (status) {
                        PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL -> {
                            if (purchaseUpdatesResponse.receipts.size > 0) {
                                for (receipt in purchaseUpdatesResponse.receipts) {
                                    when (receipt.productType) {
                                        ProductType.SUBSCRIPTION -> {

                                            var endDate: Long = 0
                                            var todayDate: Long = 0
                                            if (receipt.cancelDate != null && receipt.cancelDate.toString().isNotEmpty()) {
                                                val givenDateString = receipt.cancelDate.toString()
                                                val sdf = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy")
                                                try {
                                                    val mDate = sdf.parse(givenDateString)
                                                    endDate = mDate?.time ?: 0
                                                } catch (e: ParseException) {
                                                    e.printStackTrace()
                                                }
                                                val c = Calendar.getInstance()
                                                val df = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy")
                                                val formattedDate = df.format(c.time)
                                                try {
                                                    val mDate = df.parse(formattedDate)
                                                    todayDate = mDate?.time ?: 0
                                                } catch (e: ParseException) {
                                                    e.printStackTrace()
                                                }
                                            }
                                            if (todayDate <= endDate) {
                                                Utils.hasActiveSubscription = true
                                                break
                                            }
                                        }

                                        ProductType.CONSUMABLE -> {
                                        }

                                        ProductType.ENTITLED -> {}
                                    }
                                }
                            } else {
                                Utils.hasActiveSubscription = false
                            }
                            if (purchaseUpdatesResponse.hasMore()) {
                                PurchasingService.getPurchaseUpdates(false)
                            }
                            Utils.isGetSubscriptionAPICompleted = true
                        }
                        PurchaseUpdatesResponse.RequestStatus.FAILED -> {
                            Utils.hasActiveSubscription = false
                            Utils.isGetSubscriptionAPICompleted = true
                            localListener.onPurchaseUpdatesResponseError(purchaseUpdatesResponse)

                        }
                        PurchaseUpdatesResponse.RequestStatus.NOT_SUPPORTED -> {
                            Utils.hasActiveSubscription = false
                            Utils.isGetSubscriptionAPICompleted = true
                            localListener.onPurchaseUpdatesResponseError(purchaseUpdatesResponse)

                        }
                    }
                }
            })
    }
}