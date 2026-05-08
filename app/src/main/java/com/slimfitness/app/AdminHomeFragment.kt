package com.slimfitness.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class AdminHomeFragment : Fragment() {

    private lateinit var totalUsersCount: TextView
    private lateinit var pendingRequestsCount: TextView
    private lateinit var pendingRecyclerView: RecyclerView
    private lateinit var db: FirebaseDatabase

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_admin_home, container, false)
        
        totalUsersCount = view.findViewById(R.id.totalUsersCount)
        pendingRequestsCount = view.findViewById(R.id.pendingRequestsCount)
        pendingRecyclerView = view.findViewById(R.id.pendingRecyclerView)
        db = FirebaseDatabase.getInstance()

        setupDashboard()

        view.findViewById<View>(R.id.adminHomeRoot).setOnClickListener {
            hideKeyboard(view)
        }

        return view
    }

    private fun hideKeyboard(view: View) {
        val imm = context?.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun setupDashboard() {
        pendingRecyclerView.layoutManager = LinearLayoutManager(context)

        // Fetch Total Users
        db.getReference("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                totalUsersCount.text = snapshot.childrenCount.toString()
                
                val pendingList = mutableListOf<PendingUser>()
                for (userSnap in snapshot.children) {
                    val status = userSnap.child("status").value as? String
                    if (status == "pending") {
                        val name = userSnap.child("name").value as? String ?: "Unknown"
                        val email = userSnap.child("email").value as? String ?: ""
                        pendingList.add(PendingUser(userSnap.key ?: "", name, email))
                    }
                }
                pendingRequestsCount.text = pendingList.size.toString()
                pendingRecyclerView.adapter = PendingUserAdapter(pendingList)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
