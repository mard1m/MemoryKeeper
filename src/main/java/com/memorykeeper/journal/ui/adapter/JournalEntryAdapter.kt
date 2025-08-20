package com.memorykeeper.journal.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.memorykeeper.journal.data.JournalEntry
import com.memorykeeper.journal.databinding.ItemJournalEntryBinding

/**
 * RecyclerView adapter for displaying journal entries.
 * This adapter handles the display of journal entries in a list format,
 * including images, text content, and metadata. It implements efficient
 * list updates using DiffUtil and provides click callbacks for user interaction.
 *
 * @property onEntryClick Callback for when an entry is clicked
 * @property onEntryLongClick Callback for when an entry is long-pressed
 */
class JournalEntryAdapter(
    private val onEntryClick: (JournalEntry) -> Unit,
    private val onEntryLongClick: (JournalEntry) -> Unit
) : ListAdapter<JournalEntry, JournalEntryAdapter.EntryViewHolder>(EntryDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryViewHolder {
        val binding = ItemJournalEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EntryViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: EntryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    /**
     * ViewHolder for journal entry items.
     * This class holds references to the views in each item layout
     * and handles binding data to those views.
     */
    inner class EntryViewHolder(
        private val binding: ItemJournalEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onEntryClick(getItem(position))
                }
            }
            
            binding.root.setOnLongClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onEntryLongClick(getItem(position))
                    true
                } else {
                    false
                }
            }
        }
        
        /**
         * Bind journal entry data to the views.
         * 
         * @param entry The journal entry to display
         */
        fun bind(entry: JournalEntry) {
            binding.apply {
                textTitle.text = entry.title
                textContent.text = entry.content
                textDate.text = entry.getFormattedDate()
                textTime.text = entry.getFormattedTime()
                textCategory.text = entry.category
                textMood.text = entry.getMoodEmoji()
                
                // Handle image display
                if (entry.imagePath != null) {
                    imageEntry.visibility = android.view.View.VISIBLE
                    Glide.with(imageEntry.context)
                        .load(entry.imagePath)
                        .centerCrop()
                        .into(imageEntry)
                } else {
                    imageEntry.visibility = android.view.View.GONE
                }
                
                // Truncate content if too long
                if (entry.content.length > 100) {
                    textContent.text = entry.content.substring(0, 97) + "..."
                }
            }
        }
    }
    
    /**
     * DiffUtil callback for efficient list updates.
     * This class determines what has changed between two lists of entries
     * to enable efficient RecyclerView updates.
     */
    private class EntryDiffCallback : DiffUtil.ItemCallback<JournalEntry>() {
        
        override fun areItemsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
            return oldItem == newItem
        }
    }
}
