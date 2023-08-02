package com.example.pro.khatu

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.betpilot.helpers.helpers.ioDispatcher
import com.example.betpilot.helpers.helpers.log
import com.example.betpilot.helpers.helpers.mainDispatcher
import com.example.betpilot.helpers.helpers.traceCatching
import com.example.betpilot.helpers.helpers.vid
import com.example.betpilot.R
import com.example.betpilot.helpers.helpers.HelperBaseActivity
import com.example.betpilot.helpers.helpers.WebsiteLoggedInActivity
import com.example.betpilot.helpers.openScreen
import com.example.betpilot.toJson
import com.example.betpilot.models.KhatuCricketAdapterItem
import com.example.pro.khatuApi
import com.example.betpilot.state.PREF_MATCH_ID
import com.example.betpilot.state.PREF_MATCH_NAME
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KhatuCricketActivity : WebsiteLoggedInActivity() {

    private val khatuCricketAdapter = KhatuCricketAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_khatu_cricket)

        recyclerView?.layoutManager = LinearLayoutManager(this@KhatuCricketActivity)

        recyclerView?.adapter = khatuCricketAdapter


        khatuCricketAdapter.setOnItemClickListener {
            println("$it is clicked")

            it.matchName.persist(Prefs.MATCH_NAME)
            it.matchName.persist(PREF_MATCH_NAME)


            it.matchId.persist(Prefs.MATCH_ID)
            it.matchId.persist(PREF_MATCH_ID)

            openScreen(KhatuCricketPlaceBetActivity::class.java)
        }
    }

    override fun onResume() {
        super.onResume()

        ensureWebsiteToken()

        lifecycleScope.launch(ioDispatcher) {

            traceCatching {
                val res = khatuApi.marketWatchCricket()

                val cricketNames = res.body()?.data?.map {
                    KhatuCricketAdapterItem(
                        matchName = it.match_name,
                        matchId = it.match_id
                    )
                }

                log(cricketNames.toJson())

                withContext(mainDispatcher) {
                    setupRV(cricketNames)
                }
            }

        }
    }

    private fun setupRV(cricketNames: List<KhatuCricketAdapterItem>?) {
//        recyclerView.layoutManager = LinearLayoutManager(this@KhatuCricket)
        khatuCricketAdapter.setRVData(cricketNames!!)

    }

    val recyclerView
        get() = vid<RecyclerView>(R.id.recycler_view)
}

class KhatuCricketAdapter : RecyclerView.Adapter<KhatuCricketAdapter.ViewHolder>() {

    var data = listOf<KhatuCricketAdapterItem>()

    var clickListener: KhatuCricketAdapterClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // inflates the card_view_design view
        // that is used to hold list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_khatu_cricket_rv_item, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return data.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]


        holder.matchName.setText(item.matchName)

        holder.root.setOnClickListener { clickListener?.invoke(item) }
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setRVData(list: List<KhatuCricketAdapterItem>) {
        data = list
        notifyDataSetChanged()
    }

    fun setOnItemClickListener(block: KhatuCricketAdapterClickListener) {
        clickListener = block
    }


    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val root: View = itemView.findViewById(R.id.root)
        val matchName: TextView = itemView.findViewById(R.id.khatu_cricket_match_name)
    }
}

typealias KhatuCricketAdapterClickListener = (KhatuCricketAdapterItem) -> Unit
