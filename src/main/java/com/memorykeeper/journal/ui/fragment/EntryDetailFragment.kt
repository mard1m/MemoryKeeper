package com.memorykeeper.journal.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.memorykeeper.journal.R
import com.memorykeeper.journal.databinding.FragmentEntryDetailBinding
import com.memorykeeper.journal.ui.viewmodel.EntryDetailViewModel
import com.memorykeeper.journal.ui.viewmodel.EntryDetailViewModelFactory
import com.memorykeeper.journal.ui.viewmodel.EntryDetailViewModel.DeleteResult

/**
 * Fragment for displaying detailed information about a journal entry.
 * This fragment shows the complete content of a journal entry including
 * title, content, image, mood, category, and timestamps. It provides
 * options to edit or delete the entry.
 */
class EntryDetailFragment : Fragment() {
    
    private var _binding: FragmentEntryDetailBinding? = null
    private val binding get() = _binding!!
    
    private val args: EntryDetailFragmentArgs by navArgs()
    private val viewModel: EntryDetailViewModel by viewModels {
        EntryDetailViewModelFactory(
            (requireActivity() as com.memorykeeper.journal.MainActivity).getRepository()
        )
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupObservers()
        setupMenu()
        
        // Load the entry
        viewModel.loadEntry(args.entryId)
    }
    
    /**
     * Set up LiveData observers for the ViewModel.
     */
    private fun setupObservers() {
        viewModel.entry.observe(viewLifecycleOwner) { entry ->
            entry?.let { populateViews(it) }
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.entryNotFound.observe(viewLifecycleOwner) { notFound ->
            if (notFound) {
                showEntryNotFound()
            }
        }
        
        viewModel.deleteResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DeleteResult.Success -> {
                    Snackbar.make(binding.root, "Entry deleted successfully", Snackbar.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is DeleteResult.Error -> {
                    Snackbar.make(binding.root, "Error: ${result.message}", Snackbar.LENGTH_LONG).show()
                }
            }
            viewModel.clearDeleteResult()
        }
    }
    
    /**
     * Set up the options menu with edit and delete functionality.
     */
    private fun setupMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_entry_detail, menu)
            }
            
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_edit -> {
                        navigateToEditEntry()
                        true
                    }
                    R.id.action_delete -> {
                        showDeleteConfirmation()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
    
    /**
     * Populate the views with entry data.
     */
    private fun populateViews(entry: com.memorykeeper.journal.data.JournalEntry) {
        binding.apply {
            textTitle.text = entry.title
            textContent.text = entry.content
            textDate.text = entry.getFormattedDate()
            textTime.text = entry.getFormattedTime()
            textCategory.text = entry.category
            textMood.text = entry.getMoodEmoji()
            textMoodDescription.text = getMoodDescription(entry.mood)
            
            // Handle image display
            if (entry.imagePath != null) {
                imageEntry.visibility = View.VISIBLE
                Glide.with(this@EntryDetailFragment)
                    .load(entry.imagePath)
                    .centerCrop()
                    .into(imageEntry)
            } else {
                imageEntry.visibility = View.GONE
            }
            
            // Show content
            contentContainer.visibility = View.VISIBLE
            progressBar.visibility = View.GONE
        }
    }
    
    /**
     * Get human-readable mood description.
     */
    private fun getMoodDescription(mood: Int): String {
        return when (mood) {
            1 -> "Very Sad"
            2 -> "Sad"
            3 -> "Neutral"
            4 -> "Happy"
            5 -> "Very Happy"
            else -> "Unknown"
        }
    }
    
    /**
     * Show entry not found message.
     */
    private fun showEntryNotFound() {
        binding.apply {
            progressBar.visibility = View.GONE
            contentContainer.visibility = View.GONE
            textNotFound.visibility = View.VISIBLE
        }
    }
    
    /**
     * Navigate to the edit entry screen.
     */
    private fun navigateToEditEntry() {
        val action = EntryDetailFragmentDirections.actionEntryDetailFragmentToAddEditEntryFragment(args.entryId.toString())
        findNavController().navigate(action)
    }
    
    /**
     * Show confirmation dialog for deleting the entry.
     */
    private fun showDeleteConfirmation() {
        val entry = viewModel.entry.value ?: return
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete '${entry.title}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteEntry()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
