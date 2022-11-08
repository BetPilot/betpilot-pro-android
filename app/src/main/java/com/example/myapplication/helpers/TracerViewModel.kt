package com.example.myapplication.helpers

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myapplication.helpers.webview.WebView.LOG_STRING
import java.util.*

class TracerViewModel : ViewModel() {
    companion object {
        private const val TAG = "TracerViewModel"
    }

    private val _text = MutableLiveData<SortedMap<Long, String>>().apply {
        postValue(sortedMapOf(System.currentTimeMillis() to "Logs Started"))
    }

    val text = _text

    fun addLogs(message: String) {
        Logger.d(TAG, "addLogs() called with: text = $message")
        _text.postValue(_text.value?.apply { put(System.currentTimeMillis(), message) })
    }

    fun addConsoleLogs(message: String?) {
        Logger.d(TAG, "addConsoleLogs() called with: message = $message")
        if (message?.contains(LOG_STRING) != true) return
        _text.postValue(_text.value?.apply { put(System.currentTimeMillis(), message) })
    }
}