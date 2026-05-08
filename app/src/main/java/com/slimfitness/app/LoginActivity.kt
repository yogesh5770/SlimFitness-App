package com.slimfitness.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerPromptText = findViewById<TextView>(R.id.registerPromptText)
        val roleText = findViewById<TextView>(R.id.roleText)

        // Adjust UI depending on Role (flavor)
        if (BuildConfig.FLAVOR == "admin") {
            roleText.text = "Admin Login"
            registerPromptText.visibility = View.GONE
        } else {
            roleText.text = "Member Login"
            registerPromptText.visibility = View.VISIBLE
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
            val db = com.google.firebase.database.FirebaseDatabase.getInstance("https://slimfitness-8039d-default-rtdb.firebaseio.com/")

            if (BuildConfig.FLAVOR == "admin") {
                if (email == "slimfitness@gmail.com" && password == "slimfitness@123") {
                    // Sign into Firebase for Admin too (to get write permissions)
                    com.google.firebase.auth.FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val user = task.result?.user
                                val session = mapOf("uid" to (user?.uid ?: "admin_user"), "role" to "admin")
                                db.getReference("device_sessions").child(deviceId).setValue(session)
                                
                                Toast.makeText(this, "Admin Login Successful!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(this, "Admin Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(this, "Invalid Admin Credentials", Toast.LENGTH_SHORT).show()
                }
            } else {
                com.google.firebase.auth.FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = task.result?.user
                            if (user != null) {
                                // Save cloud session for Member
                                val session = mapOf("uid" to user.uid, "role" to "member")
                                db.getReference("device_sessions").child(deviceId).setValue(session)

                                db.getReference("users").child(user.uid).get()
                                    .addOnSuccessListener { snapshot ->
                                        val status = snapshot.child("status").value as? String
                                        if (status == "approved") {
                                            startActivity(Intent(this, MainActivity::class.java))
                                            finish()
                                        } else {
                                            startActivity(Intent(this, PendingApprovalActivity::class.java))
                                            finish()
                                        }
                                    }.addOnFailureListener {
                                        Toast.makeText(this, "Failed to read user status", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        } else {
                            Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }

        registerPromptText.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        findViewById<View>(R.id.loginRoot).setOnClickListener {
            hideKeyboard()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
    }
}
