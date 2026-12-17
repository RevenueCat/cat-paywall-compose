# 5. Premium articles and exit offers

## Goal

Premium-only articles open the paywall from chapter 4. Add an exit offer: a second paywall that RevenueCat shows when the reader closes that paywall without buying.

## How the app decides

The article feed marks three articles with `"premium": true`. Tapping one without the `premium` entitlement shows the current offering's paywall in a `PaywallDialog`, which supports exit offers. The daily quota never applies to premium articles. Nothing in the dashboard marks an article as premium.

## Steps

### Create the exit offer product

1. In **Product catalog** > **Products**, click **New product** and create a second Test Store product for the exit offer, for example `cat_premium_monthly_discount` with a lower price.
2. Open **Product catalog** > **Entitlements** > `premium`, click **Attach**, and attach the new product.
   If the exit offer product does not unlock `premium`, a purchase from the exit offer will not open the article.

### Create the exit offer offering and its paywall

3. In **Product catalog** > **Offerings**, click **New offering**. Set **Identifier** to, for example, `exit_offer`, add one package with the new product, and click **Save**. Do not make it the default.
4. Open the `exit_offer` offering, select the **Paywall** tab, click **Add Paywall** > **Use a template**, design it, and click **Publish**.

### Attach the exit offer to the main paywall

5. Open your default offering, select the **Paywall** tab, and open its paywall in the editor.
6. In the left sidebar, open **Settings** (the docs call it **Paywall settings**). Next to **Exit offer**, click **+**.
7. In **Paywall dismiss**, choose the paywall you made for `exit_offer` in step 4. The list shows paywall names, not offering identifiers.
8. Click **Publish changes**.

## Where this lives in the code

- `core/model/src/main/kotlin/com/revenuecat/articles/paywall/core/model/Article.kt`: `Article.premium`, `false` when the feed omits the key.
- `core/model/src/main/kotlin/com/revenuecat/articles/paywall/core/model/ArticleAccess.kt`: the premium-only rule.
- `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/PremiumPaywallDialog.kt`: `PremiumPaywallDialog(article, onClose)`. When a purchase or restore makes `premium` active, it closes and opens the article. Its dismiss request runs on the final dismissal, after any exit offer.
- Used by `feature/home/src/main/kotlin/com/revenuecat/articles/paywall/feature/home/CatArticlesHome.kt` and `feature/bookmarks/src/main/kotlin/com/revenuecat/articles/paywall/feature/bookmarks/BookmarksScreen.kt`.
- No exit offer identifier appears in the code. The SDK shows the exit offer by itself.

## Check it works

Start as a free reader (see [Testing tips](README.md#testing-tips)).

1. Tap an article with the **Premium** pill and lock. Your paywall opens.
2. Close it with its close button. The exit offer paywall appears.
3. Close the exit offer too. You stay on Home and the article does not open.
4. Tap the premium article again, close the first paywall, and buy from the exit offer. In the Test Store dialog, tap **Test valid purchase**.
5. The dialog closes and the article opens. Back on Home, the quota banner is gone and the **Premium** pills no longer show a lock.

Exit offers only work with `PaywallDialog` and `PaywallActivity`. The embedded `Paywall` on the slide-to-unlock screen (chapter 6) and Flows served at Checkpoints (chapter 8) never show them.
