# 2. Products and entitlement

## Goal

Create a subscription product and the `premium` entitlement it unlocks. The app checks `premium` for unlimited reading, premium-only articles and bookmarks.

## Steps

### Create the product (Test Store)

1. In the sidebar, open **Product catalog** > **Products** and click **New product**.
2. Under **Choose an App**, pick your Test Store app.
3. Fill in the form:
   - **Identifier**: for example `cat_premium_monthly`.
   - **Product type**: **Auto-renewing subscription**.
   - **Duration**: **Monthly**.
   - A price.
4. Click **Create Product**.

You can't edit a Test Store product's identifier, duration or price after you save it. To change them, create a new product and swap it into the offering.

If your project already has Test Store products (new projects come with some), you can use one of them instead.

**Using Google Play instead of steps 1 to 4:** create the subscription and its base plan in Google Play Console first (see [Google Play product setup](https://www.revenuecat.com/docs/getting-started/entitlements/android-products)). Then click **New product**, pick your Google Play app, and choose **Import products**, or enter the subscription ID and base plan ID by hand.

### Create the entitlement

5. Open **Product catalog** > **Entitlements** and click **New entitlement**.
6. Set **Identifier** to `premium`, exactly. The code compares this string. Set **Display Name** to `Premium`, then click **Add**.
7. Open the `premium` entitlement. In **Associated products**, click **Attach**, select your product, and click **Attach**.

Every product a reader can buy in this app must be attached to `premium`. A purchase of an unattached product succeeds but unlocks nothing.

## Where this lives in the code

- `core/designsystem/src/main/res/values/strings.xml`: `<string name="entitlement_premium">premium</string>`, read with `stringResource(R.string.entitlement_premium)` in:
  - `feature/home/src/main/kotlin/com/revenuecat/articles/paywall/feature/home/CatArticlesHome.kt`
  - `feature/article/src/main/kotlin/com/revenuecat/articles/paywall/feature/article/CatArticlesDetail.kt`
  - `feature/bookmarks/src/main/kotlin/com/revenuecat/articles/paywall/feature/bookmarks/BookmarksScreen.kt`
  - `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/PremiumPaywallDialog.kt`
- `feature/subscriptions/src/main/kotlin/com/revenuecat/articles/paywall/feature/subscriptions/SubscriptionManagementScreen.kt`: a literal `"premium"`.
- `core/model/src/main/kotlin/com/revenuecat/articles/paywall/core/model/ArticleAccess.kt`: `DAILY_FREE_ARTICLE_LIMIT = 3`.
- No product identifier appears in the app code. The app only sees products through the offering (chapter 3).

## Check it works

1. In the dashboard, open **Product catalog** > **Entitlements** > `premium`. **Associated products** lists your product.
2. You test a purchase in the app after chapter 3.
