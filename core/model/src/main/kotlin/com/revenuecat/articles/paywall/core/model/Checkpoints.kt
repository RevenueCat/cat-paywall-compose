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

/**
 * Targeting by Checkpoint names. Targeting rules in the RevenueCat dashboard match them by name.
 */
object Checkpoints {

  /** A tap on an article in the home grid that the premium-only rule does not block. */
  const val ARTICLE_OPENED: String = "article_opened"

  /** A tap on a bookmark toggle. */
  const val BOOKMARK_TAPPED: String = "bookmark_tapped"

  /**
   * Boolean custom variable sent with [ARTICLE_OPENED]. A boolean because rules can compare a
   * number variable only for equality, so the app applies the quota itself.
   */
  const val DAILY_LIMIT_REACHED: String = "daily_limit_reached"
}
