/*
 * Copyright (c) 2025 RevenueCat, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.revenuecat.articles.paywall.core.model

/** How many free articles a user without the premium entitlement can open per day. */
const val DAILY_FREE_ARTICLE_LIMIT: Int = 3

/**
 * Whether tapping [article] must show the premium paywall instead of opening it. A premium article
 * never opens without the entitlement, and the daily free quota never gates it.
 */
fun requiresPremiumPaywall(article: Article, isEntitled: Boolean): Boolean =
  article.premium && !isEntitled

/** Whether [todayReadCount] has used up the daily free quota. */
fun isDailyLimitReached(
  todayReadCount: Int,
  dailyFreeLimit: Int = DAILY_FREE_ARTICLE_LIMIT,
): Boolean = todayReadCount >= dailyFreeLimit

/** Where tapping an article on the home grid leads. */
sealed interface HomeArticleRoute {

  /** The premium paywall with its exit offer, which a checkpoint Flow would not show. */
  data object PremiumPaywall : HomeArticleRoute

  /** The `article_opened` checkpoint; the dashboard rules decide what happens at the limit. */
  data class Checkpoint(val dailyLimitReached: Boolean) : HomeArticleRoute
}

/** Decides where tapping [article] on the home grid leads. The premium-only rule comes first. */
fun resolveHomeArticleRoute(
  article: Article,
  isEntitled: Boolean,
  todayReadCount: Int,
  dailyFreeLimit: Int = DAILY_FREE_ARTICLE_LIMIT,
): HomeArticleRoute = if (requiresPremiumPaywall(article, isEntitled)) {
  HomeArticleRoute.PremiumPaywall
} else {
  HomeArticleRoute.Checkpoint(isDailyLimitReached(todayReadCount, dailyFreeLimit))
}
