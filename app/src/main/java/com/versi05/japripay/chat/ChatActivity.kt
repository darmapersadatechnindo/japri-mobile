package com.versi05.japripay.chat

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityChatBinding
import com.versi05.japripay.databinding.ListChatBinding
import com.versi05.japripay.libs.TextUtils.tglChat
import com.versi05.japripay.service.SupabaseUtils.listChat
import kotlinx.coroutines.launch

class ChatActivity : BaseActivity() {
    private lateinit var binding: ActivityChatBinding
    private lateinit var chatAdapter: BaseAdapter<ListChatBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.top.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("cart_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        chatAdapter = BaseAdapter(
            items = listOf(),
            inflate = ListChatBinding::inflate,
            bind = {bind, json ->
                bind.name.text = json.getString("name")
                bind.content.text = json.getString("lastMessage")
                bind.time.text = tglChat(json.getString("time"))
                loadImage(json.getString("image"), bind.images)
                if (json.getInt("unreadCount") > 0){
                    bind.unread.visibility = View.VISIBLE
                    bind.unreadCount.text = json.getInt("unreadCount").toString()
                }else{
                    bind.unread.visibility = View.GONE
                }
                if(json.getBoolean("fromMe")){
                    bind.ack.visibility = View.VISIBLE
                    if(json.getBoolean("ack")){
                        bind.ack.setImageResource(R.drawable.read)
                    }else{
                        bind.ack.setImageResource(R.drawable.unread)
                    }
                }else{
                    bind.ack.visibility = View.GONE
                }
            }
        )
        binding.listChat.adapter = chatAdapter
        binding.listChat.layoutManager = LinearLayoutManager(this)
        loadChat()
        chatAdapter.onItemClick = { json, _ ->
            val intent = Intent(this@ChatActivity, ViewChatActivity::class.java)
            intent.putExtra("code",json.getString("code"))
            intent.putExtra("name",json.getString("name"))
            intent.putExtra("image",json.getString("image"))
            intent.putExtra("roomId",json.getString("roomId"))
            launcher.launch(intent)
        }
    }
    fun loadChat(){
        lifecycleScope.launch {
            val json = listChat(this@ChatActivity)
            Log.d("listChat", json.toString())
            chatAdapter.updateDataFromJsonArray(json)
        }
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    lifecycleScope.launch {
                        loadChat()
                    }
                }
            }
        }
}