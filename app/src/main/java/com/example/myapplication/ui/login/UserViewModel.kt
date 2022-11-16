package com.example.myapplication.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import android.util.Patterns
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.LoginRepository
import com.example.myapplication.data.Result

import com.example.myapplication.R
import com.example.myapplication.data.model.LoggedInUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(private val loginRepository: LoginRepository) :
    ViewModel() {

    private val _currentLoggedInUser = MutableLiveData<LoggedInUser>(null)
    val currentLoggedInUser: LiveData<LoggedInUser> = _currentLoggedInUser

    init {

    }

}