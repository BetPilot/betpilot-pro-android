package com.example.betpilot

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.betpilot.databinding.ActivityMainBinding
import com.example.betpilot.helpers.*
import com.example.betpilot.helpers.enums.LogoutReason.SESSION_EXPIRED
import com.example.betpilot.helpers.helpers.AppLoggedInActivity
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.managers.SessionManager
import com.example.betpilot.ui.login.LoginActivity
import com.example.betpilot.ui.login.UserViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppLoggedInActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

//    private val userViewModel: UserViewModel by viewModels()

    private lateinit var binding: ActivityMainBinding

//    @Inject
//    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        watchLiveData(userViewModel.currentLoggedInUser) {
//            MLog.d(TAG, "watchLiveData() called with currentLoggedInUser: $it")
//            if (it == null) {
//                whenNoSessionFound()
//                return@watchLiveData
//            }
//        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        navView.setupWithNavController(navController)

    }

    private fun whenNoSessionFound() {
        MLog.d(TAG, "whenNoSessionFound() called")
//        openLoginScreen()
    }

    private fun openLoginScreen() {
        MLog.d(TAG, "openLoginScreen() called")
        openScreen(LoginActivity::class.java)
    }

    override fun onResume() {
        super.onResume()
//        if (isDebuggingEnabled() && !ALLOW_USB_DEBUGGING && userViewModel.currentLoggedInUser.value != null) {
//            showDeviceError("E4742") {
//                sessionManager.removeCurrentSession(SESSION_EXPIRED)
//            }
//        }
    }
}