package com.tv.inapppurchases.amazon

object Utils {
    var purchaseInProgress = false
    var purchaseType: String? = ""
    var hasActiveSubscription = false
    var isGetSubscriptionAPICompleted = false

    const val YEARLY_TERM_SKU = "haiti-news-channel-yearly-subscription-term"
    const val MONTHLY_TERM_SKU = "haiti-news-channel-monthly-subscription-term"

    const val YEARLY_PARENT_SKU = "haiti-news-channel-yearly-subscription"
    const val MONTHLY_PARENT_SKU = "haiti-news-channel-monthly-subscription"
}