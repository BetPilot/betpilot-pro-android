package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.myapplication.databinding.ActivityMainBinding
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.openScreen
import com.example.myapplication.helpers.showLToast
import com.example.myapplication.helpers.watchLiveData
import com.example.myapplication.ui.login.LoginActivity
import com.example.myapplication.ui.login.UserViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private val userViewModel: UserViewModel by viewModels()

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        navView.setupWithNavController(navController)

        watchLiveData(userViewModel.currentLoggedInUser) {
            if (it == null) {
                openScreen(LoginActivity::class.java)
                return@watchLiveData
            }

            MLog.d(message = it.toString())
            MLog.d(message = it.token)
        }

    }
}