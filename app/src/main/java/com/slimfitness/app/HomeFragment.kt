package com.slimfitness.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val logoutBtn = view.findViewById<android.view.View>(R.id.logoutBtn)
        val statusCard = view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.statusCard)
        val statusText = view.findViewById<android.widget.TextView>(R.id.statusText)
        val welcomeTitle = view.findViewById<android.widget.TextView>(R.id.welcomeTitle)

        AnimationHelper.fadeIn(welcomeTitle)
        AnimationHelper.slideUp(statusCard)
        
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: ""
        val db = com.google.firebase.database.FirebaseDatabase.getInstance("https://slimfitness-8039d-default-rtdb.firebaseio.com/")

        if (uid.isNotEmpty()) {
            db.getReference("users").child(uid).child("status").addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val status = snapshot.value as? String
                    if (status == "approved") {
                        statusCard.visibility = View.GONE
                    } else {
                        statusCard.visibility = View.VISIBLE
                        statusText.text = "Pending Approval"
                    }
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
            })
        }

        view.findViewById<View>(R.id.homeRoot).setOnClickListener {
            hideKeyboard(view)
        }

        logoutBtn.setOnClickListener {
            val deviceId = android.provider.Settings.Secure.getString(requireContext().contentResolver, android.provider.Settings.Secure.ANDROID_ID)
            db.getReference("device_sessions").child(deviceId).removeValue()

            auth.signOut()
            val intent = android.content.Intent(requireContext(), LoginActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        return view
    }
    private fun hideKeyboard(view: View) {
        val imm = context?.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
