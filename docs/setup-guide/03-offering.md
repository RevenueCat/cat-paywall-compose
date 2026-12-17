# 3. Offering

## Goal

Put the product in an offering and make it the default offering. The app never asks for an offering by identifier: it loads `offerings.current`, which is the default offering unless Targeting serves another one.

## Steps

1. In the sidebar, open **Product catalog** > **Offerings** and click **New offering**.
2. Set **Identifier** to, for example, `default`. You can't change it later. Set **Display Name** to, for example, `Cat Articles`.
3. Click **New Package**:
   - **Identifier**: **Monthly** (the SDK sees it as `$rc_monthly`). The app does not look for a specific package type, so any identifier works.
   - **Description**: for example `Monthly premium`.
   - For your Test Store app (or Google Play app), **Select product** and pick the product from chapter 2.
4. Click **Save**.
5. Back on the **Offerings** list, open the three-dot menu on your offering's row and choose **Make Default**. Confirm with **Make default**. If the offering is already the default, the item is disabled.

**Package order matters.** The slide-to-unlock screen (chapter 6) buys the first package. If you add more packages, open the offering, click **Edit**, and drag the one you want first to the top of the list.

## Where this lives in the code

- `core/data/src/main/kotlin/com/revenuecat/articles/paywall/coredata/repository/PaywallsRepositoryImpl.kt`: `fetchOffering()` emits `Purchases.sharedInstance.awaitOfferings().current`, or the error "No current offering available".
- Callers: `CustomCatPaywallsViewModel` (slide-to-unlock screen), `CatArticlesDetailViewModel` (promo sheet) and `SubscriptionManagementViewModel`.
- `PremiumPaywallDialog` passes no offering to `PaywallDialog`, so RevenueCatUI shows the current offering too.

## Check it works

1. Relaunch the app.
2. Tap an article that shows the **Premium** pill with a lock. A paywall dialog opens and lists your package. Until you design one in chapter 4, RevenueCat shows its default paywall, which lists every package in the offering.

If the slide-to-unlock screen later shows the toast "No current offering available", no offering is marked as default.
