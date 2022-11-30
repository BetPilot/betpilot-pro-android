package com.example.myapplication.helpers

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun <T> LifecycleOwner.watchLiveData(liveData: LiveData<T>, observer: Observer<in T>) =
    liveData.observe(this, observer)

fun LifecycleOwner.ls(block: suspend CoroutineScope.() -> Unit) =
    lifecycleScope.launch {
        block.invoke(this)
    }