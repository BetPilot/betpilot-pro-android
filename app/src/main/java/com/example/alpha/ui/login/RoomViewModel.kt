package com.example.alpha.ui.login

import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alpha.data.Result

import com.example.alpha.R
import com.example.alpha.data.RoomRepository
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

            when (val result = roomRepository.getRoom(token)) {
                is Result.Success -> {
                    _roomResult.postValue(RoomResult(success = result.data.toRoomView()))
                }
                is Result.Error -> {
                    _roomResult.postValue(RoomResult(error = result.exception.message))
                }
            }
        }
    }
}