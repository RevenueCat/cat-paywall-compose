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

interface CatArticlesNavigator {
  /** The screen on top of the back stack. */
  val currentScreen: NavKey?
  fun navigate(screen: CatArticlesScreen)
  fun navigateUp(): Boolean
}

class CatArticlesNavigatorImpl(private val backStack: NavBackStack<NavKey>) :
  CatArticlesNavigator {

  override val currentScreen: NavKey?
    get() = backStack.lastOrNull()

  override fun navigate(screen: CatArticlesScreen) {
    backStack.add(screen)
  }

  override fun navigateUp(): Boolean = if (backStack.size > 1) {
    backStack.removeLastOrNull() != null
  } else {
    false
  }
}
