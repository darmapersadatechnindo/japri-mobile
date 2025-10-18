package com.versi05.japripay.chat

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityViewChatBinding
import com.versi05.japripay.databinding.ItemChatBinding
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.libs.TextUtils.tglChat
import com.versi05.japripay.service.SupabaseUtils.createRoom
import com.versi05.japripay.service.SupabaseUtils.insertMessage
import com.versi05.japripay.service.SupabaseUtils.sendSeen
import com.versi05.japripay.service.SupabaseUtils.showMessage
import com.versi05.japripay.service.SupabaseUtils.updateStatus
import kotlinx.coroutines.launch

class ViewChatActivity : BaseActivity() {
    private lateinit var binding: ActivityViewChatBinding
    private lateinit var chatAdapter: BaseAdapter<ItemChatBinding>
    var roomId = ""
    var name = ""
    var image = ""
    var receiver = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        roomId = intent.getStringExtra("roomId").toString()
        name = intent.getStringExtra("name").toString()
        image = intent.getStringExtra("image").toString()
        receiver = intent.getStringExtra("code").toString()
        sendSeen()
        binding.back.setOnClickListener {
            lifecycleScope.launch {
                updateStatus(false, getCode())
                val resultIntent = Intent()
                resultIntent.putExtra("cart_updated", true)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                lifecycleScope.launch {
                    updateStatus(false, getCode())
                    val resultIntent = Intent()
                    resultIntent.putExtra("cart_updated", true)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            }
        })
        chatAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemChatBinding::inflate,
            bind = { bind, json ->
                val sender = json.getString("sender_code")
                val isMe = sender == getCode()
                bind.message.text = json.getString("content")

                val params = bind.content.layoutParams as RelativeLayout.LayoutParams
                params.removeRule(RelativeLayout.ALIGN_PARENT_END)
                params.removeRule(RelativeLayout.ALIGN_PARENT_START)
                params.addRule(
                    if (isMe) RelativeLayout.ALIGN_PARENT_END else RelativeLayout.ALIGN_PARENT_START
                )
                bind.content.layoutParams = params

                bind.read.visibility = if (isMe) View.VISIBLE else View.GONE
                bind.read.setImageResource(
                    if (isMe && json.getInt("ack") == 1) R.drawable.unread else R.drawable.read
                )

                bind.content.background = ContextCompat.getDrawable(
                    this@ViewChatActivity,
                    if (isMe) R.drawable.chat_me else R.drawable.chat_user
                )
                bind.date.text = tglChat(json.getString("created_at"))
            }
        )
        binding.listChat.layoutManager = LinearLayoutManager(this)
        binding.listChat.adapter = chatAdapter

        if (intent.hasExtra("roomId")) {
            loadData(roomId)
        } else {
            lifecycleScope.launch {
                updateStatus(true, getCode())
                val room = createRoom(getCode(), receiver)
                roomId = room.toString()
                loadData(roomId)
            }
        }
        binding.name.text = name
        loadImage(image, binding.image)

        binding.message.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().isNotEmpty()) {
                    binding.send.isEnabled = true
                    binding.send.setImageResource(R.drawable.send_blue)
                } else {
                    binding.send.isEnabled = false
                    binding.send.setImageResource(R.drawable.send)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.send.setOnClickListener {
            val text = binding.message.text.toString()
            lifecycleScope.launch {
                val message = insertMessage(roomId.toInt(), getCode(), receiver, text, 1)
                binding.message.text.clear()
                sendSeen()
                loadData(message.room_id.toString())
            }
        }
    }
    fun sendSeen(){
        lifecycleScope.launch {
            sendSeen(this@ViewChatActivity)
        }
    }

    fun loadData(roomId: String) {
        lifecycleScope.launch {
            val list = showMessage(roomId.toInt())
            chatAdapter.updateDataFromJsonArray(list)
            binding.listChat.post {
                binding.listChat.scrollToPosition(chatAdapter.itemCount - 1)
            }
        }
    }
    fun updateStatus(code:String,status: Boolean){
        Log.d("cekStatus", "$code $status / $receiver")
        if(code == receiver){
            if(status){
                binding.status.text = "Online"
                binding.status.setTextColor(ContextCompat.getColor(this, R.color.green))
            }else{
                binding.status.text = "Offline"
                binding.status.setTextColor(ContextCompat.getColor(this, R.color.gray))
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
    }
}
