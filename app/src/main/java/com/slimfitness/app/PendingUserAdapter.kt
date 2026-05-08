package com.slimfitness.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

data class PendingUser(val uid: String, val name: String, val email: String)

class PendingUserAdapter(private val users: List<PendingUser>) : RecyclerView.Adapter<PendingUserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameText: TextView = view.findViewById(android.R.id.text1)
        val emailText: TextView = view.findViewById(android.R.id.text2)
        val approveBtn: Button = view.findViewById(android.R.id.button1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pending_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.nameText.text = user.name
        holder.emailText.text = user.email

        holder.approveBtn.setOnClickListener {
            // Approve User
            FirebaseDatabase.getInstance().getReference("users")
                .child(user.uid)
                .child("status")
                .setValue("approved")
                .addOnSuccessListener {
                    holder.approveBtn.text = "Approved"
                    holder.approveBtn.isEnabled = false
                }
        }
    }

    override fun getItemCount() = users.size
}
