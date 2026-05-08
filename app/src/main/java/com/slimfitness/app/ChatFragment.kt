package com.slimfitness.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.slimfitness.app.ChatMessage
import com.slimfitness.app.ChatAdapter

class ChatFragment : Fragment() {

    private val dbUrl = "https://slimfitness-8039d-default-rtdb.firebaseio.com/"
    private lateinit var adapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()
    private var userName = "Member"
    private var userId: String? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { uploadAndSendMessage(it, "IMAGE") }
    }

    private val videoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { uploadAndSendMessage(it, "VIDEO") }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_chat, container, false)
        
        ChatMediaHelper.init(requireContext())
        
        val recyclerView = view.findViewById<RecyclerView>(R.id.chatRecyclerView)
        val chatInput = view.findViewById<EditText>(R.id.chatInput)
        val sendBtn = view.findViewById<ImageButton>(R.id.sendChatBtn)
        val attachBtn = view.findViewById<ImageButton>(R.id.attachBtn)

        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = ChatAdapter(messages) { videoUrl ->
            val intent = Intent(requireContext(), VideoPlayerActivity::class.java)
            intent.putExtra("VIDEO_URL", videoUrl)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        val chatRef = com.google.firebase.database.FirebaseDatabase.getInstance(dbUrl).getReference("group_chat")

        chatRef.limitToLast(100)
            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    messages.clear()
                    for (msgSnapshot in snapshot.children) {
                        val msg = msgSnapshot.getValue(ChatMessage::class.java)
                        if (msg != null) messages.add(msg)
                    }
                    // Re-process for date headers
                    adapter = ChatAdapter(messages) { videoUrl ->
                        val intent = Intent(requireContext(), VideoPlayerActivity::class.java)
                        intent.putExtra("VIDEO_URL", videoUrl)
                        startActivity(intent)
                    }
                    recyclerView.adapter = adapter
                    if (messages.isNotEmpty()) recyclerView.scrollToPosition(adapter.itemCount - 1)
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
            })

        userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            com.google.firebase.database.FirebaseDatabase.getInstance(dbUrl).getReference("users").child(userId!!)
                .child("name").get().addOnSuccessListener {
                    userName = it.value as? String ?: "Member"
                }
        }

        attachBtn.setOnClickListener {
            showAttachMenu()
        }

        sendBtn.setOnClickListener {
            val text = chatInput.text.toString().trim()
            if (text.isNotEmpty() && userId != null) {
                sendMessage(text, "TEXT", null)
                chatInput.setText("")
                hideKeyboard(view)
            }
        }

        recyclerView.setOnTouchListener { v, _ ->
            hideKeyboard(v)
            false
        }

        return view
    }

    private fun showAttachMenu() {
        val options = arrayOf("Image", "Video")
        val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Send Media")
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> imagePicker.launch("image/*")
                1 -> videoPicker.launch("video/*")
            }
        }
        builder.show()
    }

    private fun uploadAndSendMessage(uri: Uri, type: String) {
        Toast.makeText(context, "Uploading...", Toast.LENGTH_SHORT).show()
        ChatMediaHelper.uploadMedia(uri, type) { url ->
            if (url != null) {
                sendMessage("", type, url)
            } else {
                Toast.makeText(context, "Upload failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendMessage(text: String, type: String, mediaUrl: String?) {
        if (userId == null) return
        val chatRef = com.google.firebase.database.FirebaseDatabase.getInstance(dbUrl).getReference("group_chat")
        val message = ChatMessage(
            senderId = userId!!,
            senderName = userName,
            text = text,
            isAdmin = BuildConfig.FLAVOR == "admin",
            type = type,
            mediaUrl = mediaUrl,
            timestamp = System.currentTimeMillis()
        )
        chatRef.push().setValue(message)
    }

    private fun hideKeyboard(view: View) {
        val imm = context?.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
