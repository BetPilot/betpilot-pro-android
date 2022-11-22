package com.example.myapplication.ui.home

import android.database.Observable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentInputBinding
import com.example.myapplication.helpers.input
import com.example.myapplication.helpers.navAction
import com.example.myapplication.helpers.watchLiveData
import com.example.myapplication.ui.login.RoomViewModel
import com.example.myapplication.ui.login.UserViewModel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class InputFragment : Fragment() {

    private var _binding: FragmentInputBinding? = null

    private val binding get() = _binding!!

    private val inputViewModel: InputViewModel by activityViewModels()

    private val userViewModel: UserViewModel by activityViewModels()

    private var arrayAdapter: ArrayAdapter<String>? = null

    private val roomViewModel: RoomViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputBinding.inflate(inflater, container, false)

        val mutableList: MutableList<String> = MutableList(0) { "" }

        binding.apply {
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
                    vm.setIsAdmin(!switchIsAdmin.isChecked)
                }
                navAction(R.id.home_to_webview)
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