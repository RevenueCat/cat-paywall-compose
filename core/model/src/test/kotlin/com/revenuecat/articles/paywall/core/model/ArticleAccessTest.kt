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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The daily limit is written out as 3 here on purpose, so the expectations do not move if the
 * production constant does.
 */
class ArticleAccessTest {

  private val freeArticle = MockUtils.mockArticle
  private val premiumArticle = MockUtils.mockArticle.copy(premium = true)

  // ========== Premium-only rule ==========

  @Test
  fun `non-entitled user tapping a premium article gets the premium paywall`() {
    assertTrue(requiresPremiumPaywall(premiumArticle, isEntitled = false))
  }

  @Test
  fun `entitled user tapping a premium article does not get the premium paywall`() {
    assertFalse(requiresPremiumPaywall(premiumArticle, isEntitled = true))
  }

  @Test
  fun `a free article never gets the premium paywall`() {
    assertFalse(requiresPremiumPaywall(freeArticle, isEntitled = false))
    assertFalse(requiresPremiumPaywall(freeArticle, isEntitled = true))
  }

  // ========== Daily limit ==========

  @Test
  fun `below the daily limit it is not reached`() {
    assertFalse(isDailyLimitReached(todayReadCount = 0))
    assertFalse(isDailyLimitReached(todayReadCount = 2))
  }

  @Test
  fun `at the daily limit it is reached`() {
    assertTrue(isDailyLimitReached(todayReadCount = 3))
  }

  @Test
  fun `above the daily limit it is reached`() {
    assertTrue(isDailyLimitReached(todayReadCount = 10))
  }

  @Test
  fun `a custom limit is honored`() {
    assertFalse(isDailyLimitReached(todayReadCount = 4, dailyFreeLimit = 5))
    assertTrue(isDailyLimitReached(todayReadCount = 5, dailyFreeLimit = 5))
  }
}
