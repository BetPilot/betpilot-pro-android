package com.example.betpilot.data

import javax.inject.Inject

/**
 * Class that requests authentication and user information from the remote data source and
 * maintains an in-memory cache of login status and user credentials information.
 */

class LoginRepository @Inject constructor(private val dataSource: LoginDataSource) {

    suspend fun login(username: String, password: String) = dataSource.login(username, password)
    suspend fun loginNew(username: String, password: String) = dataSource.loginNew(username, password)

}