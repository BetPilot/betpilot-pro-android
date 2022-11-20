package com.example.myapplication.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import android.util.Patterns
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Result

import com.example.myapplication.R
import com.example.myapplication.data.RoomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomViewModel @Inject constructor(private val roomRepository: RoomRepository) :
    ViewModel() {

    private val _roomResult = MutableLiveData<RoomResult>()
    val roomResult: LiveData<RoomResult> = _roomResult

    fun getRoom(token: String) {
        viewModelScope.launch {
            // can be launched in a separate asynchronous job
            val result = roomRepository.getRoom(token)

            if (result is Result.Success) {
                _roomResult.postValue(RoomResult(success = result.data.toRoomView()))
            } else {
                _roomResult.postValue(RoomResult(error = R.string.failure))
            }
        }

    }
}