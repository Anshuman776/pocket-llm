package com.chatapp

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MessageAdapter(private val messages: List<Message>) :
    RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView    = itemView.findViewById(R.id.messageText)
        val timestampText: TextView  = itemView.findViewById(R.id.timestampText)
        val bubbleContainer: LinearLayout = itemView.findViewById(R.id.bubbleContainer)
        val outerLayout: LinearLayout     = itemView.findViewById(R.id.outerLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val msg = messages[position]
        holder.messageText.text = msg.text

        if (msg.isTyping) {
            holder.timestampText.visibility = View.GONE
        } else {
            holder.timestampText.visibility = View.VISIBLE
            holder.timestampText.text = SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(Date(msg.timestamp))
        }

        if (msg.type == MessageType.USER) {
            holder.outerLayout.gravity = Gravity.END
            holder.bubbleContainer.setBackgroundResource(R.drawable.bubble_user)
            holder.messageText.setTextColor(holder.itemView.context.getColor(android.R.color.white))
            holder.timestampText.setTextColor(holder.itemView.context.getColor(android.R.color.white))
        } else {
            holder.outerLayout.gravity = Gravity.START
            holder.bubbleContainer.setBackgroundResource(R.drawable.bubble_bot)
            holder.messageText.setTextColor(holder.itemView.context.getColor(R.color.text_dark))
            holder.timestampText.setTextColor(holder.itemView.context.getColor(R.color.text_muted))
        }
    }

    override fun getItemCount() = messages.size
}
