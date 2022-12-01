package com.example.alpha.ui.home

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.alpha.BuildConfig
import com.example.alpha.R
import com.example.alpha.databinding.FragmentInputBinding
import com.example.alpha.helpers.input
import com.example.alpha.helpers.navAction
import com.example.alpha.helpers.watchLiveData
import com.example.alpha.ui.login.RoomViewModel
import com.example.alpha.ui.login.UserViewModel
import com.example.alpha.ui.login.onLogout
import com.example.alpha.ui.login.removeLoggedInUserView
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class InputFragment : Fragment() {

    private var _binding: FragmentInputBinding? = null

    private val binding get() = _binding!!

    private val inputViewModel: InputViewModel by activityViewModels()

    private val userViewModel: UserViewModel by activityViewModels()

    private var arrayAdapter: ArrayAdapter<String>? = null

    private val roomViewModel: RoomViewModel by activityViewModels()

    @Inject
    lateinit var prefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputBinding.inflate(inflater, container, false)

        val mutableList: MutableList<String> = MutableList(0) { "" }

        binding.apply {
            switchIsAdmin.isChecked = BuildConfig.IS_ADMIN
            arrayAdapter = ArrayAdapter<String>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                mutableList
            )
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {
            fab.setOnClickListener {
                inputViewModel.let { vm ->
                    vm.setUrl(etUrls.input())
                    vm.setBookmarkStake(etBookmarkStake.input())
                    vm.setFancyStake(etFancyStake.input())
                    vm.setIsAdmin(switchIsAdmin.isChecked)
                }
                navAction(R.id.home_to_webview)
            }

            fabLogout.setOnClickListener {
                prefs.onLogout()
            }

            watchLiveData(roomViewModel.roomResult) {
                val roomResult = it ?: return@watchLiveData

                if (roomResult.success != null) {
                    binding.apply {
                        etRoom.setText(roomResult.success.room)
                        val sites = roomResult.success.sites.split(",")
                        // create an array adapter and pass the required parameter
                        // in our case pass the context, drop down layout , and array.

                        etUrls.setAdapter(arrayAdapter!!)

                        arrayAdapter!!.clear()

                        arrayAdapter!!.addAll(sites)

                        submit.isEnabled = true
                    }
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