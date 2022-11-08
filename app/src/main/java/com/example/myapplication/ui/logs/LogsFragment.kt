package com.example.myapplication.ui.logs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.myapplication.databinding.FragmentNotificationsBinding
import com.example.myapplication.helpers.Logger
import com.example.myapplication.helpers.toDate
import com.example.myapplication.helpers.TracerViewModel
import java.util.*

class LogsFragment : Fragment() {
    companion object{
        private const val TAG = "LogsFragment"
    }

    private var _binding: FragmentNotificationsBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!


    private val webViewViewModel: TracerViewModel by activityViewModels()

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        Logger.d(
            TAG,
            "onCreateView() called with: inflater = $inflater, container = $container, savedInstanceState = $savedInstanceState"
        )
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textLogs

        webViewViewModel.text.observe(viewLifecycleOwner){
            textView.text = it.generateDisplayText()
        }
        return root
    }

    override fun onDestroyView() {
        Logger.d(TAG, "onDestroyView() called")
        super.onDestroyView()
        _binding = null
    }



    private fun SortedMap<Long, String>.generateDisplayText(): String {
        Logger.d(TAG, "generateDisplayText() called")
        val result = StringBuilder()
        this.forEach {
            result.append("[${it.key.toDate()}] ")
            result.append(it.value)
            result.append("\n")
        }
        return result.toString()
    }

}

