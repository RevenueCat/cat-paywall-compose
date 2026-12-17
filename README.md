![cover](https://github.com/user-attachments/assets/e909dca9-6a3f-47d6-8840-0f21bd89d7d8)

<p align="center">
  <a href="https://opensource.org/licenses/Apache-2.0"><img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-blue.svg"/></a>
  <a href="https://android-arsenal.com/api?level=24"><img alt="API" src="https://img.shields.io/badge/API-24%2B-brightgreen.svg?style=flat"/></a>
  <a href="https://github.com/revenuecat/cat-paywall-compose/actions/workflows/android.yml"><img alt="Build Status" src="https://github.com/revenuecat/cat-paywall-compose/actions/workflows/android.yml/badge.svg"/></a>
</p>

🐈 Cat Paywall Compose shows you how to build a paywall for Google Play's billing system using [RevenueCat's Android SDK](https://www.revenuecat.com/docs/getting-started/quickstart?utm_medium=organic&utm_source=github&utm_campaign=advocate) and Jetpack Compose.

The purpose of this repository is to demonstrate the following:

- In-app purchases (subscriptions) using Google Play Billing.
- Server-driven UI based paywall dialog with RevenueCat's paywall editor.
- Checking user entitlements.
- Targeting by Checkpoint: dashboard rules decide which paywall appears when a reader opens an article or taps a bookmark.
- Full UI implementation using Jetpack Compose, Navigation 3.
- Configuring structures with the Android architecture and Jetpack libraries such as Hilt and Jetpack Navigation.
- A multi-module project structure and using Baseline Profiles to enhance app performance.
- Automate in-app purchases, subscription flows with Test Store, and integrate into CI, GitHub Actions.

## 📷 Previews

<p align="center">
<img src="preview/1.gif" alt="drawing" width="270px" />
<img src="preview/3.png" alt="drawing" width="269px" />
<img src="preview/4.png" alt="drawing" width="269px" />
</p>

<a href="https://www.revenuecat.com/docs/getting-started/quickstart?utm_medium=organic&utm_source=github&utm_campaign=advocate">
<img src="https://github.com/user-attachments/assets/28d587ad-787a-4f67-9e33-2768a631c6e5" align="right" width="12%"/>
</a>

## 🐈 RevenueCat In-App Purchase SDK

Cat Paywall Compose is built using the [RevenueCat SDK for Android](https://www.revenuecat.com/docs/getting-started/installation/android?utm_medium=organic&utm_source=github&utm_campaign=advocate) to implement in-app subscriptions and a paywall system on top of Google Play Billing. [RevenueCat](https://www.revenuecat.com?utm_medium=organic&utm_source=github&utm_campaign=advocate) handles first-party purchases, manages customer data, supports A/B testing, and provides source-of-truth analytics across multiple platforms.

## ✍️ Technical Content

- [Turn Your App into Revenue: Building Paywalls in Android With Jetpack Compose](https://www.revenuecat.com/blog/engineering/build-paywalls-compose/): In-app subscriptions have become a popular way to monetize mobile applications that offer recurring value to users. In this article, you'll learn how to seamlessly implement in-app subscriptions and paywall features in Android using Jetpack Compose and the RevenueCat SDK.
- [How to monetize Android apps with ad-free subscriptions using RevenueCat](https://www.revenuecat.com/blog/engineering/ad-free-subscriptions-android/): Most apps monetize through ads using things like AdMob or Audience Network. To maximize your earnings with ads, you need to show as many of them as possible, which makes for a pretty lousy user experience.
- [Server-driven UI SDK on Android: how RevenueCat enables remote paywalls without app updates](https://www.revenuecat.com/blog/engineering/server-driven-android/): In this article, we’ll explore the concept of server-driven UI, with a focus on how RevenueCat’s Paywall Editor enables you to build and remotely update paywalls—without needing app updates—using RevenueCat’s Android SDK.
- [Simplify in-app purchase unit testing with RevenueCat’s Test Store](https://www.revenuecat.com/blog/engineering/testing-test-store/): In-app purchase testing has long been a pain point in Android development. Setting up Google Play sandbox environments, managing test accounts, waiting for purchase verification, dealing with cached state… the friction is real. Luckily, RevenueCat’s Test Store is a solution to this problem — offering instant testing without the complexity of real billing systems. But the real benefit of Test Store isn’t just its simplified setup, it’s how it enables true unit testing of purchase flows, with minimal infrastructure.

## 💻 [Codelab](https://revenuecat.github.io/)

1. [RevenueCat Google Play Integration](https://revenuecat.github.io/codelabs/google-play.html#0): In this codelab, you'll learn how to:

   - Properly configure products on Google Play.
   - Set up the RevenueCat dashboard and connect it to your Google Play products.
   - Understanding Product, Offering, Package, and Entitlement.
   - Create paywalls using the [Paywall Editor](https://www.revenuecat.com/docs/tools/paywalls/creating-paywalls#using-the-editor?utm_medium=organic&utm_source=github&utm_campaign=advocate).

2. [Android In-App Purchases & Paywalls](https://revenuecat.github.io/codelabs/android.html#0): In this codelab, you will:

   - Integrate the Android RevenueCat SDK into your project
   - Implement in-app purchases in your Android application
   - Learn how to distinguish between paying and non-paying users
   - Build a paywall screen, which is based on a server-driven UI approach

## 🛠 Tech Stack & Open Source Libraries
- Minimum SDK level 24.
- 100% [Jetpack Compose](https://developer.android.com/jetpack/compose) based + [Coroutines](https://github.com/Kotlin/kotlinx.coroutines) + [Flow](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/) for asynchronous.
- [RevenueCat SDK for Android](https://www.revenuecat.com/docs/getting-started/installation/android?utm_medium=organic&utm_source=github&utm_campaign=advocate): RevenueCat allows you to implement in-app subscriptions, dynamic paywalls, actionable analytics, and plug-and-play experimentation tools.
- Jetpack
  - Compose: Modern Android toolkits for building native UI.
  - ViewModel: UI related data holder and lifecycle-aware.
  - Navigation: For navigating screens and [Hilt Navigation Compose](https://developer.android.com/jetpack/compose/libraries#hilt) for injecting dependencies.
  - [Hilt](https://dagger.dev/hilt/): Dependency Injection.
- [Retrofit2 & OkHttp3](https://github.com/square/retrofit): Construct the REST APIs and paging network data.
- [Sandwich](https://github.com/skydoves/Sandwich): Construct a lightweight and modern response interface to handle network payload for Android.
- [Slide to Unlock](https://github.com/revenueCat/slide-to-unlock/): Fully customizable slide to unlock UI component for Jetpack Compose and KMP.
- [Baseline Profiles](https://medium.com/proandroiddev/improve-your-android-app-performance-with-baseline-profiles-297f388082e6): To improve app performance by including a list of classes and methods specifications in your APK that can be used by Android Runtime.

## 💻 How to Build The Project

1. Start by logging in into [Google Play Console](https://play.google.com/console) and create an in-app product or subscription like the image below:

![Image](preview/guide1.png)

In the sidebar, open the **Products** dropdown and select either **In-app products** or **Subscriptions**, depending on the type of in-app product you're creating. For more details, you can follow the [Google Play Product Setup](https://www.revenuecat.com/docs/getting-started/entitlements/android-products?utm_medium=organic&utm_source=github&utm_campaign=advocate) instructions.

2. [Set up your RevenueCat account](https://app.revenuecat.com/signup?utm_medium=organic&utm_source=github&utm_campaign=advocate) for managing the products, monetization, statistics, and more. All you need is an email address.

3. After creating your account on RevenueCat, configure a set of Google Play Store service credentials by following the instructions provided in the [Google Play Store service credentials guide](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials?utm_medium=organic&utm_source=github&utm_campaign=advocate). In order for RevenueCat's servers to communicate with Google on your behalf, you should complete the steps below:
   1. [Enable the Google Developer and Reporting API](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials#1-enable-the-google-developer-and-reporting-api?utm_medium=organic&utm_source=github&utm_campaign=advocate)
   2. [Create a Service Account](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials#2-create-a-service-account?utm_medium=organic&utm_source=github&utm_campaign=advocate)
   3. [Grant Financial Access to RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials#3-grant-financial-access-to-revenuecat?utm_medium=organic&utm_source=github&utm_campaign=advocate)
   4. [Enter the Credentials JSON in RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials#4-enter-the-credentials-json-in-revenuecat?utm_medium=organic&utm_source=github&utm_campaign=advocate)

Once your project is connected to a store, RevenueCat can automatically import products from it.

To do this, go to the **Products** tab in your project settings on the RevenueCat dashboard, click the **+ New** button, and select **Import Products**. A list of available store products will be displayed for import.

![Image](preview/guide2.png)

After importing your products, you'll see that the in-app purchase items have been successfully imported, as shown in the image below:

![Image](preview/guide3.png)

4. Next, you should create **[Offerings](https://www.revenuecat.com/docs/offerings/overview?utm_medium=organic&utm_source=github&utm_campaign=advocate)**. Offerings represent the set of products that are presented to users on your paywall. You can create a new offering following the [Creating an Offering](https://www.revenuecat.com/docs/offerings/overview#creating-an-offering?utm_medium=organic&utm_source=github&utm_campaign=advocate) guide. Once you've created a new offering, you'll see the result below:

![Image](preview/guide4.png)

5. Now you can create [Paywalls](https://www.revenuecat.com/docs/tools/paywalls?utm_medium=organic&utm_source=github&utm_campaign=advocate) within the RevenueCat dashboard. To do this, go to the **Paywalls** tab in your project settings on the RevenueCat dashboard, click the **+ New** button, then you'll see the template screen like the image below:

![Image](preview/guide5.png)

You can either choose one of the available templates or start from scratch. If you select a template, you’ll be taken to the Paywall Editor screen:

![Image](preview/guide6.png)

In the Paywall Editor, similar to working in Figma, you can design and modify the entire paywall UI. Once you've made your changes, click **Save Changes** and then **Publish Paywall**. The updated paywall design will automatically be delivered to all customers (Android & iOS) using a server-driven UI approach.

6. Lastly, you should get the RevenueCat API key from the dashboard. If you go to the **API Keys** tab in your project settings on the RevenueCat dashboard, you'll see the result below:

![Image](preview/guide7.png)

Click the **Show key** button and get the API key. Then, create a new file named `secrets.properties` on the root project folder, and fill in the line below with the API key:

![Image](preview/guide8.png)

You can copy-paste the line below:

```
REVENUECAT_API_KEY=<YOUR_API_KEY>
```

Also, make sure to update the [application ID](https://github.com/RevenueCat/cat-paywall-compose/blob/main/app/build.gradle.kts#L31) to match the one registered for your project on Google Play.

Now, build and run the project. You should see the paywall dialog appear in the details screen if you've followed the steps correctly.

> **Note:** Ensure your device is signed into Google Play, especially if you're running the project on an emulator.

## 🔒 Premium-only Articles

Articles come from a pinned revision of the [articles gist](https://gist.githubusercontent.com/skydoves/f3836488f8d4f1bf3e3c239759d92c0d/raw/1376ef30281e9c9c0322c88281ea09d572b892a4/articles.json). Articles marked with `"premium": true` are premium-only; articles without the key are free (`Article.premium` defaults to `false`).

Tapping an article on the home grid runs `resolveHomeArticleRoute` in `core/model`. A premium article without the `premium` entitlement shows the premium paywall; premium articles never open without the entitlement, and the daily free quota never gates them. Every other tap goes through the `article_opened` checkpoint (see Targeting by Checkpoint below).

The bookmarks list skips the checkpoint and applies only the premium-only rule, so a lapsed subscriber tapping a bookmarked premium article still gets the premium paywall. Premium articles show a "Premium" pill, with a lock while the user is not entitled.

The premium paywall is `PremiumPaywallDialog` in `feature/paywalls`, built on RevenueCatUI's `PaywallDialog`. When a purchase or restore activates the `premium` entitlement, the dialog closes and the tapped article opens. Closing it without purchasing keeps the user where they were.

## 🎁 Exit Offers

An exit offer is an alternative paywall that RevenueCat presents when a user dismisses a paywall without purchasing, for example with a discounted package. The premium paywall uses `PaywallDialog`, which shows the configured exit offer automatically before the final dismissal. The embedded `Paywall` composable (used by the slide-to-unlock paywall screen) does not support exit offers, and neither do Flows served at a checkpoint. See [Displaying Paywalls](https://www.revenuecat.com/docs/tools/paywalls/displaying-paywalls?utm_medium=organic&utm_source=github&utm_campaign=advocate).

Exit offers are configured entirely in the RevenueCat dashboard, no code change needed:

1. Create a second Offering with the packages for the exit offer, and create its own paywall.
2. In the Paywall Editor of the main paywall, open **Paywall settings** and choose the second Offering as the **Exit offer**.

See [Creating Paywalls](https://www.revenuecat.com/docs/tools/paywalls/creating-paywalls?utm_medium=organic&utm_source=github&utm_campaign=advocate) for details.

## 🎯 Targeting by Checkpoint

[Targeting by Checkpoint](https://www.revenuecat.com/docs/tools/targeting/checkpoints?utm_medium=organic&utm_source=github&utm_campaign=advocate) lets rules in the RevenueCat dashboard decide what a reader sees at named moments in the app, without an app update. The app fires two checkpoints:

- `article_opened`: tapping an article on the home grid, except a premium article the reader is not entitled to. It sends the boolean custom variable `daily_limit_reached`, true once 3 articles were read today. The article opens when the reader passes the checkpoint while the home grid is still on screen.
- `bookmark_tapped`: tapping a bookmark toggle on the home grid or the article screen. The bookmark changes to what the reader tapped for, and only if the `premium` entitlement is active when the reader passes, so bookmarks stay a premium feature even if a rule serves a soft paywall or no rule matches.

The quota stays in the app (`isDailyLimitReached` in `core/model`) because rules can compare a number variable only for equality, so they read the boolean instead.

Premium-only articles do not use a checkpoint: Flows served at a checkpoint never show exit offers, so those taps keep `PremiumPaywallDialog` and its exit offer.

Every tap that fires a checkpoint needs a real API key and one successful fetch of the SDK's configuration. With the default placeholder key, or on a first launch while offline, the SDK shows its configuration error and nothing opens or changes, subscribers included. After that fetch, with no rules the app presents nothing at either checkpoint: free articles open past the daily quota (the article screen still shows its daily-limit block), and bookmark taps do nothing for readers without `premium`.

The SDK call is `PaywallsRepository.checkpoint` in `core/data`, opted in with `@OptIn(ExperimentalPreviewRevenueCatUIPurchasesAPI::class)` (this app pins RevenueCat SDK 11.10.1). The names live in `Checkpoints` in `core/model`. For step-by-step dashboard setup, see the [Targeting by Checkpoint setup guide](docs/setup-guide/README.md).

## 🏛️ Architecture

This project follows [Google's official architecture guidance](https://developer.android.com/topic/architecture).

![Image](preview/arch1.png)

### UI Layer

The UI Layer consists of UI elements like buttons, menus, and tabs that users could interact with, and UI state holder, [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel), that holds app states and restores data when configurations change. 

UI layer = UI elements + ViewModels (UI State).

The pattern in which state flows downward and events flow upward is known as **unidirectional data flow (UDF)**. This architecture promotes a clear separation of concerns and predictable UI behavior through the following structure:

- The **ViewModel** serves as the source of truth for the UI state, transforming application data into a format suitable for rendering.
- **UI** elements observe this state and render the content accordingly.
- When a user interacts with the UI elements, events are sent upward to the ViewModel.
- The **ViewModel** processes these events, updates the state as needed, and the new state is emitted back to the UI.
- This cycle repeats for every event that results in a state change.

In the context of screen-level navigation or destinations, the ViewModel interacts with the data layer to fetch and transform data into UI state, while also incorporating the outcomes of user-driven events that affect that state.

### Data Layer

The data layer consists of repository classes, each responsible for managing a specific type of data in the app. A repository may interact with one or more data sources, and it's recommended to create a separate repository for each distinct data domain. 

In this project, the data layer primarily communicates with remote sources (network), including the RevenueCat backend—most interactions are handled by the SDK, allowing direct use within the repositories.

Repositories are responsible for:

- Exposing data to the rest of the app.
- Centralizing and coordinating data operations.
- Resolving conflicts when multiple data sources are involved.
- Abstracting the underlying data sources from higher layers.
- Containing business logic related to data management.

## 🤝 Contribution

Anyone can contribute and improve this project following the [Contributing Guideline](https://github.com/revenuecat/cat-paywall-compose/blob/main/CONTRIBUTING.md).

## 📄 Image Credits

All cat images used in this demo project are copyrighted and belong to [Unsplash](https://unsplash.com/).

## Find this repository useful? 😻

Support it by joining __[stargazers](https://github.com/revenuecat/cat-paywall-compose/stargazers)__ for this repository. :star: <br>
Also, __[follow the main contributor](https://github.com/skydoves)__ on GitHub for the next creations! 🤩

# License
```xml
Copyright (c) 2025 RevenueCat, Inc.

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
