package com.memorykeeper.journal.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.memorykeeper.journal.R
import com.memorykeeper.journal.data.JournalEntry
import com.memorykeeper.journal.databinding.FragmentJournalListBinding
import com.memorykeeper.journal.ui.adapter.JournalEntryAdapter
import com.memorykeeper.journal.ui.viewmodel.JournalListViewModel
import com.memorykeeper.journal.ui.viewmodel.JournalListViewModelFactory

/**
 * Fragment for displaying the list of journal entries.
 * This fragment provides the main interface for viewing all journal entries,
 * searching, filtering, and navigating to entry details or creating new entries.
 * It follows Material Design guidelines and implements proper lifecycle management.
 */
class JournalListFragment : Fragment() {
    
    private var _binding: FragmentJournalListBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: JournalListViewModel by viewModels {
        JournalListViewModelFactory(
            (requireActivity() as com.memorykeeper.journal.MainActivity).getRepository()
        )
    }
    
    private lateinit var adapter: JournalEntryAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJournalListBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupObservers()
        setupMenu()
        setupFab()
        setupFilterChips()
    }
    
    /**
     * Set up the RecyclerView with adapter and layout manager.
     */
    private fun setupRecyclerView() {
        adapter = JournalEntryAdapter(
            onEntryClick = { entry -> navigateToEntryDetail(entry.id) },
            onEntryLongClick = { entry -> showDeleteDialog(entry) }
        )
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@JournalListFragment.adapter
        }
    }
    
    /**
     * Set up LiveData observers for the ViewModel.
     */
    private fun setupObservers() {
        viewModel.filteredEntries.observe(viewLifecycleOwner) { entries ->
            adapter.submitList(entries)
            updateEmptyState(entries.isEmpty())
        }
        
        // No-op: search view is provided via menu's SearchView
    }
    
    /**
     * Set up the options menu with search functionality.
     */
    private fun setupMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_journal_list, menu)
                
                val searchItem = menu.findItem(R.id.action_search)
                val searchView = searchItem.actionView as SearchView
                
                searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextSubmit(query: String?): Boolean {
                        return false
                    }
                    
                    override fun onQueryTextChange(newText: String?): Boolean {
                        viewModel.searchEntries(newText ?: "")
                        return true
                    }
                })
            }
            
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_filter -> {
                        showFilterDialog()
                        true
                    }
                    R.id.action_clear_filters -> {
                        viewModel.clearFilters()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
    
    /**
     * Set up the Floating Action Button for adding new entries.
     */
    private fun setupFab() {
        binding.fabAddEntry.setOnClickListener {
            navigateToAddEntry()
        }
    }
    
    /**
     * Set up filter chips for quick filtering.
     */
    private fun setupFilterChips() {
        binding.chipGroupFilters.removeAllViews()
        
        // Add category chips
        val categories = viewModel.getAvailableCategories()
        categories.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = category
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewModel.filterByCategory(category)
                    }
                }
            }
            binding.chipGroupFilters.addView(chip)
        }
        
        // Add mood chips
        val moodChips = listOf(
            "😢" to 1,
            "😔" to 2,
            "😐" to 3,
            "😊" to 4,
            "😄" to 5
        )
        
        moodChips.forEach { (emoji, mood) ->
            val chip = Chip(requireContext()).apply {
                text = emoji
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewModel.filterByMood(mood)
                    }
                }
            }
            binding.chipGroupFilters.addView(chip)
        }
    }
    
    /**
     * Show the filter dialog for advanced filtering options.
     */
    private fun showFilterDialog() {
        val categories = viewModel.getAvailableCategories()
        val currentFilters = viewModel.getCurrentFilters()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Filter Entries")
            .setItems(categories.toTypedArray()) { _, which ->
                val selectedCategory = categories[which]
                viewModel.filterByCategory(selectedCategory)
            }
            .setPositiveButton("Clear Filters") { _, _ ->
                viewModel.clearFilters()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Show confirmation dialog for deleting an entry.
     */
    private fun showDeleteDialog(entry: JournalEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete '${entry.title}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteEntry(entry)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Navigate to the entry detail screen.
     */
    private fun navigateToEntryDetail(entryId: Long) {
        val action = JournalListFragmentDirections.actionJournalListFragmentToEntryDetailFragment(entryId)
        findNavController().navigate(action)
    }
    
    /**
     * Navigate to the add/edit entry screen.
     */
    private fun navigateToAddEntry() {
        val action = JournalListFragmentDirections.actionJournalListFragmentToAddEditEntryFragment(null)
        findNavController().navigate(action)
    }
    
    /**
     * Update the empty state visibility based on whether there are entries.
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
