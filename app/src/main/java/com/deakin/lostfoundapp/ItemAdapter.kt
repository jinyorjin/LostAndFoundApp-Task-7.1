package com.deakin.lostfoundapp

import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ItemAdapter(
    private val itemList: MutableList<LostFoundItem>,
    private val onDeleteClick: (LostFoundItem) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemImage: ImageView = itemView.findViewById(R.id.itemImage)
        val itemName: TextView = itemView.findViewById(R.id.itemName)
        val itemCategory: TextView = itemView.findViewById(R.id.itemCategory)
        val itemDate: TextView = itemView.findViewById(R.id.itemDate)
        val btnDelete: TextView = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_row, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = itemList[position]

        holder.itemName.text = item.name
        holder.itemCategory.text = item.category
        holder.itemDate.text = item.dateTime

        // Start with a gray placeholder; replaced if the image loads successfully.
        holder.itemImage.setImageDrawable(null)
        holder.itemImage.setBackgroundColor(-0x222223) // 0xFFDDDDDD gray

        if (item.imageUri.isNotBlank()) {
            try {
                val uri = Uri.parse(item.imageUri)
                holder.itemImage.setImageURI(uri)
            } catch (e: Throwable) {
                // SecurityException, FileNotFoundException, OutOfMemoryError, etc.
                // Fall back silently to the gray placeholder already set above.
                Log.w("ItemAdapter", "Could not load image for '${item.name}': ${e.message}")
            }
        }

        // Wire the delete button — delegate action to the Activity via callback.
        holder.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = itemList.size
}