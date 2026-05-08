package com.slimfitness.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Prevent splash from showing again when app is resumed from background
        if (!isTaskRoot && intent.hasCategory(Intent.CATEGORY_LAUNCHER) && Intent.ACTION_MAIN == intent.action) {
            finish()
            return
        }

        setContentView(R.layout.activity_splash)

        val logoImage = findViewById<ImageView>(R.id.logoImage)
        val titleText = findViewById<TextView>(R.id.titleText)
        val subtitleText = findViewById<TextView>(R.id.subtitleText)

        // Starting state
        logoImage.scaleX = 0.5f
        logoImage.scaleY = 0.5f
        
        // Animations
        logoImage.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .alpha(1.0f)
            .setDuration(1200)
            .setInterpolator(DecelerateInterpolator())
            .start()

        titleText.animate()
            .alpha(1.0f)
            .setDuration(1000)
            .setStartDelay(400)
            .start()

        subtitleText.animate()
            .alpha(1.0f)
            .setDuration(1000)
            .setStartDelay(800)
            .start()

        // Navigate after animation
        Handler(Looper.getMainLooper()).postDelayed({
            checkSessionAndNavigate()
        }, 1500)
    }

    private fun checkSessionAndNavigate() {
        val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
        val db = com.google.firebase.database.FirebaseDatabase.getInstance("https://slimfitness-8039d-default-rtdb.firebaseio.com/")
        
        db.getReference("device_sessions").child(deviceId).get().addOnSuccessListener { sessionSnapshot ->
            if (sessionSnapshot.exists()) {
                val role = sessionSnapshot.child("role").value as? String
                val uid = sessionSnapshot.child("uid").value as? String ?: ""

                // Ensure Admin flavor always tries to go to Admin dashboard if role matches
                if (role == "admin") {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else if (BuildConfig.FLAVOR == "admin") {
                    // If we're in admin app but session isn't admin, go to login
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    // Member flow
                    db.getReference("users").child(uid).get().addOnSuccessListener { userSnapshot ->
                        val status = userSnapshot.child("status").value as? String
                        if (status == "approved") {
                            startActivity(Intent(this, MainActivity::class.java))
                        } else {
                            startActivity(Intent(this, PendingApprovalActivity::class.java))
                        }
                        finish()
                    }.addOnFailureListener {
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                }
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }.addOnFailureListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
