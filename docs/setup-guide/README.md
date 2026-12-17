# Setup guide: Cat Articles for Jetpack Compose

This guide walks you through the RevenueCat dashboard and this project, one feature at a time. Follow the chapters in order. Each chapter ends with a check you can run in the app.

## What you will build

The Cat Articles demo for Android:

- 3 free articles per day for readers without a subscription.
- A `premium` entitlement that unlocks unlimited reading, premium-only articles and bookmarks.
- A paywall you design in the Paywall Editor and serve from the dashboard.
- An exit offer: a second paywall that appears when a reader closes the premium-article paywall without buying.
- A custom slide-to-unlock paywall screen that buys a package directly.
- RevenueCat's Customer Center for subscription management.
- Targeting by Checkpoint: the dashboard decides what happens when a free reader passes the daily limit or taps a bookmark.

## Prerequisites

- A RevenueCat account. You create the project in chapter 1.
- Android Studio and an emulator or device. See the repository [README](../../README.md) for the toolchain.
- For chapter 7 (Customer Center) and chapter 8 (Checkpoints): a Pro or Enterprise plan.
- For chapter 8: your project enrolled in the Targeting by Checkpoint beta.
- **Checkpoints run in every chapter.** In this sample, article taps on Home and bookmark taps always go through Targeting by Checkpoint. With no rules they pass straight through, so chapters 1 to 7 need no rule. The SDK still needs a valid API key and one successful configuration fetch first. Until then a tap shows an error dialog and nothing opens.
- No Google Play Console setup if you use the Test Store, which this guide recommends. Connecting Google Play is optional and covered only briefly.

## Chapters

| # | Chapter | What you set up |
| - | ------- | --------------- |
| 1 | [Project and API key](01-project-and-api-key.md) | The app in your project, and its public API key in `secrets.properties` |
| 2 | [Products and entitlement](02-products-and-entitlement.md) | A subscription product and the `premium` entitlement |
| 3 | [Offering](03-offering.md) | The default offering the app loads as `offerings.current` |
| 4 | [Paywall](04-paywall.md) | A paywall from the Paywall Editor, attached to the default offering |
| 5 | [Premium articles and exit offers](05-premium-articles-and-exit-offers.md) | The paywall for premium-only articles, and its exit offer |
| 6 | [Slide-to-unlock paywall](06-slide-to-unlock-paywall.md) | The custom paywall screen and the package it buys |
| 7 | [Customer Center](07-customer-center.md) | In-app subscription management |
| 8 | [Checkpoints](08-checkpoints.md) | Targeting rules for the daily limit and for bookmarks |

## How long it takes

About 30 minutes for chapters 1 to 7 with the Test Store, and about 15 more minutes for chapter 8. Using Google Play instead adds the Play Console and service credentials setup, which this guide links to but does not cover.

## Identifiers this app expects

| What | Value | Where in the code |
| ---- | ----- | ----------------- |
| Public API key | Your Test Store or Google Play key | `REVENUECAT_API_KEY` in `secrets.properties`, read as `BuildConfig.REVENUECAT_API_KEY` |
| Entitlement | `premium` | `entitlement_premium` in `core/designsystem/src/main/res/values/strings.xml` |
| Offering | The current offering. No offering identifier is hardcoded in the app. | `PaywallsRepositoryImpl.fetchOffering()` in `core/data/src/main/kotlin/com/revenuecat/articles/paywall/coredata/repository/PaywallsRepositoryImpl.kt` |
| Packages | Any. The slide-to-unlock screen buys the first package. | `CatCustomPaywalls` in `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/CatCustomPaywalls.kt` |
| Checkpoints | `article_opened`, `bookmark_tapped` | `Checkpoints` in `core/model/src/main/kotlin/com/revenuecat/articles/paywall/core/model/Checkpoints.kt` |
| Custom variable | `daily_limit_reached` (boolean) | `Checkpoints.DAILY_LIMIT_REACHED` in the same file |
| Application ID | `com.revenuecat.articles.paywall.compose` | `applicationId` in `app/build.gradle.kts` |

## Testing tips

- **Become a free reader again.** A Test Store purchase belongs to the RevenueCat customer that made it, while the daily read count and bookmarks live on the device. Pick the reset you need:
  - **Everything (purchases, read count, bookmarks):** clear the app's data with `adb shell pm clear com.revenuecat.articles.paywall.compose`, then run it again. The SDK then creates a new anonymous App User ID with no purchases. Prefer this to a reinstall: the app allows Android Auto Backup, which can restore the old data after a reinstall.
  - **Purchases only, from the app:** sign in on the Account screen with a test user ID before you buy. To reset, tap the **Log Out** icon: the SDK switches to a new anonymous App User ID. The **Log Out** icon only appears for signed-in readers, and signing in after an anonymous purchase merges that purchase into the signed-in user, so sign in first.
  - **Purchases only, from the dashboard:** delete the customer from their customer profile (**Customers**, then the **Manage** card). The SDK caches customer info for a few minutes, so wait before you relaunch the app.
- **The daily count** resets the next day. Only the full reset clears it sooner.
- **Dashboard changes** such as a newly published paywall or a rule you made live reach the app when the SDK refreshes. If you don't see a change, force-stop and relaunch the app.
- **Test Store keys only run in debuggable builds.** Run the `debug` build type.

## A note on dashboard labels

Labels in this guide follow the RevenueCat dashboard as of December 2026. Where the RevenueCat docs still use an older name, the chapter gives both.
