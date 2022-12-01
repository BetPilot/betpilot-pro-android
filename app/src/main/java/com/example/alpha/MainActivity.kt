package com.example.alpha

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.alpha.databinding.ActivityMainBinding
import com.example.alpha.helpers.*
import com.example.alpha.ui.login.LoginActivity
import com.example.alpha.ui.login.UserViewModel
import com.example.alpha.ui.login.removeLoggedInUserView
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private val userViewModel: UserViewModel by viewModels()

    private lateinit var binding: ActivityMainBinding

    @Inject
    lateinit var prefs: SharedPreferences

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

    override fun onResume() {
        super.onResume()
        ls {
            delay(UsbDebugging.TIMER)
            if (isDebuggingEnabled() && !UsbDebugging.ALLOW && userViewModel.currentLoggedInUser.value != null) {
                showDeviceError("E4742") {
                    prefs.removeLoggedInUserView()
                }
            }
        }
    }
}