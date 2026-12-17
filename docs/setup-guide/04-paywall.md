# 4. Paywall

## Goal

Design a paywall in the Paywall Editor, attach it to the default offering, and publish it. The app renders this paywall in two places: the premium-article paywall dialog (chapter 5) and the slide-to-unlock screen (chapter 6). It is never built in code.

## Steps

1. Open **Product catalog** > **Offerings** and open your default offering.
2. Select the **Paywall** tab. If your project has Targeting by Checkpoint, the tab is called **Flows and Paywalls**.
3. Click **Add Paywall** (**Add flow** with Checkpoints) and choose **Use a template**. **Create from scratch** also works.
4. Pick a template. The editor opens.
5. In the left sidebar, open **Settings** and check that **Offering** shows your default offering.
6. Make sure the paywall has a close button: a **Button** component with the **Close paywall** action. Most templates include one. The premium paywall needs it so the reader can close it and see the exit offer in chapter 5. On Android, the system back gesture also closes the paywall.
7. Edit the design as you like, then click **Publish**.

The docs call the editor's publish button **Publish Paywall** and its settings tab **Paywall settings**. The current dashboard labels them **Publish** (**Publish changes** once the paywall has been published) and **Settings**.

## Where this lives in the code

- `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/PremiumPaywallDialog.kt`: `PremiumPaywallDialog` shows the current offering's paywall with RevenueCatUI's `PaywallDialog`.
- `feature/paywalls/src/main/kotlin/com/revenuecat/articles/paywall/paywalls/CatCustomPaywalls.kt`: `CatCustomPaywalls` embeds the same paywall with the `Paywall` composable.

## Check it works

1. Relaunch the app.
2. Tap an article with the **Premium** pill. Your paywall opens instead of the default paywall.
3. Close it with its close button. You stay on Home.

Later design changes go live when you publish them, without an app update.
