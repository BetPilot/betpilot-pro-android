package com.example.myapplication.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myapplication.constant.FAIRBET7
import dagger.hilt.android.lifecycle.HiltViewModel

class HomeViewModel : ViewModel() {

    private val _url = MutableLiveData(FAIRBET7.WEBSITE_URL)
    val url: LiveData<String> = _url

    private val _fancyStake = MutableLiveData("0")
    val fancyStake: LiveData<String> = _fancyStake

    private val _bookMarkStake = MutableLiveData("0")
    val bookMarkStake: LiveData<String> = _bookMarkStake

    private val _isAdmin = MutableLiveData(false)
    val isAdmin: LiveData<Boolean> = _isAdmin

    fun setUrl(url:String){
        _url.postValue(url)
    }

    fun setBookmarkStake(stake:String){
        _bookMarkStake.postValue(stake)
    }

    fun setFancyStake(url:String){
        _fancyStake.postValue(url)
    }

    fun setIsAdmin(url: Boolean) {
        _isAdmin.postValue(url)
    }
}