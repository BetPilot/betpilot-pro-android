package com.example.myapplication.helpers

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer

fun <T> LifecycleOwner.watchLiveData(liveData: LiveData<T>, observer: Observer<in T>) =
    liveData.observe(this, observer)