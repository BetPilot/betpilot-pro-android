package com.example.betpilot.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.betpilot.data.RoomRepository
import com.example.betpilot.data.uiMessage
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

            _roomResult.postValue(
                roomRepository.getRoom(token).fold(
                    {
                        RoomResult(it.toRoomUI())
                    },
                    {
                        RoomResult(error = it.uiMessage())
                    }
                )
            )

        }
    }
}