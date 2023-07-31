package com.example.pro.khatu

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.vit
import com.example.betpilot.models.MyAdapterItem

class MarketFancyAdapter : RecyclerView.Adapter<MarketFancyAdapter.ViewHolder>() {

    var data = listOf<MyAdapterItem>()

    var onItemClickListener: MarketFancyAdapterItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // inflates the card_view_design view
        // that is used to hold list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fancy, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return data.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]


        holder.apply {

            positiveButton.setOnClickListener { onItemClickListener?.invoke(item, true) }
            negativeButton.setOnClickListener { onItemClickListener?.invoke(item, false) }



            name.setText(item.name)

            negativeButton.apply {
                item.lay?.let { setText(it) }
            }


            positiveButton.apply {
                item.back?.let { setText(it) }
            }

            //FOR FANCY
            item.fancy?.let { fancy ->
                name.setText(fancy.name)

                positiveButton.setText(fancy.session_value_yes.toString())

                negativeButton.setText(fancy.session_value_no.toString())
            }


        }
    }

    fun setItemClickListener(block: MarketFancyAdapterItemClickListener) {
        onItemClickListener = block
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setRVData(list: List<MyAdapterItem>) {
        data = list
        notifyDataSetChanged()
    }


    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
//        val root: View = itemView.findViewById(R.id.root)
        val name: TextView = itemView.vit(R.id.tv_team_name)!!
        val positiveButton: TextView = itemView.vit(R.id.tv_team_back)!!
        val negativeButton: TextView = itemView.vit(R.id.tv_team_lay)!!
    }
}

typealias MarketFancyAdapterItemClickListener = (MyAdapterItem, Boolean) -> Unit