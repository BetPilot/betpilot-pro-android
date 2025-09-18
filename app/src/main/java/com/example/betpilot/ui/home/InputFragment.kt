package com.example.betpilot.ui.home

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.betpilot.R
import com.example.betpilot.data.Config
import com.example.betpilot.data.LoginDataSource
import com.example.betpilot.databinding.FragmentInputBinding
import com.example.betpilot.helpers.MLog
import com.example.betpilot.helpers.clearPrefs
import com.example.betpilot.helpers.getIsBoss
import com.example.betpilot.helpers.getUserName
import com.example.betpilot.helpers.helpers.gone
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.showSToast
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.visible
import com.example.betpilot.helpers.helpers.viv
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.helpers.input
import com.example.betpilot.helpers.navAction
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.helpers.saveBookmarkStake
import com.example.betpilot.helpers.saveFancyStake
import com.example.betpilot.helpers.savePilot
import com.example.betpilot.helpers.saveRole
import com.example.betpilot.helpers.showLToast
import com.example.betpilot.helpers.utils.toastOnLongPress
import com.example.betpilot.helpers.utils.versionText
import com.example.betpilot.helpers.watchLiveData
import com.example.betpilot.managers.PreferenceManager
import com.example.betpilot.managers.SessionManager
import com.example.betpilot.state.PREF_APP_AUTO_INJECT
import com.example.betpilot.state.PREF_APP_OUR_PILOT
import com.example.betpilot.state.PREF_APP_OUR_PILOTS
import com.example.betpilot.state.PREF_APP_ROLE
import com.example.betpilot.state.PREF_APP_URL
import com.example.betpilot.state.PREF_FANCY_AMOUNT
import com.example.betpilot.state.PREF_MARKET_AMOUNT
import com.example.betpilot.state.PREF_WEBSITE
import com.example.betpilot.ui.login.LoginActivity
import com.example.betpilot.ui.login.RoomViewModel
import com.example.pro.ProActivity
import com.example.pro.khatu.clearPref
import com.example.pro.khatu.persist
import com.example.pro.khatu.value
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class InputFragment : Fragment() {


    private var _binding: FragmentInputBinding? = null

    private val binding get() = _binding!!

    private val inputViewModel: InputViewModel by activityViewModels()

//    private val userViewModel: UserViewModel by activityViewModels()

    private val roomViewModel: RoomViewModel by activityViewModels()

    @Inject
    lateinit var prefs: SharedPreferences

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var prefsManager: PreferenceManager

    @Inject
    lateinit var loginDataSource: LoginDataSource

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

//        ensureAppToken()

        fetchAppConfig()
//        userViewModel.refreshLoggedInUser()
        super.onResume()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.tvMode.text = if (getIsBoss()) "Pilot" else "Passenger"
        binding.tvUser.text = "Welcome, ${getUserName()}"

        binding.apply {

            inputLayout.gone()

            tvUser.toastOnLongPress(versionText)

            fab.setOnClickListener {
                inputViewModel.let { vm ->
                    val isAdmin = roomViewModel.roomResult.value?.success?.isAdmin == true

                    vm.setUrl("${etUrlsLayout.prefixText}${etUrls.input()}")
                    etUrls.input().persist(key = PREF_APP_URL)
                    vm.setBookmarkStake(etBookmarkStake.input())
                    vm.setFancyStake(etFancyStake.input())
                    vm.setIsAdmin(isAdmin)
                    vm.apply {
                        setSiteUsername(etSiteUsername.input())
                        setSitePassword(etSitePassword.input())
                    }
                }

                persistInput()
                navAction(R.id.home_to_webview)
            }

            fabLogout.setOnClickListener {
                clearPrefs()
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
                                PREF_APP_URL.value()?.takeIf { it.isNotBlank() }?.let {
                                    setText(it, false)
                                }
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

            loaderContainer.setOnClickListener {
                log("loaderContainer is clicked")
            }
        }

        binding.betpilotProButton.gone()
        binding.betpilotProButton.setOnClickListener {
            requireActivity().apply {

                persistInput()

                openScreen(ProActivity::class.java)
            }
        }
    }

    var fetchConfigJob: Job? = null
    override fun onPause() {
        super.onPause()
        fetchConfigJob?.cancel()
    }

    private fun fetchAppConfig() {


        fetchConfigJob = lifecycleScope.launch(ioDispatcher) {

            withMain { viv(R.id.loader_container)?.visible() }


            traceCatching {
                val response = loginDataSource.configNew()

                if (response?.status == 500) {


                    withMain { showSToast("Session Expired") }

                    clearPrefs()
                    requireActivity().openScreen(LoginActivity::class.java)
                    requireActivity().finish()

                    return@traceCatching
                }

                val data = response?.data

                onConfigFetched(data!!)
                withMain {
                    viv(R.id.loader_container)?.gone()
                    viv(R.id.input_layout)?.visible()
                }


            }.onFailure {
                it.printStackTrace()
                withMain {

                    showSToast("[E9751] Something went wrong")
//                    viv(R.id.loader_container)?.gone()
                    binding.inputLayout.gone()
                }
            }


        }
    }

    private fun persistInput() {

        binding.switchAutoInject.isChecked.persist(key = PREF_APP_AUTO_INJECT)

        saveBookmarkStake(binding.etBookmarkStake.input())
        saveFancyStake(binding.etFancyStake.input())

        binding.apply {
            val website = etUrlsLayout.prefixText.toString().plus(etUrls.input())

            website.persist(PREF_WEBSITE)
        }

        binding.etBookmarkStake.input().persist(PREF_MARKET_AMOUNT)
        binding.etFancyStake.input().persist(PREF_FANCY_AMOUNT)
    }

    private suspend fun onConfigFetched(data: Config) {

        withMain {


            data.apply {
                saveRole(role)
                role.persist(PREF_APP_ROLE)


                if (pilot == null) {
                    PREF_APP_OUR_PILOT.clearPref()
                } else {
                    savePilot(pilot)
                    pilot.persist(PREF_APP_OUR_PILOT)
                }

                if (pilots == null) {
                    PREF_APP_OUR_PILOTS.clearPref()
                } else {
                    pilots.persist(PREF_APP_OUR_PILOTS)
                }


                binding.apply {

                    val websiteList: List<Map<String, Any?>> =
                        Gson()
                            .fromJson(
                                Firebase.remoteConfig.getString("websites"),
                                object : TypeToken<List<Map<String, Any?>>>() {}.type
                            )

                    etUrls.apply {

                        val websiteUrlList =
                            websiteList.mapNotNull { it["url"] as? String }.toTypedArray()

                        setAdapter(
                            ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_list_item_1,
                                websiteUrlList
                            )
                        )

                        val urlWithAutoInject: Map<String, Boolean?> = websiteList.associate {
                            Pair(
                                it["url"] as String,
                                it["autoInject"] as? Boolean
                            )
                        }

                        doAfterTextChanged {
                            switchAutoInject.isChecked = urlWithAutoInject[it.toString()] ?: true
                        }



                        setText(websiteUrlList[0], false)

                        PREF_WEBSITE.value()?.let { setText(it.removePrefix("https://")) }


                    }



                    tvMode.text = if (isPilot) "Pilot" else "Passenger"

                    betpilotProButton.apply {
                        isEnabled = true
                        isClickable = true
                    }
                }


            }
        }
    }

}