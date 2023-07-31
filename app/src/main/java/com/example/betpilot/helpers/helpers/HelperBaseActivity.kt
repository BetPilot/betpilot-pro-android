package com.example.betpilot.helpers.helpers

import android.content.Context
import android.os.Bundle
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.betpilot.state.PREF_APP_TOKEN
import com.example.betpilot.state.PREF_WEBSITE_TOKEN
import com.example.pro.khatu.value

open class HelperBaseActivity : AppCompatActivity() {
    override fun onCreateView(
        parent: View?,
        name: String,
        context: Context,
        attrs: AttributeSet,
    ): View? {
        log(
            "onCreateView() called with: parent = $parent, name = $name, context = $context, attrs = $attrs"
        )
        return super.onCreateView(parent, name, context, attrs)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        log("onPostCreate() called with: savedInstanceState = $savedInstanceState")
        super.onPostCreate(savedInstanceState)
    }

    override fun onStart() {
        log("onStart() called")
        super.onStart()
    }

    override fun onPause() {
        log("onPause() called")
        super.onPause()
    }

    override fun onResume() {
        log("onResume() called")
        super.onResume()
    }

    override fun onStop() {
        log("onStop() called")
        super.onStop()
    }

    override fun onDestroy() {
        log("onDestroy() called")
        super.onDestroy()
    }


}