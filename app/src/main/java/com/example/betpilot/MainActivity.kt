package com.example.betpilot

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.betpilot.databinding.ActivityMainBinding
import com.example.betpilot.helpers.*
import com.example.betpilot.helpers.helpers.AppLoggedInActivity
import com.example.betpilot.ui.login.LoginActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppLoggedInActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
        } else {
            // TODO: Inform user that that your app will not show notifications.
        }
    }

    private fun askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // FCM SDK (and your app) can post notifications.
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // TODO: display an educational UI explaining to the user the features that will be enabled
                //       by them granting the POST_NOTIFICATION permission. This UI should provide the user
                //       "OK" and "No thanks" buttons. If the user selects "OK," directly request the permission.
                //       If the user selects "No thanks," allow the user to continue without notifications.
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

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
        askNotificationPermission()
    }
}