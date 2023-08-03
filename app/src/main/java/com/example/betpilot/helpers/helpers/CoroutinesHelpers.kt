package com.example.betpilot.helpers.helpers

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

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


val createNewDispatcher
    get() = Executors.newSingleThreadExecutor().asCoroutineDispatcher()

suspend fun <T> withIO(
    block: suspend CoroutineScope.() -> T,
): T = withContext(ioDispatcher, block)

fun LifecycleOwner.onIO(
    block: suspend CoroutineScope.() -> Unit,
): Job {

    val traceBlock: suspend CoroutineScope.() -> Unit = object : suspend CoroutineScope.() -> Unit {
        override suspend fun invoke(p1: CoroutineScope) {
            traceCatching { block.invoke(p1) }
        }

    }
    return lifecycleScope.launch(
        ioDispatcher,
        block = traceBlock
    )
}


/**
 * Dispatcher to be used when operation needs to be done on Main Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val mainDispatcher = Dispatchers.Main

suspend fun <T> withMain(
    block: suspend CoroutineScope.() -> T,
): T = withContext(mainDispatcher, block)

/**
 * Dispatcher to be used when operation needs to be done on Default Dispatcher
 *
 * @author ishaan.kumar@tothenew.com
 */
val defaultDispatcher = Dispatchers.Default

val mainScope = MainScope()