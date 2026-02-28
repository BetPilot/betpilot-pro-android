package com.example.betpilot.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class InputViewModel : ViewModel() {

    private val _url = MutableLiveData<String>()
    val url: LiveData<String> = _url

    private val _isAdmin = MutableLiveData(false)

    private val _siteUsername = MutableLiveData<String>()

    private val _sitePassword = MutableLiveData<String>()

    fun setUrl(url: String) {
        _url.postValue(url)
    }

    fun setIsAdmin(url: Boolean) {
        _isAdmin.postValue(url)
    }

    fun setSiteUsername(url: String) {
        _siteUsername.postValue(url)
    }

    fun setSitePassword(url: String) {
        _sitePassword.postValue(url)
    }
}