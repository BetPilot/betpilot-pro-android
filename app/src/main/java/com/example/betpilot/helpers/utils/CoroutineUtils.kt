package com.example.betpilot.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope

val ioDispatcher = Dispatchers.IO
val mainDispatcher = Dispatchers.Main
val defaultDispatcher = Dispatchers.Default

val mainScope = MainScope()