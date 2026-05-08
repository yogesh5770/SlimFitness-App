package com.slimfitness.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.fragment.app.Fragment

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class WorkoutFragment : Fragment() {

    private val dbUrl = "https://slimfitness-8039d-default-rtdb.firebaseio.com/"
    private lateinit var adapter: WorkoutAdapter
    private val muscleGroups = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_workout, container, false)
        val recyclerView = root.findViewById<RecyclerView>(R.id.workoutRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = WorkoutAdapter(muscleGroups) { selectedItem ->
            val intent = Intent(requireContext(), CategoryListActivity::class.java)
            // members see the dynamic categories starting from Level 1
            intent.putExtra("CATEGORY_TITLE", selectedItem)
            intent.putExtra("PARENT_PATH", cleanPath(selectedItem))
            intent.putExtra("LIST_LEVEL", 2) // Moving to Level 2 (Equipment)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        fetchMuscleGroups()

        return root
    }

    private fun fetchMuscleGroups() {
        FirebaseDatabase.getInstance(dbUrl).getReference("structure/root")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    muscleGroups.clear()
                    for (child in snapshot.children) {
                        val name = child.child("name").value as? String ?: continue
                        muscleGroups.add(name)
                    }
                    if (muscleGroups.isEmpty()) {
                        // Fallback if DB is not bootstrapped yet
                        muscleGroups.addAll(listOf("💥 CHEST", "🔥 BACK", "💪 SHOULDERS", "💪 BICEPS", "🔥 TRICEPS", "🦵 LEGS", "🧱 ABS / CORE"))
                    }
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun cleanPath(path: String): String {
        return path.replace(Regex("[^a-zA-Z0-9]"), "").uppercase()
    }
}
