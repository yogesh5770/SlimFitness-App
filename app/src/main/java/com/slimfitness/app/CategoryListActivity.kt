package com.slimfitness.app

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class CategoryListActivity : AppCompatActivity() {

    private val dbUrl = "https://slimfitness-8039d-default-rtdb.firebaseio.com/"
    private lateinit var adapter: ArrayAdapter<String>
    private val itemsData = mutableListOf<String>()
    
    // Map to store keys for deletion and nested navigation
    private val itemKeys = mutableMapOf<String, String>()
    private val workoutLinks = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_list)

        val titleText = findViewById<TextView>(R.id.toolbarTitle)
        val listView = findViewById<ListView>(R.id.categoryListView)
        val fab = findViewById<FloatingActionButton>(R.id.addWorkoutFab)
        val backBtn = findViewById<android.widget.ImageButton>(R.id.backBtn)

        val categoryTitle = intent.getStringExtra("CATEGORY_TITLE") ?: "Gym Workouts"
        val listLevel = intent.getIntExtra("LIST_LEVEL", 1)
        val parentPath = intent.getStringExtra("PARENT_PATH") ?: "root"
        val isAdmin = intent.getBooleanExtra("IS_ADMIN", false)

        titleText.text = categoryTitle
        backBtn.setOnClickListener { finish() }

        if (isAdmin) {
            fab.visibility = android.view.View.VISIBLE
        }

        adapter = ArrayAdapter(this, R.layout.item_simple_list, itemsData)
        listView.adapter = adapter

        loadItemsFromFirebase(parentPath, listLevel)

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedName = itemsData[position]
            val selectedKey = itemKeys[selectedName] ?: cleanPath(selectedName)
            
            if (listLevel < 3) {
                val intent = Intent(this, CategoryListActivity::class.java)
                intent.putExtra("CATEGORY_TITLE", selectedName)
                intent.putExtra("PARENT_PATH", selectedKey)
                intent.putExtra("LIST_LEVEL", listLevel + 1)
                intent.putExtra("IS_ADMIN", isAdmin)
                startActivity(intent)
            } else {
                val intent = Intent(this, ExerciseVideoActivity::class.java)
                intent.putExtra("EXERCISE_NAME", selectedName)
                intent.putExtra("VIDEO_URL", workoutLinks[selectedName])
                startActivity(intent)
            }
        }

        if (isAdmin) {
            listView.setOnItemLongClickListener { _, _, position, _ ->
                val selectedName = itemsData[position]
                val selectedKey = itemKeys[selectedName]
                android.app.AlertDialog.Builder(this)
                    .setTitle("Delete Item")
                    .setMessage("Remove '$selectedName' and all its contents?")
                    .setPositiveButton("Delete") { _, _ ->
                        deleteItem(parentPath, selectedKey, listLevel)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                true
            }

            fab.setOnClickListener {
                showAddDialog(parentPath, listLevel)
            }
        }
    }

    private fun loadItemsFromFirebase(parentPath: String, level: Int) {
        val path = if (level == 3) "workouts/$parentPath" else "structure/$parentPath"
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference(path)
        
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                itemsData.clear()
                itemKeys.clear()
                workoutLinks.clear()
                
                if (!snapshot.exists() && level == 1) {
                    bootstrapDefaultCategories()
                    return
                }

                for (child in snapshot.children) {
                    val name = child.child("name").value as? String ?: continue
                    itemsData.add(name)
                    itemKeys[name] = child.key ?: cleanPath(name)
                    if (level == 3) {
                        workoutLinks[name] = child.child("link").value as? String ?: ""
                    }
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showAddDialog(parentPath: String, level: Int) {
        val builder = android.app.AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_add_workout, null)
        val nameInput = dialogView.findViewById<android.widget.EditText>(R.id.exerciseNameInput)
        val linkInput = dialogView.findViewById<android.widget.EditText>(R.id.youtubeLinkInput)
        
        // Find the parent of the link input to hide it for categories
        val linkContainer = linkInput.parent.parent as android.view.View

        if (level < 3) {
            linkContainer.visibility = android.view.View.GONE
            nameInput.hint = "Category Name (e.g. Chest)"
        }

        builder.setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameInput.text.toString().trim()
                val link = linkInput.text.toString().trim()
                if (name.isNotEmpty()) {
                    saveItem(parentPath, name, if (level == 3) link else null, level)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveItem(parentPath: String, name: String, link: String?, level: Int) {
        val path = if (level == 3) "workouts/$parentPath" else "structure/$parentPath"
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference(path)
        val data = if (link != null) mapOf("name" to name, "link" to link) else mapOf("name" to name)
        ref.push().setValue(data)
    }

    private fun deleteItem(parentPath: String, key: String?, level: Int) {
        if (key == null) return
        val path = if (level == 3) "workouts/$parentPath/$key" else "structure/$parentPath/$key"
        FirebaseDatabase.getInstance(dbUrl).getReference(path).removeValue()
    }

    private fun bootstrapDefaultCategories() {
        val rootRef = FirebaseDatabase.getInstance(dbUrl).getReference("structure/root")
        val defaults = listOf("💥 CHEST", "🔥 BACK", "💪 SHOULDERS", "💪 BICEPS", "🔥 TRICEPS", "🦵 LEGS", "🧱 ABS / CORE")
        for (cat in defaults) {
            rootRef.push().setValue(mapOf("name" to cat))
        }
    }

    private fun cleanPath(path: String): String {
        return path.replace(Regex("[^a-zA-Z0-9]"), "").uppercase()
    }
}
