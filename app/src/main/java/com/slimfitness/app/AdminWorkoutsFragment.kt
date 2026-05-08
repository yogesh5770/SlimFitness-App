package com.slimfitness.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton

class AdminWorkoutsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_admin_workouts, container, false)
        
        val startBtn = view.findViewById<View>(R.id.manageWorkoutsBtn)
        startBtn.setOnClickListener {
            val intent = Intent(requireContext(), CategoryListActivity::class.java)
            intent.putExtra("IS_ADMIN", true)
            startActivity(intent)
        }

        return view
    }
}
