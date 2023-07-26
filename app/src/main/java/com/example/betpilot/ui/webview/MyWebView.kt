package com.example.betpilot.ui.webview

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.webkit.WebView

internal class MyWebView(context: Context, attrs: AttributeSet) : WebView(context, attrs) {

    override fun onTouchEvent(event: MotionEvent): Boolean {
//        Log.e(TAG, "onTouchEvent() called with: event = [${event.toJson()}]")
        return super.onTouchEvent(event)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
//        Log.e(TAG, "dispatchTouchEvent() called with: ev = ${ev.toJson()}")
        return super.dispatchTouchEvent(ev)
    }

    companion object {
        private const val TAG = "MyWebView"
    }
}