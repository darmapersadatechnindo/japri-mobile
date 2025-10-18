package com.versi05.japripay.video

import android.content.Context
import android.graphics.Color
import android.view.View
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.databinding.ItemVideoBinding
import org.json.JSONArray
import org.json.JSONObject

object ShortsPlayerHelper {

    private lateinit var rv: RecyclerView
    private lateinit var adapter: BaseAdapter<ItemVideoBinding>
    private lateinit var player: ExoPlayer

    private val data = mutableListOf<JSONObject>()
    private var currentPos = RecyclerView.NO_POSITION
    private val snapHelper = PagerSnapHelper()
    private var renderListener: Player.Listener? = null
    private var currentUrl: String? = null

    @UnstableApi
    fun init(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        recyclerView: RecyclerView,
        jsonArray: JSONArray
    ) {
        rv = recyclerView
        data.clear()
        for (i in 0 until jsonArray.length()) data += jsonArray.getJSONObject(i)

        player = ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }

        adapter = BaseAdapter(
            items = data,
            inflate = ItemVideoBinding::inflate,
            bind = { b, item ->
                b.playerView.player = null
                b.progress.visibility = View.VISIBLE
                b.playerView.setShutterBackgroundColor(Color.TRANSPARENT)
                b.title.text = item.getString("title")
                b.tvCaption.text = item.getString("description")
            },

        )

        rv.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        rv.adapter = adapter
        snapHelper.attachToRecyclerView(rv)
        rv.addOnChildAttachStateChangeListener(object : RecyclerView.OnChildAttachStateChangeListener {
            override fun onChildViewAttachedToWindow(view: View) {
                val pos = rv.getChildAdapterPosition(view)
                if (pos == currentPos) {
                    val b = ItemVideoBinding.bind(view)
                    PlayerView.switchTargetView(player, null, b.playerView)
                }
            }
            override fun onChildViewDetachedFromWindow(view: View) {
                val b = ItemVideoBinding.bind(view)
                if (b.playerView.player == player) {
                    b.playerView.player = null
                }
            }
        })

        rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val snap = snapHelper.findSnapView(rv.layoutManager) ?: return
                    val pos = rv.layoutManager?.getPosition(snap) ?: return
                    if (pos != currentPos) playAt(pos)
                }
            }
        })

        rv.post { playAt(0) }

        lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onPause(owner: LifecycleOwner) { player.pause() }
            override fun onDestroy(owner: LifecycleOwner) { player.release() }
        })
    }

    @UnstableApi
    private fun playAt(pos: Int) {
        if (pos !in data.indices) return

        val oldView = rv.findViewHolderForAdapterPosition(currentPos)?.itemView
        val newView = rv.findViewHolderForAdapterPosition(pos)?.itemView
        if (newView == null) { rv.post { playAt(pos) }; return }

        val oldPV = oldView?.let { ItemVideoBinding.bind(it).playerView }
        val newB = ItemVideoBinding.bind(newView)
        val newPV = newB.playerView

        PlayerView.switchTargetView(player, oldPV, newPV)

        val url = data[pos].getString("url")
        if (currentUrl != url) {
            newB.progress.visibility = View.VISIBLE
            currentUrl = url

            player.setMediaItem(MediaItem.fromUri(url))
            player.prepare()
            player.playWhenReady = true

            renderListener?.let { player.removeListener(it) }
            renderListener = object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) {
                        newB.progress.visibility = View.GONE
                        newB.sideActions.visibility = View.VISIBLE
                        newB.captionArea.visibility = View.VISIBLE
                    }
                }
            }
            player.addListener(renderListener!!)
        }

        currentPos = pos
    }
}
