package com.example.myapplication.ui.webview

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.util.*

class WebviewViewModel : ViewModel() {
    companion object {
        private const val TAG = "WebviewViewModel"
    }

    private val _text = MutableLiveData<SortedMap<Long, String>>().apply {
        postValue(sortedMapOf(System.currentTimeMillis() to "Logs Started"))
    }
    val text = _text

    fun addLogs(text: String) {
        Log.d(TAG, "addLogs() called with: text = $text")
        _text.postValue(_text.value!!.apply { put(System.currentTimeMillis(), text) })
        Log.d(TAG, "addLogs: complete")
    }
}