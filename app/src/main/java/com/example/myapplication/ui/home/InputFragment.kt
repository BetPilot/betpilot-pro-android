package com.example.myapplication.ui.home

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentInputBinding
import com.example.myapplication.helpers.MLog
import com.example.myapplication.helpers.input
import com.example.myapplication.helpers.navAction
import com.example.myapplication.helpers.watchLiveData
import com.example.myapplication.ui.login.LoginActivity
import com.example.myapplication.ui.login.RoomViewModel
import com.example.myapplication.ui.login.UserViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InputFragment : Fragment() {

    private var _binding: FragmentInputBinding? = null

    private val binding get() = _binding!!

    private val inputViewModel: InputViewModel by activityViewModels()

    private val userViewModel: UserViewModel by activityViewModels()

    private val roomViewModel: RoomViewModel by activityViewModels()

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
            submit.setOnClickListener {
                inputViewModel.let { vm->
                    vm.setUrl(etUrl.input())
                    vm.setBookmarkStake(etBookmarkStake.input())
                    vm.setFancyStake(etFancyStake.input())
                    vm.setIsAdmin(!switchIsAdmin.isChecked)
                }
                navAction(R.id.home_to_webview)
            }

            watchLiveData(roomViewModel.roomResult){
                val roomResult = it ?: return@watchLiveData

                if (roomResult.success != null) {
                    binding.etRoom.setText(roomResult.success.room)
                }
            }

            watchLiveData(userViewModel.currentLoggedInUser) {
                val token = it?.token ?: return@watchLiveData
                roomViewModel.getRoom(token)
            }
        }
    }

}