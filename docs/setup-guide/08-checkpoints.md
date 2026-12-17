# 8. Checkpoints

## Goal

Let the dashboard decide what happens at two moments in the app, with Targeting by Checkpoint:

- A free reader who has used today's 3 free articles taps another article: show a hard paywall.
- A free reader taps a bookmark: show the same hard paywall.

Readers with `premium` pass straight through both.

## Before you start

- Your project is enrolled in the Targeting by Checkpoint beta, on a Pro or Enterprise plan. When it is, the sidebar shows **Flows and Paywalls** where it used to show **Paywalls**, and the paywall editor lists offerings that already have a paywall under **Paywall attached**. If you still see **Paywalls**, or the offering picker says "No Offering without a paywall available for selection", the project is not enrolled yet: ask your RevenueCat contact to enroll it.
- The app uses the RevenueCat Android SDK 11.10.0 or later. This sample uses `purchases = "11.10.1"` in `gradle/libs.versions.toml`.
- RevenueCat completes purchases, which Checkpoints require. The app sets `purchasesAreCompletedBy(PurchasesAreCompletedBy.REVENUECAT)`.
- You finished chapters 1 to 4: the `premium` entitlement, a default offering, and a published paywall.

## What the app sends

| Checkpoint | When the app calls it | Custom variables | What runs when the reader passes |
| ---------- | --------------------- | ---------------- | -------------------------------- |
| `article_opened` | Every article tap on Home, except a premium-only article the reader can't open yet. That one keeps the chapter 5 paywall, because Flows served at a Checkpoint never show exit offers. Called for subscribers too. | `daily_limit_reached`: `true` when today's read count is 3 or more | The article opens, if Home is still the current screen. |
| `bookmark_tapped` | Every bookmark tap, on a Home card and on the article screen. Called for every reader. | None | The bookmark is set to the state the reader tapped for, only if `premium` is active in the result's `CustomerInfo`. Bookmarks stay a premium feature even if a rule serves a soft paywall or no rule matches. |

The quota threshold of 3 stays in the app. Rules can compare a number variable only with "is" and "is not", so the app sends a boolean and the dashboard decides what to serve.

## Steps

### 1. Let the app register the Checkpoints

A Checkpoint appears in the dashboard the first time the SDK reaches it.

1. Run the app with your API key and a network connection.
2. As a free reader, tap a free article on Home, go back, and tap a bookmark icon. With no rules yet, the article opens and the bookmark tap does nothing.
3. `article_opened` and `bookmark_tapped` now exist in your project, and the **Checkpoints** picker of a new rule lists them.

### 2. Create the custom variable

Rules can only target custom variables that already exist in the project.

1. Open any paywall in the editor from **Flows and Paywalls**.
2. In the left sidebar, open **Screen logic** (the `</>` icon), select the **Variables** tab, and click **Create variable**. The docs call this tab **Paywall logic**.

   ![Screen logic, Variables tab](images/screen-logic-variables.png)

3. In **New custom variable**, set **Type** to **Boolean**, **Name** to `daily_limit_reached`, and **Default value** to `false`. Click **Create**.

   ![New custom variable dialog](images/new-custom-variable.png)

Custom variables belong to the whole project, so you create this one only once.

### 3. Create the hard paywall Flow

Duplicate the paywall instead of changing it. The original stays the offering's default Flow, which the premium-article paywall (chapter 5) and the slide-to-unlock screen (chapter 6) use. Only the Checkpoint rules serve the copy.

1. In **Flows and Paywalls**, find the paywall your default offering uses. Several paywalls can share a name, so check the offering each row shows.
2. Open its three-dot menu and choose **Duplicate to this project**. Name the copy, for example `cat_article_hard_paywalls`, leave **Duplicate offering** unchecked, and click **Duplicate paywall**.
3. In the copy's editor, click an empty area of the paywall screen on the canvas. Clicking a text or a button selects that component instead, and the settings below don't appear.
4. The right panel shows **Paywall properties**. Under **Select an offering**, set **Identifier** to your default offering. It is listed under **Paywall attached**, because the original paywall already uses it. In a project with Checkpoints, the offering is set here, not in the left **Settings** panel.
5. Under **Gating access**, set **Type** to **Hard**. If an **Unlocked by** field appears, make sure `premium` is selected. With a single entitlement in the project, the field is hidden and the paywall is gated on it automatically.

   ![Gating access set to Hard](images/gating-access-hard.png)

6. Click **Publish**.

### 4. Rule for `article_opened`

1. In the sidebar, open **Targeting** and click **New rule**. The editor shows **Targeting rule setup** with three steps, **Checkpoints**, **Audience** and **Flow**, and draws the rule on the canvas. To rename the rule, click the pencil icon next to **New rule**.

   ![A new rule on the canvas](images/rule-start-canvas.png)

2. **Checkpoints**: choose `article_opened`.
3. **Audience**: open it and set **Audience source** to **Custom filters**. Add these two conditions in the same group, so both must match, then click **Apply**:
   - **Active entitlements** **does not contain** `premium`.
   - Click **Add condition**, pick `daily_limit_reached`, **is**, **True**.

   The step then lists both conditions:

   ![Audience step with both conditions](images/rule-audience-summary.png)

4. **Flow**: choose `cat_article_hard_paywalls`. The canvas previews it.

   ![Flow step with the hard paywall](images/rule-flow-make-live.png)

5. The editor keeps your work as a **Draft version**. Click **Make live**. If the Flow were still a draft, this would publish it too.

### 5. Rule for `bookmark_tapped`

1. In **Targeting**, click **New rule**.
2. **Checkpoints**: choose `bookmark_tapped`.
3. **Audience**: **Custom filters** with one condition, **Active entitlements** **does not contain** `premium`. Click **Apply**.
4. **Flow**: choose `cat_article_hard_paywalls`.
5. Click **Make live**.

**Targeting** now lists one live rule under each Checkpoint:

![Both rules live in Targeting](images/targeting-rules-live.png)

### Rule order

Rules at a Checkpoint run top to bottom, and the first match wins. Each Checkpoint has its own order. The two rules above sit on different Checkpoints, so they never compete. If you later add another rule at the same Checkpoint, such as an **All customers** catch-all, keep it below and give it the same **Active entitlements** condition, or subscribers will match it. To reorder, click **Order rules** for that Checkpoint, then **Save order**.

### With no rules

When no live rule matches, nothing is shown and the app continues right away:

- Free articles open past the quota at the tap. From the fourth article of the day, the article screen still shows "Daily limit reached" with a **Join Cat Articles** button instead of the text.
- Bookmark taps do nothing for free readers, because the app re-checks `premium` before it saves a bookmark.

If the SDK has never fetched the rules, for example on a first launch with no network, it shows an error dialog and the app does not continue.

## Where this lives in the code

- `core/model/src/main/kotlin/com/revenuecat/articles/paywall/core/model/Checkpoints.kt`: `Checkpoints.ARTICLE_OPENED = "article_opened"`, `Checkpoints.BOOKMARK_TAPPED = "bookmark_tapped"`, `Checkpoints.DAILY_LIMIT_REACHED = "daily_limit_reached"`.
- `core/model/src/main/kotlin/com/revenuecat/articles/paywall/core/model/ArticleAccess.kt`: `resolveHomeArticleRoute(article, isEntitled, todayReadCount)` picks the premium paywall or the `article_opened` Checkpoint, built from `requiresPremiumPaywall` and `isDailyLimitReached`, with `DAILY_FREE_ARTICLE_LIMIT = 3`.
- `core/data/src/main/kotlin/com/revenuecat/articles/paywall/coredata/repository/PaywallsRepositoryImpl.kt`: `checkpoint(identifier, customVariables, onPassed)` builds `CheckpointParams` and calls `Purchases.sharedInstance.checkpoint(...)`, opted in with `@OptIn(ExperimentalPreviewRevenueCatUIPurchasesAPI::class)`.
- `feature/home/src/main/kotlin/com/revenuecat/articles/paywall/feature/home/CatArticlesViewModel.kt`: `openArticle(article, dailyLimitReached)` and `setBookmarked(articleTitle, bookmarked, entitlementIdentifier)`. The callback can arrive after a configuration change, so the follow-up lives in the ViewModel.
- `feature/article/src/main/kotlin/com/revenuecat/articles/paywall/feature/article/CatArticlesDetailViewModel.kt`: `setBookmarked` on the article screen.
- Flows use the default presentation, a sheet over the current Activity. The app passes no custom paywall or error presenter.

## Check it works

Start as a free reader who has read nothing today: use the full reset in [Testing tips](README.md#testing-tips). Relaunch the app after you make the rules live.

1. From Home, read 3 free articles (no **Premium** pill). On the third one, a "You're on a roll!" sheet offers your packages: dismiss it without buying. The banner on Home switches to the daily limit message.
2. Tap a fourth free article. The hard paywall opens.
3. Close it with its close button or the back gesture. You stay on Home and the article does not open.
4. Tap the bookmark icon on any card. The same hard paywall opens. Close it. Nothing is bookmarked.
5. Tap the fourth article again and buy in the paywall: tap **Test valid purchase** in the Test Store dialog. The paywall closes and the article opens.
6. Become a free reader again with any reset from Testing tips, then tap a bookmark icon and buy. The paywall closes, the icon fills, and the article is listed on the **Bookmarks** screen.
7. In **Targeting**, open the `article_opened` rule's menu and choose **Make inactive**. Become a free reader again and relaunch the app. Tap free articles until you have read more than 3 today: every one opens, and from the fourth one the article screen shows the "Daily limit reached" block.

If nothing appears at a Checkpoint, check that the rule is live, that the identifiers match exactly, and read the SDK debug log in Logcat. It says why nothing was shown.
