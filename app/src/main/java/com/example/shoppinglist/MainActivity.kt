package com.example.shoppinglist

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ArrayAdapter<String>
    private val items = mutableListOf<Pair<String, String>>() // id + name

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = FirebaseFirestore.getInstance()

        val editText = findViewById<EditText>(R.id.editTextItem)
        val buttonAdd = findViewById<Button>(R.id.buttonAdd)
        val listView = findViewById<ListView>(R.id.listView)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1)
        listView.adapter = adapter

        loadItems()

        // ADD DATA
        buttonAdd.setOnClickListener {
            val text = editText.text.toString()
            if (text.isNotBlank()) {
                db.collection("items")
                    .add(mapOf("name" to text))
                editText.text.clear()
            }
        }

        // DELETE DATA (long click)
        listView.setOnItemLongClickListener { _, _, position, _ ->
            val id = items[position].first
            db.collection("items").document(id).delete()
            true
        }
    }

    // RETRIEVE DATA
    private fun loadItems() {
        db.collection("items")
            .addSnapshotListener { snapshot, _ ->
                adapter.clear()
                items.clear()

                snapshot?.documents?.forEach {
                    val id = it.id
                    val name = it.getString("name") ?: ""
                    items.add(id to name)
                    adapter.add(name)
                }
            }
    }
}
