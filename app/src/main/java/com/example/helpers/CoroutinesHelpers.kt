/*
 * Created by ishaan on 07/07/23, 2:26 pm
 * Copyright (c) 2023 . All rights reserved by Bally's Corporation.
 * Last modified 07/07/23, 2:26 pm
 */

package com.ballyscorp.onboardingsdk.internal.helpers

import kotlinx.coroutines.Dispatchers

/**
 * Why this class of helper variables.
 *
 * As per standard, Dispatchers should not be hardcoded,
 * this enhances test-driven development.
 *
 * @author ishaan.kumar@tothenew.com
 */

/**
 * Dispatcher to be used when operation needs to be done on IO Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val ioDispatcher = Dispatchers.IO


/**
 * Dispatcher to be used when operation needs to be done on Main Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val mainDispatcher = Dispatchers.Main


/**
 * Dispatcher to be used when operation needs to be done on Default Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val defaultDispatcher = Dispatchers.Default