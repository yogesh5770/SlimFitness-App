package com.slimfitness.app

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AdminChatActivity : AppCompatActivity() {

    private lateinit var chatInput: EditText
    private lateinit var sendBtn: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_chat)

        val backBtn = findViewById<ImageButton>(R.id.backBtn)
        chatInput = findViewById(R.id.chatInput)
        sendBtn = findViewById(R.id.sendChatBtn)
        recyclerView = findViewById(R.id.chatRecyclerView)

        backBtn.setOnClickListener { finish() }

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ChatAdapter(messages) { videoUrl ->
            val intent = android.content.Intent(this, VideoPlayerActivity::class.java)
            intent.putExtra("VIDEO_URL", videoUrl)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        val chatRef = FirebaseDatabase.getInstance("https://slimfitness-8039d-default-rtdb.firebaseio.com/").getReference("group_chat")

        chatRef.limitToLast(50).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messages.clear()
                for (msgSnapshot in snapshot.children) {
                    val msg = msgSnapshot.getValue(ChatMessage::class.java)
                    if (msg != null) messages.add(msg)
                }
                adapter.notifyDataSetChanged()
                if (messages.isNotEmpty()) recyclerView.scrollToPosition(messages.size - 1)
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        sendBtn.setOnClickListener {
            val text = chatInput.text.toString().trim()
            if (text.isNotEmpty()) {
                val message = ChatMessage(
                    senderId = "admin",
                    senderName = "Owner",
                    text = text,
                    isAdmin = true
                )
                chatRef.push().setValue(message).addOnSuccessListener {
                    chatInput.text.clear()
                }
            }
        }
    }
}
