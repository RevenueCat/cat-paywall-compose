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
package com.revenuecat.articles.paywall.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

/** Home opens a passed `article_opened` only while it is [CatArticlesNavigatorImpl.currentScreen]. */
class CatArticlesNavigatorImplTest {

  private val backStack = NavBackStack<NavKey>(CatArticlesScreen.CatHome)
  private val navigator = CatArticlesNavigatorImpl(backStack)

  @Test
  fun `the current screen is Home at the start`() {
    assertEquals(CatArticlesScreen.CatHome, navigator.currentScreen)
  }

  @Test
  fun `the current screen is the top of the back stack after navigating`() {
    navigator.navigate(CatArticlesScreen.Account)

    assertEquals(CatArticlesScreen.Account, navigator.currentScreen)
  }

  @Test
  fun `the current screen is Home again after navigating up`() {
    navigator.navigate(CatArticlesScreen.Bookmarks)
    navigator.navigateUp()

    assertEquals(CatArticlesScreen.CatHome, navigator.currentScreen)
  }
}
