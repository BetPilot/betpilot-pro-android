package com.example.betpilot.helpers.helpers

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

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

suspend fun <T> onIO(
    block: suspend CoroutineScope.() -> T,
): T = withContext(ioDispatcher, block)


/**
 * Dispatcher to be used when operation needs to be done on Main Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val mainDispatcher = Dispatchers.Main

suspend fun <T> onMain(
    block: suspend CoroutineScope.() -> T,
): T = withContext(mainDispatcher, block)

/**
 * Dispatcher to be used when operation needs to be done on Default Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val defaultDispatcher = Dispatchers.Default

val mainScope = MainScope()