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
package com.revenuecat.articles.paywall.coredata.repository

import android.app.Activity
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offering
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseResult
import com.skydoves.sandwich.ApiResponse
import kotlinx.coroutines.flow.Flow

interface PaywallsRepository {

  fun fetchOffering(): Flow<ApiResponse<Offering>>

  fun fetchCustomerInfo(): Flow<ApiResponse<CustomerInfo?>>

  fun awaitPurchases(
    activity: Activity,
    availablePackage: Package,
  ): Flow<ApiResponse<PurchaseResult>>

  fun logIn(userId: String): Flow<ApiResponse<CustomerInfo>>

  fun logOut(): Flow<ApiResponse<CustomerInfo>>

  fun isAnonymous(): Boolean

  /**
   * Fires the Targeting by Checkpoint [identifier]; the dashboard rules decide whether a Flow is
   * presented. [onPassed] runs on the main thread with the latest customer info once the user
   * passes the checkpoint. It never runs when they back out of the Flow, when the checkpoint cannot
   * be served, or when another checkpoint Flow is already on screen. It can run after the screen
   * that fired the checkpoint is gone.
   */
  fun checkpoint(
    identifier: String,
    customVariables: Map<String, Boolean> = emptyMap(),
    onPassed: (CustomerInfo) -> Unit,
  )
}
