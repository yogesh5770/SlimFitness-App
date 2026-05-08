package com.slimfitness.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(private val rawMessages: List<ChatMessage>, private val onVideoClick: (String) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_DATE_HEADER = 0
    private val TYPE_MESSAGE = 1

    private var items: List<Any> = listOf()

    init {
        updateItems()
    }

    fun updateData(newMessages: List<ChatMessage>) {
        // Simple logic to refresh items when data changes
        // For production, use DiffUtil
    }

    private fun updateItems() {
        val groupedList = mutableListOf<Any>()
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        var lastDate = ""

        rawMessages.sortedBy { it.timestamp }.forEach { msg ->
            val msgDate = dateFormat.format(Date(msg.timestamp))
            if (msgDate != lastDate) {
                groupedList.add(ChatDateHeader(msg.timestamp))
                lastDate = msgDate
            }
            groupedList.add(msg)
        }
        items = groupedList
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is ChatDateHeader) TYPE_DATE_HEADER else TYPE_MESSAGE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_DATE_HEADER) {
            DateViewHolder(inflater.inflate(R.layout.item_chat_date_header, parent, false))
        } else {
            MessageViewHolder(inflater.inflate(R.layout.item_chat_message, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is DateViewHolder && item is ChatDateHeader) {
            holder.bind(item)
        } else if (holder is MessageViewHolder && item is ChatMessage) {
            holder.bind(item, onVideoClick)
        }
    }

    override fun getItemCount() = items.size

    class DateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val dateText: TextView = view.findViewById(R.id.dateText)
        fun bind(header: ChatDateHeader) {
            val now = Calendar.getInstance()
            val then = Calendar.getInstance()
            then.timeInMillis = header.timestamp

            dateText.text = when {
                isSameDay(now, then) -> "Today"
                isYesterday(now, then) -> "Yesterday"
                else -> SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(header.timestamp))
            }
        }

        private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }

        private fun isYesterday(now: Calendar, then: Calendar): Boolean {
            val yesterday = now.clone() as Calendar
            yesterday.add(Calendar.DAY_OF_YEAR, -1)
            return isSameDay(yesterday, then)
        }
    }

    class MessageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val nameText: TextView = view.findViewById(R.id.senderNameText)
        private val messageText: TextView = view.findViewById(R.id.messageText)
        private val timeText: TextView = view.findViewById(R.id.timeText)
        private val mediaContainer: View = view.findViewById(R.id.mediaContainer)
        private val mediaImage: ImageView = view.findViewById(R.id.mediaImage)
        private val videoIcon: ImageView = view.findViewById(R.id.videoIcon)

        fun bind(msg: ChatMessage, onVideoClick: (String) -> Unit) {
            nameText.text = if (msg.senderName.isEmpty()) "Unknown" else msg.senderName
            messageText.text = msg.text
            
            // Media support
            if (msg.type == "IMAGE" || msg.type == "VIDEO") {
                mediaContainer.visibility = View.VISIBLE
                messageText.visibility = if (msg.text.isEmpty()) View.GONE else View.VISIBLE
                
                Glide.with(itemView.context)
                    .load(msg.mediaUrl)
                    .centerCrop()
                    .into(mediaImage)

                videoIcon.visibility = if (msg.type == "VIDEO") View.VISIBLE else View.GONE
                
                if (msg.type == "VIDEO") {
                    mediaContainer.setOnClickListener {
                        msg.mediaUrl?.let { url -> onVideoClick(url) }
                    }
                } else {
                    mediaContainer.setOnClickListener(null)
                }
            } else {
                mediaContainer.visibility = View.GONE
                messageText.visibility = View.VISIBLE
            }

            if (msg.isAdmin) {
                nameText.setTypeface(null, android.graphics.Typeface.BOLD)
                nameText.setTextColor(itemView.context.getColor(R.color.accent_pink))
            } else {
                nameText.setTypeface(null, android.graphics.Typeface.NORMAL)
                nameText.setTextColor(itemView.context.getColor(R.color.white))
            }

            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            timeText.text = format.format(Date(msg.timestamp))
        }
    }

    data class ChatDateHeader(val timestamp: Long)
}
