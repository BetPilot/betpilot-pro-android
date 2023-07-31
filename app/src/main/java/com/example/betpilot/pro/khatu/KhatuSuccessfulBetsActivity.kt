package com.example.betpilot.pro.khatu

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.onIO
import com.example.betpilot.helpers.helpers.vir
import com.example.betpilot.helpers.helpers.withMain
import com.example.betpilot.khatu.khatuBetBook
import com.example.betpilot.models.KhatuCricketAdapterItem
import com.example.betpilot.models.api.Data
import com.example.betpilot.models.api.KhatuBetBookResponse
import com.example.pro.khatu.setText
import kotlinx.coroutines.isActive

class KhatuSuccessfulBetsActivity : HelperBaseActivity() {

    private val betBookAdapter = KhatuBetBookAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_successful_bets)


        vir(R.id.rv_successful_bets)?.adapter = betBookAdapter
    }

    override fun onResume() {
        super.onResume()

        onIO {
            if (isActive) {
                khatuBetBook.collect {
                    if (isActive) {
                        it?.let {
                            withMain {
                                setup(it)
                            }
                        }
                    }

                }
            }

        }

    }

    private fun setup(it: KhatuBetBookResponse) {

        val list = it.data ?: emptyList()
        betBookAdapter.setRVData(list)
    }
}

class KhatuBetBookAdapter : RecyclerView.Adapter<KhatuBetBookAdapter.ViewHolder>() {

    var data = listOf<Data>()

//    var clickListener: KhatuCricketAdapterClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // inflates the card_view_design view
        // that is used to hold list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_successful_bet, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return data.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]


        holder.apply {

            root.setBackgroundResource(if (item.is_back == "1") R.drawable.white_border_green_bg else R.drawable.white_border_red_bg)

            name.setText(item.selection_name)

            odds.setText(item.odds)

            stake.setText(item.stack.toString())

        }

//        holder.root.setOnClickListener { clickListener?.invoke(item) }
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setRVData(list: List<Data>) {
        data = list
        notifyDataSetChanged()
    }

//    fun setOnItemClickListener(block: KhatuCricketAdapterClickListener) {
//        clickListener = block
//    }


    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val root: View = itemView.findViewById(R.id.root)
        val name: TextView = itemView.findViewById(R.id.tv_team_name)
        val stake: TextView = itemView.findViewById(R.id.tv_stake)
        val odds: TextView = itemView.findViewById(R.id.tv_odds)

    }
}
