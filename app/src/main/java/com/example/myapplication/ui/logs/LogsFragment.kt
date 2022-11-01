package com.example.myapplication.ui.logs

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.databinding.FragmentNotificationsBinding
import com.example.myapplication.ui.webview.WebviewViewModel
import java.text.SimpleDateFormat
import java.util.*

class LogsFragment : Fragment() {
    companion object{
        private const val TAG = "LogsFragment"
    }

    private var _binding: FragmentNotificationsBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!


    private val viewModel: WebviewViewModel by activityViewModels()

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        Log.d(
            TAG,
            "onCreateView() called with: inflater = $inflater, container = $container, savedInstanceState = $savedInstanceState"
        )
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textLogs

        viewModel?.text?.observe(viewLifecycleOwner){
            textView.text = it.generateDisplayText()
        }
        return root
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView() called")
        super.onDestroyView()
        _binding = null
    }



    private fun SortedMap<Long, String>.generateDisplayText(): String {
        Log.d(TAG, "generateDisplayText() called")
        val result = StringBuilder()
        this.forEach {
            result.append("[${it.key.toDate()}] ")
            result.append(it.value)
            result.append("\n")
        }
        return result.toString()
    }

    private fun Long.toDate() = SimpleDateFormat("dd MMM yy hh:mm:ss").format(Date().also { it.time = this })
}

