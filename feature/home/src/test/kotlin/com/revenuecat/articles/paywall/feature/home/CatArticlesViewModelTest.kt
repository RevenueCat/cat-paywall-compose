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
import com.revenuecat.articles.paywall.core.navigation.CatArticlesNavigator
import com.revenuecat.articles.paywall.core.navigation.CatArticlesScreen
import com.revenuecat.articles.paywall.coredata.repository.BookmarksRepository
import com.revenuecat.articles.paywall.coredata.repository.PaywallsRepository
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.EntitlementInfo
import com.skydoves.sandwich.ApiResponse
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
  private val bookmarksRepository = FakeBookmarksRepository()
  private val customerInfoBeforePurchase: CustomerInfo = mockk()
  private val customerInfoAfterPurchase: CustomerInfo = mockk()

  /** Every checkpoint callback, in call order. */
  private val checkpointCallbacks = mutableListOf<(CustomerInfo) -> Unit>()

  @Before
  fun setup() {
    Dispatchers.setMain(testDispatcher)
    every {
      mockPaywallsRepository.checkpoint(any(), any(), capture(checkpointCallbacks))
    } just Runs
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun createViewModel() = CatArticlesViewModel(
    repository = mockk(relaxed = true),
    bookmarksRepository = bookmarksRepository,
    paywallsRepository = mockPaywallsRepository,
    readingTrackerRepository = mockk(relaxed = true),
  )

  private fun customerInfo(premium: EntitlementInfo?): CustomerInfo = mockk {
    every { entitlements["premium"] } returns premium
  }

  private fun premiumEntitlement(active: Boolean): EntitlementInfo = mockk {
    every { isActive } returns active
  }

  private val article = MockUtils.mockArticle
  private val home = CatArticlesScreen.CatHome
  private val articleScreen = CatArticlesScreen.CatArticle(article)

  private val freeReader get() = customerInfo(premium = null)
  private val subscriber get() = customerInfo(premiumEntitlement(active = true))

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
  fun `openArticle sends daily_limit_reached as given`() {
    val viewModel = createViewModel()

    viewModel.openArticle(MockUtils.mockArticle, dailyLimitReached = true)
    viewModel.openArticle(MockUtils.mockArticle, dailyLimitReached = false)

    verify(exactly = 1) {
      mockPaywallsRepository.checkpoint(
        "article_opened",
        mapOf("daily_limit_reached" to true),
        any(),
      )
    }
    verify(exactly = 1) {
      mockPaywallsRepository.checkpoint(
        "article_opened",
        mapOf("daily_limit_reached" to false),
        any(),
      )
    }
  }

  @Test
  fun `openArticle opens the article only once article_opened passes`() {
    val navigator = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(navigator)

    viewModel.openArticle(article, dailyLimitReached = false)
    assertEquals(listOf(home), navigator.backStack)

    checkpointCallbacks.single()(freeReader)

    assertEquals(listOf(home, articleScreen), navigator.backStack)
  }

  @Test
  fun `two taps that both pass open the article once`() {
    val navigator = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(navigator)

    viewModel.openArticle(article, dailyLimitReached = false)
    viewModel.openArticle(article, dailyLimitReached = false)
    checkpointCallbacks.forEach { it(subscriber) }

    assertEquals(listOf(home, articleScreen), navigator.backStack)
  }

  @Test
  fun `a pass that arrives while Home is gone opens nothing, then or on a later visit`() {
    val navigatorBeforeLeaving = FakeNavigator()
    val navigatorAfterReturning = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(navigatorBeforeLeaving)

    viewModel.openArticle(article, dailyLimitReached = false)
    viewModel.detachNavigator(navigatorBeforeLeaving)
    checkpointCallbacks.single()(freeReader)
    viewModel.attachNavigator(navigatorAfterReturning)

    assertEquals(listOf(home), navigatorBeforeLeaving.backStack)
    assertEquals(listOf(home), navigatorAfterReturning.backStack)
  }

  @Test
  fun `a pass while Home transitions out to another screen opens nothing`() {
    val navigator = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(navigator)

    viewModel.openArticle(article, dailyLimitReached = false)
    // Home is still composed, and attached, during its exit transition.
    navigator.navigate(CatArticlesScreen.Account)
    checkpointCallbacks.single()(freeReader)

    assertEquals(listOf(home, CatArticlesScreen.Account), navigator.backStack)
  }

  @Test
  fun `a pass after Home is recreated opens through the new screen`() {
    val oldNavigator = FakeNavigator()
    val newNavigator = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(oldNavigator)

    viewModel.openArticle(article, dailyLimitReached = false)
    // A rotation disposes the old screen and composes a new one while the Flow is on screen.
    viewModel.detachNavigator(oldNavigator)
    viewModel.attachNavigator(newNavigator)
    checkpointCallbacks.single()(freeReader)

    assertEquals(listOf(home), oldNavigator.backStack)
    assertEquals(listOf(home, articleScreen), newNavigator.backStack)
  }

  @Test
  fun `a late detach from the old screen keeps the new screen attached`() {
    val oldNavigator = FakeNavigator()
    val newNavigator = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(oldNavigator)

    viewModel.openArticle(article, dailyLimitReached = false)
    viewModel.attachNavigator(newNavigator)
    viewModel.detachNavigator(oldNavigator)
    checkpointCallbacks.single()(freeReader)

    assertEquals(listOf(home, articleScreen), newNavigator.backStack)
  }

  @Test
  fun `Home still opens articles after coming back without being recomposed`() {
    val otherArticle = MockUtils.mockArticle.copy(title = "Other")
    val navigator = FakeNavigator()
    val viewModel = createViewModel()
    viewModel.attachNavigator(navigator)

    viewModel.openArticle(article, dailyLimitReached = false)
    checkpointCallbacks.last()(freeReader)
    // Back pressed during the forward transition: Home was never disposed, so never re-attached.
    navigator.navigateUp()
    viewModel.openArticle(otherArticle, dailyLimitReached = false)
    checkpointCallbacks.last()(freeReader)

    assertEquals(
      listOf(home, CatArticlesScreen.CatArticle(otherArticle)),
      navigator.backStack,
    )
  }

  @Test
  fun `a passed article_opened re-reads the customer info Home keeps showing`() = runTest(
    testDispatcher,
  ) {
    every { mockPaywallsRepository.fetchCustomerInfo() } returnsMany listOf(
      flowOf(ApiResponse.Success(customerInfoBeforePurchase)),
      flowOf(ApiResponse.Success(customerInfoAfterPurchase)),
    )
    val viewModel = createViewModel()
    viewModel.attachNavigator(FakeNavigator())

    viewModel.customerInfo.test {
      assertNull(awaitItem())
      assertSame(customerInfoBeforePurchase, awaitItem())

      viewModel.openArticle(article, dailyLimitReached = true)
      checkpointCallbacks.single()(subscriber)

      assertSame(customerInfoAfterPurchase, awaitItem())
    }
  }

  // ========== bookmark_tapped ==========

  @Test
  fun `setBookmarked fires bookmark_tapped and bookmarks once it passes with premium active`() =
    runTest(testDispatcher) {
      val viewModel = createViewModel()

      viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
      runCurrent()
      verify(exactly = 1) {
        mockPaywallsRepository.checkpoint("bookmark_tapped", emptyMap(), any())
      }
      assertEquals(emptySet<String>(), bookmarksRepository.titles.value)

      checkpointCallbacks.single()(subscriber)
      runCurrent()

      assertEquals(setOf("Cats"), bookmarksRepository.titles.value)
    }

  @Test
  fun `setBookmarked does nothing when bookmark_tapped passes without premium`() = runTest(
    testDispatcher,
  ) {
    val viewModel = createViewModel()

    viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
    checkpointCallbacks.single()(freeReader)
    runCurrent()

    assertEquals(emptySet<String>(), bookmarksRepository.titles.value)
  }

  @Test
  fun `setBookmarked does nothing when bookmark_tapped passes with premium expired`() = runTest(
    testDispatcher,
  ) {
    val viewModel = createViewModel()

    viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
    checkpointCallbacks.single()(customerInfo(premiumEntitlement(active = false)))
    runCurrent()

    assertEquals(emptySet<String>(), bookmarksRepository.titles.value)
  }

  @Test
  fun `two taps from the same state that both pass leave the bookmark as tapped`() = runTest(
    testDispatcher,
  ) {
    val viewModel = createViewModel()

    // Both taps see the article unbookmarked, so both ask for it to be bookmarked.
    viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
    viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
    checkpointCallbacks.forEach { it(subscriber) }
    runCurrent()

    assertEquals(setOf("Cats"), bookmarksRepository.titles.value)
  }

  @Test
  fun `a passed bookmark_tapped re-reads the customer info`() = runTest(testDispatcher) {
    every { mockPaywallsRepository.fetchCustomerInfo() } returnsMany listOf(
      flowOf(ApiResponse.Success(customerInfoBeforePurchase)),
      flowOf(ApiResponse.Success(customerInfoAfterPurchase)),
    )
    val viewModel = createViewModel()

    viewModel.customerInfo.test {
      assertNull(awaitItem())
      assertSame(customerInfoBeforePurchase, awaitItem())

      viewModel.setBookmarked("Cats", bookmarked = true, entitlementIdentifier = "premium")
      checkpointCallbacks.single()(subscriber)

      assertSame(customerInfoAfterPurchase, awaitItem())
    }
  }

  private class FakeNavigator : CatArticlesNavigator {
    val backStack = mutableListOf<CatArticlesScreen>(CatArticlesScreen.CatHome)

    override val currentScreen get() = backStack.lastOrNull()

    override fun navigate(screen: CatArticlesScreen) {
      backStack += screen
    }

    override fun navigateUp(): Boolean = backStack.size > 1 && backStack.removeLastOrNull() != null
  }

  private class FakeBookmarksRepository : BookmarksRepository {
    val titles = MutableStateFlow(emptySet<String>())

    override val bookmarkedArticleTitles = titles

    override suspend fun setBookmarked(articleTitle: String, bookmarked: Boolean) {
      titles.update { if (bookmarked) it + articleTitle else it - articleTitle }
    }
  }
}
