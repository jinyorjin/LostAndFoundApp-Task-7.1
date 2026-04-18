package com.deakin.lostfoundapp

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ItemListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var spinnerFilter: Spinner
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var adapter: ItemAdapter
    private lateinit var itemList: MutableList<LostFoundItem>

    // These must match the categories in CreateAdvertActivity exactly.
    private val categories = listOf("All", "Electronics", "Pets", "Wallet", "Keys", "Bags")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_list)

        recyclerView = findViewById(R.id.recyclerView)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        databaseHelper = DatabaseHelper(this)

        // Start with an empty mutable list — loadItems() will fill it.
        itemList = mutableListOf()

        adapter = ItemAdapter(itemList) { item ->
            val deleted = databaseHelper.deleteItem(item.id)
            if (deleted) {
                // Re-query so the filtered list stays accurate after deletion.
                loadItems(spinnerFilter.selectedItem?.toString() ?: "All")
                Toast.makeText(this, "Item deleted.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Delete failed.", Toast.LENGTH_SHORT).show()
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        setupFilterSpinner()
    }

    // Populates the Spinner and wires its selection listener.
    private fun setupFilterSpinner() {
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilter.adapter = spinnerAdapter

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                val selected = categories[position]
                loadItems(selected)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // No action needed.
            }
        }
        // onItemSelected fires automatically for position 0 ("All"),
        // so the initial load happens there — no extra call needed here.
    }

    // Clears itemList, re-queries the database, refills itemList, and
    // notifies the adapter. Works for both "All" and specific categories.
    private fun loadItems(category: String) {
        val fresh = if (category == "All") {
            databaseHelper.getAllItems()
        } else {
            databaseHelper.getItemsByCategory(category)
        }

        itemList.clear()
        itemList.addAll(fresh)
        adapter.notifyDataSetChanged()

        if (itemList.isEmpty()) {
            val message = if (category == "All") {
                "No items found. Create a new advert!"
            } else {
                "No items in category: $category"
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }
}