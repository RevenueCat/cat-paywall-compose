# 1. Project and API key

## Goal

Create a RevenueCat project with an app for this sample, and put the app's public API key in `secrets.properties`.

## Choose a store

| | Test Store (recommended) | Google Play |
| - | ------------------------ | ----------- |
| Store setup | None. Every project comes with a Test Store. | Play Console app, subscription products and service credentials |
| Purchases | A RevenueCat dialog simulates the purchase. No real money. | Google Play Billing with license testers |
| Key prefix | `test_` | `goog_` |
| Builds | Debuggable builds only. The SDK crashes on purpose in a non-debuggable (`release`) build that uses a Test Store key. | Any build |

Never upload an app configured with a Test Store key to Google Play, including the testing tracks.

## Steps

### Create the project

1. Sign in to the [RevenueCat dashboard](https://app.revenuecat.com).
2. Open the project switcher in the top left corner and click **Create new project**. Give it a name, for example `Cat Articles`.

### Option A: Test Store

3. In the sidebar, open **Apps**.
4. Copy the Test Store API key. It starts with `test_`. On a project with no store apps yet, the key sits under **Get started with a Test Store**. Once the project has store apps, it moves to the **Test configuration** section below the app list.
   - If you see a **New test store** button instead of a key, click it first. A new project normally has a Test Store already.
   - The same key is also listed on the **API keys** page.

### Option B: Google Play

3. In the sidebar, open **Apps**, click **New app** (**New app configuration** on a project with no store apps yet), then choose **Google Play Store**.
4. Enter the **App name**, the **Google Play package name** and the service credentials JSON. See [Creating Play service credentials](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials).
5. In the sidebar, open **API keys**. Under **SDK API keys**, copy the key of your Google Play app. It starts with `goog_`.
6. Change `applicationId` in `app/build.gradle.kts` to the package name you entered.

### Put the key in the project

7. Create `secrets.properties` in the repository root, next to `secrets.defaults.properties`. It is gitignored.

   ```properties
   REVENUECAT_API_KEY=test_YOUR_TEST_STORE_KEY
   ```

   Use your `goog_` key instead for Google Play.
8. Sync Gradle and run the `app` configuration with the `debug` build type.

### Optional: keys for the tests

The instrumented Test Store tests in `core/data/src/androidTest` read a separate Test Store key from `local.properties` in the repository root:

```properties
revenuecat.test.api.key=test_YOUR_TEST_STORE_KEY
```

The instrumented purchase tests in `core/data/src/androidTest` also expect an offering with the identifier `test-offering`. The app itself never reads this key or that offering.

## Where this lives in the code

- `app/build.gradle.kts`: the Secrets Gradle Plugin block reads `secrets.properties` and falls back to `secrets.defaults.properties`, which holds a placeholder so the project builds without a key.
- `app/src/main/kotlin/com/revenuecat/articles/paywall/compose/CatArticlesApp.kt`: `PurchasesConfiguration.Builder(this, BuildConfig.REVENUECAT_API_KEY)` with `purchasesAreCompletedBy(PurchasesAreCompletedBy.REVENUECAT)`, and `Purchases.logLevel = LogLevel.DEBUG`.
- `core/data/build.gradle.kts`: `BuildConfig.REVENUECAT_TEST_API_KEY` from `revenuecat.test.api.key`, read only by the instrumented tests. `feature/paywalls/build.gradle.kts` defines the same field, and the unit tests only mention it in comments.

## Check it works

1. Run the app. The Home screen shows the article grid and the banner `0 / 3 free articles read today`. The articles load from a public gist, so they appear even without a key.
2. In Logcat, the RevenueCat debug log shows the SDK configuring. Check it for API key errors.
3. Tap a free article. It opens: with no Targeting rules, the `article_opened` Checkpoint passes straight through. If an error dialog appears and nothing opens, the SDK could not fetch its configuration. Check the API key and the network, then relaunch.

Until you finish chapter 3, the paywall screens show an error because the project has no offering yet. That is expected.
