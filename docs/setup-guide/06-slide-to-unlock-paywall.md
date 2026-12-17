# 6. Slide-to-unlock paywall

## Goal

Understand the custom paywall screen and choose the package it buys. The screen embeds your dashboard paywall full screen and adds a "Slide to subscribe" control that buys the default offering's first package directly, without a purchase button in the paywall.

## Steps

There is no separate dashboard object for this screen. It reuses the default offering (chapter 3) and its paywall (chapter 4).

1. Open **Product catalog** > **Offerings** and open your default offering.
2. If it has more than one package, click **Edit** and drag the package the slider should buy to the top of the list. The SDK returns packages in this order.
3. Click **Save**.

Exit offers do not apply here, because the paywall is embedded rather than presented.

## Where this lives in the code

- `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/CatCustomPaywalls.kt`: embeds `Paywall(PaywallOptions)` with the current offering and overlays `SlideToUnlock` from `com.revenuecat.purchases:slide-to-unlock`. It buys `offering.availablePackages.first()`.
- `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/CustomCatPaywallsViewModel.kt`: runs the purchase through `PaywallsRepository.awaitPurchases`. On success the screen closes. On failure a toast shows the error and the slider resets.
- `core/designsystem/src/main/res/values/strings.xml`: `slide_subscribe` ("Slide to subscribe").
- `feature/article/src/main/kotlin/com/revenuecat/articles/paywall/feature/article/CatArticlesDetail.kt`: the **Join Cat Articles** buttons that open this screen.

## Check it works

Start as a free reader (see [Testing tips](README.md#testing-tips)).

1. Open any free article from Home, scroll to the end, and tap **Join Cat Articles**. The slide-to-unlock screen opens with your paywall behind the slider.
2. Drag **Slide to subscribe** to the end. The Test Store dialog appears.
3. Tap **Test failed purchase**. A toast shows the error and the slider resets.
4. Slide again and tap **Test valid purchase**. The screen closes and you are back on the article. Go back to Home: the quota banner is gone.

Once a free reader passes the daily limit, the article screen shows "Daily limit reached" with the same **Join Cat Articles** button.
