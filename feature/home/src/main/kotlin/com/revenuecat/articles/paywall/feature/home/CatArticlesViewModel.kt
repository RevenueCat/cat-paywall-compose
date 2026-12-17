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

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revenuecat.articles.paywall.core.model.Article
import com.revenuecat.articles.paywall.core.model.Checkpoints
import com.revenuecat.articles.paywall.core.model.isDailyLimitReached
import com.revenuecat.articles.paywall.coredata.repository.ArticlesRepository
import com.revenuecat.articles.paywall.coredata.repository.BookmarksRepository
import com.revenuecat.articles.paywall.coredata.repository.PaywallsRepository
import com.revenuecat.articles.paywall.coredata.repository.ReadingTrackerRepository
import com.revenuecat.purchases.CustomerInfo
import com.skydoves.sandwich.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatArticlesViewModel @Inject constructor(
  repository: ArticlesRepository,
  private val bookmarksRepository: BookmarksRepository,
  private val paywallsRepository: PaywallsRepository,
  private val readingTrackerRepository: ReadingTrackerRepository,
) : ViewModel() {

  val uiState: StateFlow<HomeUiState> = repository.fetchArticles()
    .mapLatest { response ->
      response.fold(
        onSuccess = { HomeUiState.Success(it) },
        onFailure = { HomeUiState.Error(it) },
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = HomeUiState.Loading,
    )

  val bookmarkedTitles: StateFlow<Set<String>> = bookmarksRepository.bookmarkedArticleTitles
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptySet(),
    )

  private val customerInfoRequests = MutableStateFlow(0)

  val customerInfo: StateFlow<CustomerInfo?> = customerInfoRequests
    .flatMapLatest { paywallsRepository.fetchCustomerInfo() }
    .map { it.fold(onSuccess = { c -> c }, onFailure = { null }) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = null,
    )

  val todayReadCount: StateFlow<Int> = readingTrackerRepository.todayReadCount
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = 0,
    )

  // Held here, not in the screen: the checkpoint callback can arrive after a configuration change.
  private val articlesToOpenChannel = Channel<Article>(Channel.BUFFERED)

  /** Articles to open, each emitted once its `article_opened` checkpoint passes. */
  val articlesToOpen: Flow<Article> = articlesToOpenChannel.receiveAsFlow()

  fun openArticle(article: Article) {
    viewModelScope.launch {
      val todayReadCount = readingTrackerRepository.todayReadCount.first()
      paywallsRepository.checkpoint(
        identifier = Checkpoints.ARTICLE_OPENED,
        customVariables = mapOf(
          Checkpoints.DAILY_LIMIT_REACHED to isDailyLimitReached(todayReadCount),
        ),
      ) {
        // A purchase in the Flow changes the entitlement this screen shows.
        refreshCustomerInfo()
        articlesToOpenChannel.trySend(article)
      }
    }
  }

  fun toggleBookmark(articleTitle: String, entitlementIdentifier: String) {
    paywallsRepository.checkpoint(Checkpoints.BOOKMARK_TAPPED) { customerInfo ->
      // A purchase in the Flow changes the entitlement this screen shows.
      refreshCustomerInfo()
      // Bookmarks stay premium-only even when the dashboard serves a soft paywall or no Flow.
      if (customerInfo.entitlements[entitlementIdentifier]?.isActive == true) {
        viewModelScope.launch { bookmarksRepository.toggleBookmark(articleTitle) }
      }
    }
  }

  /** Re-reads [customerInfo], which is otherwise read only once per subscription. */
  fun refreshCustomerInfo() {
    customerInfoRequests.update { it + 1 }
  }
}

@Stable
sealed interface HomeUiState {

  data object Loading : HomeUiState

  data class Success(val articles: List<Article>) : HomeUiState

  data class Error(val message: String?) : HomeUiState
}
