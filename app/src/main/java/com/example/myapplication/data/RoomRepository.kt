package com.example.myapplication.data

import javax.inject.Inject

class RoomRepository @Inject constructor(private val dataSource: RoomDataSource) {

    suspend fun getRoom(token: String) = dataSource.getRoom(token)

}