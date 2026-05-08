package com.slimfitness.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class PendingApprovalActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending_approval)

        val logoutBtn = findViewById<android.widget.Button>(R.id.logoutBtn)
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        val db = com.google.firebase.database.FirebaseDatabase.getInstance("https://slimfitness-8039d-default-rtdb.firebaseio.com/")

        // Real-time listener for status changes
        if (uid != null) {
            db.getReference("users").child(uid).child("status")
                .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                    override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                        val status = snapshot.value as? String
                        if (status == "approved") {
                            // Update device session to approved-safe state before moving
                            val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
                            val session = mapOf("uid" to uid, "role" to "member")
                            db.getReference("device_sessions").child(deviceId).setValue(session)

                            android.widget.Toast.makeText(this@PendingApprovalActivity, "Welcome to SlimFitness!", android.widget.Toast.LENGTH_LONG).show()
                            startActivity(Intent(this@PendingApprovalActivity, MainActivity::class.java))
                            finish()
                        }
                    }
                    override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
                })
        }

        logoutBtn.setOnClickListener {
            val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
            db.getReference("device_sessions").child(deviceId).removeValue()

            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
