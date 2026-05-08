package com.slimfitness.app

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (BuildConfig.FLAVOR == "admin") {
            setupAdminDashboard()
        } else {
            setupMemberDashboard()
        }
    }

    private fun setupAdminDashboard() {
        setContentView(R.layout.activity_main_admin)
        
        val bottomNav = findViewById<BottomNavigationView>(R.id.admin_bottom_navigation)
        val logoutBtn = findViewById<android.widget.ImageButton>(R.id.logoutBtn)

        logoutBtn.setOnClickListener {
            val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
            val db = com.google.firebase.database.FirebaseDatabase.getInstance("https://slimfitness-8039d-default-rtdb.firebaseio.com/")
            db.getReference("device_sessions").child(deviceId).removeValue()

            startActivity(android.content.Intent(this, LoginActivity::class.java))
            finish()
        }

        // Load default fragment
        loadFragment(AdminHomeFragment())

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_dashboard -> loadFragment(AdminHomeFragment())
                R.id.nav_admin_broadcast -> loadFragment(ChatFragment())
                R.id.nav_admin_workouts -> loadFragment(AdminWorkoutsFragment())
            }
            true
        }
    }

    private fun setupMemberDashboard() {
        setContentView(R.layout.activity_main_member)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        
        // Load default fragment
        loadFragment(HomeFragment())

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> loadFragment(HomeFragment())
                R.id.nav_workout -> loadFragment(WorkoutFragment())
                R.id.nav_chat -> loadFragment(ChatFragment())
                R.id.nav_help -> loadFragment(HelpFragment())
            }
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}