package com.example.alpha.ui.home

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.alpha.R
import com.example.alpha.databinding.FragmentInputBinding
import com.example.alpha.helpers.input
import com.example.alpha.helpers.navAction
import com.example.alpha.helpers.showLToast
import com.example.alpha.helpers.watchLiveData
import com.example.alpha.managers.AppManager
import com.example.alpha.managers.PreferenceManager
import com.example.alpha.ui.login.RoomViewModel
import com.example.alpha.ui.login.UserViewModel
import com.example.alpha.ui.login.onLogout
import com.example.alpha.helpers.enums.LogoutReason.USER_REQUESTED
import com.example.alpha.helpers.utils.versionText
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

    @Inject lateinit var appManager: AppManager
    @Inject lateinit var prefsManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {

            tvUser.setOnLongClickListener {
                showLToast(versionText)
                true
            }

            fab.setOnClickListener {
                inputViewModel.let { vm ->
                    val isAdmin = roomViewModel.roomResult.value!!.success?.isAdmin == true

                    vm.setUrl(etUrls.input())
                    vm.setBookmarkStake(etBookmarkStake.input())
                    vm.setFancyStake(etFancyStake.input())
                    vm.setIsAdmin(isAdmin)
                }
                navAction(R.id.home_to_webview)
            }

            fabLogout.setOnClickListener {
                if (!prefsManager.isFirstTime()) {
                    showLToast("Session Expired")
                }
                prefs.onLogout()
                appManager.onLogout(USER_REQUESTED)
            }

            watchLiveData(roomViewModel.roomResult) {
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


                        tvMode.text = if(roomResult.success.isAdmin) "Admin Mode" else "Worker Mode"

                    }
                }
                if (roomResult.error != null) {
                    showLToast(roomResult.error)
                }
            }

            watchLiveData(userViewModel.currentLoggedInUser) { loggedInUserView ->
                loggedInUserView?.token?.let {
                    roomViewModel.getRoom(it)
                }

                loggedInUserView?.id?.let {
                    this.tvUser.text = "Welcome, $it"
                }
            }
        }
    }

}