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
package com.revenuecat.articles.paywall.feature.article

import app.cash.turbine.test
import com.revenuecat.articles.paywall.coredata.repository.BookmarksRepository
import com.revenuecat.articles.paywall.coredata.repository.PaywallsRepository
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
import kotlinx.coroutines.flow.emptyFlow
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

/** The checkpoint name is written out on purpose: dashboard rules match it by name. */
@OptIn(ExperimentalCoroutinesApi::class)
class CatArticlesDetailViewModelTest {

  private val testDispatcher = StandardTestDispatcher()

  private val mockPaywallsRepository: PaywallsRepository = mockk()
  private val mockBookmarksRepository: BookmarksRepository = mockk(relaxed = true)
  private val onCheckpointPassed = slot<(CustomerInfo) -> Unit>()

  @Before
  fun setup() {
    Dispatchers.setMain(testDispatcher)
    every { mockPaywallsRepository.fetchOffering() } returns emptyFlow()
    every { mockPaywallsRepository.checkpoint(any(), any(), capture(onCheckpointPassed)) } just Runs
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun createViewModel() = CatArticlesDetailViewModel(
    repository = mockPaywallsRepository,
    bookmarksRepository = mockBookmarksRepository,
    readingTrackerRepository = mockk(relaxed = true),
  )

  private fun customerInfo(premium: EntitlementInfo?): CustomerInfo = mockk {
    every { entitlements["premium"] } returns premium
  }

  private fun premiumEntitlement(active: Boolean): EntitlementInfo = mockk {
    every { isActive } returns active
  }

  @Test
  fun `setBookmarked sets the tapped state once bookmark_tapped passes with premium`() =
    runTest(testDispatcher) {
      val viewModel = createViewModel()

      viewModel.setBookmarked("Cats", bookmarked = false, entitlementIdentifier = "premium")
      runCurrent()
      verify(exactly = 1) {
        mockPaywallsRepository.checkpoint("bookmark_tapped", emptyMap(), any())
      }
      coVerify(exactly = 0) { mockBookmarksRepository.setBookmarked(any(), any()) }

      onCheckpointPassed.captured(customerInfo(premiumEntitlement(active = true)))
      runCurrent()

      coVerify(exactly = 1) { mockBookmarksRepository.setBookmarked("Cats", false) }
    }

  @Test
  fun `setBookmarked does nothing when bookmark_tapped passes without premium`() = runTest(
    testDispatcher,
  ) {
    val viewModel = createViewModel()

    viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
    onCheckpointPassed.captured(customerInfo(premium = null))
    runCurrent()

    coVerify(exactly = 0) { mockBookmarksRepository.setBookmarked(any(), any()) }
  }

  @Test
  fun `a passed bookmark_tapped re-reads the customer info`() = runTest(testDispatcher) {
    val customerInfoBeforePurchase: CustomerInfo = mockk()
    val customerInfoAfterPurchase: CustomerInfo = mockk()
    every { mockPaywallsRepository.fetchCustomerInfo() } returnsMany listOf(
      flowOf(ApiResponse.Success(customerInfoBeforePurchase)),
      flowOf(ApiResponse.Success(customerInfoAfterPurchase)),
    )
    val viewModel = createViewModel()

    viewModel.customerInfo.test {
      assertNull(awaitItem())
      assertSame(customerInfoBeforePurchase, awaitItem())

      viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
      onCheckpointPassed.captured(customerInfo(premiumEntitlement(active = true)))

      assertSame(customerInfoAfterPurchase, awaitItem())
    }
  }
}
