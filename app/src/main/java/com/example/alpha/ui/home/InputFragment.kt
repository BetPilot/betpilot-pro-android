package com.example.alpha.ui.home

import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.alpha.R
import com.example.alpha.databinding.FragmentInputBinding
import com.example.alpha.helpers.*
import com.example.alpha.helpers.utils.toastOnLongPress
import com.example.alpha.helpers.utils.versionText
import com.example.alpha.managers.SessionManager
import com.example.alpha.managers.PreferenceManager
import com.example.alpha.ui.login.LoginActivity
import com.example.alpha.ui.login.RoomViewModel
import com.example.alpha.ui.login.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class InputFragment : Fragment() {


    private var _binding: FragmentInputBinding? = null

    private val binding get() = _binding!!

    private val inputViewModel: InputViewModel by activityViewModels()

    private val userViewModel: UserViewModel by activityViewModels()

    private val roomViewModel: RoomViewModel by activityViewModels()

    @Inject
    lateinit var prefs: SharedPreferences

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var prefsManager: PreferenceManager

    companion object {
        private const val TAG = "InputFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentInputBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        MLog.d(TAG, "onDestroyView() called")
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        MLog.d(TAG, "onResume() called")
        userViewModel.refreshLoggedInUser()
        super.onResume()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.tvMode.text = if (getIsBoss()) "Pilot" else "Passenger"
        binding.tvUser.text = "Welcome, ${getUserName()}"

        binding.apply {

            tvUser.toastOnLongPress(versionText)

            fab.setOnClickListener {
                inputViewModel.let { vm ->
                    val isAdmin = roomViewModel.roomResult.value?.success?.isAdmin == true

                    vm.setUrl("${etUrlsLayout.prefixText}${etUrls.input()}")
                    vm.setBookmarkStake(etBookmarkStake.input())
                    vm.setFancyStake(etFancyStake.input())
                    vm.setIsAdmin(isAdmin)
                    vm.apply {
                        setSiteUsername(etSiteUsername.input())
                        setSitePassword(etSitePassword.input())
                    }
                }
                navAction(R.id.home_to_webview)
            }

            fabLogout.setOnClickListener {
                clearPrefs()
//                sessionManager.removeCurrentSession()
                requireActivity().openScreen(LoginActivity::class.java)
                requireActivity().finish()
            }

            watchLiveData(roomViewModel.roomResult) {
                MLog.d(TAG, "watchLiveData() called with: roomResult = $it")
                val roomResult = it ?: return@watchLiveData

                if (roomResult.success != null) {
                    binding.apply {
                        etRoom.setText(roomResult.success.room)

                        etUrls.apply {
                            roomResult.success.sites.let { urls ->
                                setAdapter(
                                    ArrayAdapter(
                                        requireContext(),
                                        android.R.layout.simple_list_item_1,
                                        urls
                                    )
                                )
                                setText(urls[0], false)
                            }
                        }


                        tvMode.text =
                            if (roomResult.success.isAdmin) "Admin Mode" else "Worker Mode"

                    }
                }
                if (roomResult.error != null) {
                    showLToast(roomResult.error)
                }
            }

            watchLiveData(userViewModel.currentLoggedInUser) { currentLoggedInUser ->
                MLog.d(
                    TAG,
                    "watchLiveData() called with: currentLoggedInUser = $currentLoggedInUser"
                )
                currentLoggedInUser?.let { it ->
                    roomViewModel.getRoom(it.token)
                    tvUser.text = "Welcome, ${it.id}"
                }
            }

            if (devMode) {
                etUrls.setText("khatuexch.com")
                etSiteUsername.setText("D54321")
                etSitePassword.setText("Loky8080")
            }
        }
    }

}