package com.example.betpilot.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class InputViewModel : ViewModel() {

    private val _url = MutableLiveData<String>()
    val url: LiveData<String> = _url

    private val _fancyStake = MutableLiveData("0")
    val fancyStake: LiveData<String> = _fancyStake

    private val _bookMarkStake = MutableLiveData("0")
    val bookMarkStake: LiveData<String> = _bookMarkStake

    private val _isAdmin = MutableLiveData(false)
    val isAdmin: LiveData<Boolean> = _isAdmin

    private val _siteUsername = MutableLiveData<String>()
    val siteUsername: LiveData<String> = _siteUsername

    private val _sitePassword = MutableLiveData<String>()
    val sitePassword: LiveData<String> = _sitePassword


    fun setUrl(url: String) {
        _url.postValue(url)
    }

    fun setBookmarkStake(stake: String) {
        _bookMarkStake.postValue(stake)
    }

    fun setFancyStake(url: String) {
        _fancyStake.postValue(url)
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