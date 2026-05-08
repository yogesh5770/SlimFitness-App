package com.slimfitness.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HelpFragment : Fragment() {

    private lateinit var generativeModel: GenerativeModel
    private val apiMessages = mutableListOf<AiMessage>()
    private lateinit var adapter: AiChatAdapter
    private val apiKey = "AIzaSyCvk74TsLWHP_sN75PaKx6iRZmMWJhoLy4"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_help, container, false)

        generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.aiChatRecyclerView)
        val input = view.findViewById<EditText>(R.id.aiInput)
        val sendBtn = view.findViewById<ImageButton>(R.id.sendAiBtn)
        val loadingBar = view.findViewById<ProgressBar>(R.id.aiLoadingBar)

        adapter = AiChatAdapter(apiMessages)
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        // Add welcome message
        if (apiMessages.isEmpty()) {
            apiMessages.add(AiMessage("Hello! I am your SlimFitness AI Coach. How can I help with your workout or diet today?", false))
            adapter.notifyItemInserted(0)
        }

        sendBtn.setOnClickListener {
            val query = input.text.toString().trim()
            if (query.isNotEmpty()) {
                input.setText("")
                apiMessages.add(AiMessage(query, true))
                adapter.notifyItemInserted(apiMessages.size - 1)
                recyclerView.scrollToPosition(apiMessages.size - 1)
                
                askGemini(query, loadingBar, recyclerView)
            }
        }

        return view
    }

    private fun askGemini(query: String, loader: View, list: RecyclerView) {
        loader.visibility = View.VISIBLE
        
        val systemPrompt = "You are the SlimFitness Gym Assistant. " +
                "ONLY answer questions related to: personal training, gym exercises, workout routines, " +
                "diet, nutrition, and physical fitness. If the user asks about ANYTHING else " +
                "(politics, weather, general facts, coding, etc.), decline politely by saying " +
                "you only specialized in fitness coaching. Keep answers professional and encouraging."

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val fullQuery = "$systemPrompt\n\nUser Question: $query"
                val response = generativeModel.generateContent(content { text(fullQuery) })
                val responseText = response.text ?: "I am not sure how to answer that."

                withContext(Dispatchers.Main) {
                    loader.visibility = View.GONE
                    apiMessages.add(AiMessage(responseText, false))
                    adapter.notifyItemInserted(apiMessages.size - 1)
                    list.scrollToPosition(apiMessages.size - 1)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    loader.visibility = View.GONE
                    apiMessages.add(AiMessage("Sorry, I'm having trouble connecting. Try again!", false))
                    adapter.notifyItemInserted(apiMessages.size - 1)
                    list.scrollToPosition(apiMessages.size - 1)
                }
            }
        }
    }

    data class AiMessage(val text: String, val isUser: Boolean)

    inner class AiChatAdapter(private val chatMessages: List<AiMessage>) :
        RecyclerView.Adapter<AiChatAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: com.google.android.material.card.MaterialCardView = view.findViewById(R.id.messageCard)
            val text: android.widget.TextView = view.findViewById(R.id.messageText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ai_chat_bubble, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val msg = chatMessages[position]
            holder.text.text = msg.text

            val params = holder.card.layoutParams as ViewGroup.MarginLayoutParams
            if (msg.isUser) {
                holder.card.setCardBackgroundColor(android.graphics.Color.parseColor("#FF4081")) // Accent Pink
                params.setMargins(100, 8, 0, 8)
                holder.card.layoutDirection = View.LAYOUT_DIRECTION_LTR
            } else {
                holder.card.setCardBackgroundColor(android.graphics.Color.parseColor("#2C2C2C")) // Surface Dark
                params.setMargins(0, 8, 100, 8)
            }
            holder.card.layoutParams = params
        }

        override fun getItemCount() = chatMessages.size
    }
}
