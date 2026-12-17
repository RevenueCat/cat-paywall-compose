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
package com.revenuecat.articles.paywall.feature.home

import app.cash.turbine.test
import com.revenuecat.articles.paywall.core.model.MockUtils
import com.revenuecat.articles.paywall.coredata.repository.BookmarksRepository
import com.revenuecat.articles.paywall.coredata.repository.PaywallsRepository
import com.revenuecat.articles.paywall.coredata.repository.ReadingTrackerRepository
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.EntitlementInfo
import com.skydoves.sandwich.ApiResponse
import io.mockk.Runs
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

/**
 * Checkpoint and variable names are written out here on purpose: dashboard rules match them by
 * name, so a renamed constant must fail these tests.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CatArticlesViewModelTest {

  private val testDispatcher = StandardTestDispatcher()

  private val mockPaywallsRepository: PaywallsRepository = mockk()
  private val mockBookmarksRepository: BookmarksRepository = mockk(relaxed = true)
  private val mockReadingTrackerRepository: ReadingTrackerRepository = mockk(relaxed = true)
  private val customerInfoBeforePurchase: CustomerInfo = mockk()
  private val customerInfoAfterPurchase: CustomerInfo = mockk()
  private val onCheckpointPassed = slot<(CustomerInfo) -> Unit>()

  @Before
  fun setup() {
    Dispatchers.setMain(testDispatcher)
    every { mockPaywallsRepository.checkpoint(any(), any(), capture(onCheckpointPassed)) } just Runs
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun createViewModel() = CatArticlesViewModel(
    repository = mockk(relaxed = true),
    bookmarksRepository = mockBookmarksRepository,
    paywallsRepository = mockPaywallsRepository,
    readingTrackerRepository = mockReadingTrackerRepository,
  )

  private fun customerInfo(premium: EntitlementInfo?): CustomerInfo = mockk {
    every { entitlements["premium"] } returns premium
  }

  private fun premiumEntitlement(active: Boolean): EntitlementInfo = mockk {
    every { isActive } returns active
  }

  @Test
  fun `refreshCustomerInfo replaces the customer info read when the screen opened`() = runTest(
    testDispatcher,
  ) {
    // Given
    every { mockPaywallsRepository.fetchCustomerInfo() } returnsMany listOf(
      flowOf(ApiResponse.Success(customerInfoBeforePurchase)),
      flowOf(ApiResponse.Success(customerInfoAfterPurchase)),
    )
    val viewModel = createViewModel()

    viewModel.customerInfo.test {
      assertNull(awaitItem())
      assertSame(customerInfoBeforePurchase, awaitItem())

      // When
      viewModel.refreshCustomerInfo()

      // Then
      assertSame(customerInfoAfterPurchase, awaitItem())
    }
  }

  // ========== article_opened ==========

  @Test
  fun `openArticle at the daily limit sends daily_limit_reached true`() = runTest(testDispatcher) {
    every { mockReadingTrackerRepository.todayReadCount } returns flowOf(3)

    createViewModel().openArticle(MockUtils.mockArticle)
    runCurrent()

    verify(exactly = 1) {
      mockPaywallsRepository.checkpoint(
        "article_opened",
        mapOf("daily_limit_reached" to true),
        any(),
      )
    }
  }

  @Test
  fun `openArticle under the daily limit sends daily_limit_reached false`() = runTest(
    testDispatcher,
  ) {
    every { mockReadingTrackerRepository.todayReadCount } returns flowOf(2)

    createViewModel().openArticle(MockUtils.mockArticle)
    runCurrent()

    verify(exactly = 1) {
      mockPaywallsRepository.checkpoint(
        "article_opened",
        mapOf("daily_limit_reached" to false),
        any(),
      )
    }
  }

  @Test
  fun `openArticle opens the article only once article_opened passes`() = runTest(
    testDispatcher,
  ) {
    every { mockReadingTrackerRepository.todayReadCount } returns flowOf(3)
    val article = MockUtils.mockArticle
    val viewModel = createViewModel()

    viewModel.articlesToOpen.test {
      viewModel.openArticle(article)
      runCurrent()
      expectNoEvents()

      onCheckpointPassed.captured(customerInfo(premium = null))

      assertSame(article, awaitItem())
    }
  }

  // ========== bookmark_tapped ==========

  @Test
  fun `toggleBookmark fires bookmark_tapped and toggles once it passes with premium active`() =
    runTest(testDispatcher) {
      val viewModel = createViewModel()

      viewModel.toggleBookmark("Cats", entitlementIdentifier = "premium")
      runCurrent()
      verify(exactly = 1) {
        mockPaywallsRepository.checkpoint("bookmark_tapped", emptyMap(), any())
      }
      coVerify(exactly = 0) { mockBookmarksRepository.toggleBookmark(any()) }

      onCheckpointPassed.captured(customerInfo(premiumEntitlement(active = true)))
      runCurrent()

      coVerify(exactly = 1) { mockBookmarksRepository.toggleBookmark("Cats") }
    }

  @Test
  fun `toggleBookmark does nothing when bookmark_tapped passes without premium`() = runTest(
    testDispatcher,
  ) {
    val viewModel = createViewModel()

    viewModel.toggleBookmark("Cats", entitlementIdentifier = "premium")
    onCheckpointPassed.captured(customerInfo(premium = null))
    runCurrent()

    coVerify(exactly = 0) { mockBookmarksRepository.toggleBookmark(any()) }
  }

  @Test
  fun `toggleBookmark does nothing when bookmark_tapped passes with premium expired`() = runTest(
    testDispatcher,
  ) {
    val viewModel = createViewModel()

    viewModel.toggleBookmark("Cats", entitlementIdentifier = "premium")
    onCheckpointPassed.captured(customerInfo(premiumEntitlement(active = false)))
    runCurrent()

    coVerify(exactly = 0) { mockBookmarksRepository.toggleBookmark(any()) }
  }

  @Test
  fun `a passed checkpoint re-reads the customer info`() = runTest(testDispatcher) {
    every { mockPaywallsRepository.fetchCustomerInfo() } returnsMany listOf(
      flowOf(ApiResponse.Success(customerInfoBeforePurchase)),
      flowOf(ApiResponse.Success(customerInfoAfterPurchase)),
    )
    val viewModel = createViewModel()

    viewModel.customerInfo.test {
      assertNull(awaitItem())
      assertSame(customerInfoBeforePurchase, awaitItem())

      viewModel.toggleBookmark("Cats", entitlementIdentifier = "premium")
      onCheckpointPassed.captured(customerInfo(premiumEntitlement(active = true)))

      assertSame(customerInfoAfterPurchase, awaitItem())
    }
  }
}
