package com.memorykeeper.journal.ui.fragment

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.memorykeeper.journal.R
import com.memorykeeper.journal.databinding.FragmentAddEditEntryBinding
import com.memorykeeper.journal.ui.viewmodel.AddEditEntryViewModel
import com.memorykeeper.journal.ui.viewmodel.AddEditEntryViewModelFactory
import com.memorykeeper.journal.ui.viewmodel.AddEditEntryViewModel.ValidationError
import com.memorykeeper.journal.ui.viewmodel.AddEditEntryViewModel.SaveResult
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fragment for adding new journal entries or editing existing ones.
 * This fragment provides a form interface for creating and modifying journal entries,
 * including text input, mood selection, category selection, and image attachment.
 * It implements proper form validation and follows Material Design guidelines.
 */
class AddEditEntryFragment : Fragment() {
    
    private var _binding: FragmentAddEditEntryBinding? = null
    private val binding get() = _binding!!
    
    private val args: AddEditEntryFragmentArgs by navArgs()
    private val viewModel: AddEditEntryViewModel by viewModels {
        AddEditEntryViewModelFactory(
            (requireActivity() as com.memorykeeper.journal.MainActivity).getRepository()
        )
    }
    
    private var selectedImagePath: String? = null
    
    // Activity result launcher for image selection
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                handleImageSelection(uri)
            }
        }
    }
    
    // Permission launcher for camera access
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            showPermissionDeniedMessage()
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditEntryBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews()
        setupObservers()
        setupMenu()
        
        // Load existing entry if editing
        val argId = args.entryId
        if (!argId.isNullOrEmpty()) {
            viewModel.loadEntry(argId.toLong())
        }
    }
    
    /**
     * Set up the UI views and event listeners.
     */
    private fun setupViews() {
        // Set up mood selection
        binding.ratingBarMood.setOnRatingBarChangeListener { _, rating, _ ->
            viewModel.updateMood(rating.toInt())
        }
        
        // Set up category selection
        val categories = listOf("General", "Personal", "Work", "Travel", "Health", "Creative")
        val categoryAdapter = android.widget.ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = categoryAdapter
        
        binding.spinnerCategory.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.updateCategory(categories[position])
            }
            
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        
        // Set up image selection buttons
        binding.buttonSelectImage.setOnClickListener {
            showImageSourceDialog()
        }
        
        binding.buttonRemoveImage.setOnClickListener {
            removeSelectedImage()
        }
        
        // Set up text change listeners
        binding.editTextTitle.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                viewModel.updateTitle(s?.toString() ?: "")
            }
        })
        
        binding.editTextContent.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                viewModel.updateContent(s?.toString() ?: "")
            }
        })
    }
    
    /**
     * Set up LiveData observers for the ViewModel.
     */
    private fun setupObservers() {
        viewModel.entry.observe(viewLifecycleOwner) { entry ->
            entry?.let { populateForm(it) }
        }
        
        viewModel.isSaving.observe(viewLifecycleOwner) { isSaving ->
            binding.progressBar.visibility = if (isSaving) View.VISIBLE else View.GONE
        }
        
        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is SaveResult.Success -> {
                    Snackbar.make(binding.root, "Entry saved successfully", Snackbar.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is SaveResult.Error -> {
                    Snackbar.make(binding.root, "Error: ${result.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
        
        viewModel.validationErrors.observe(viewLifecycleOwner) { errors ->
            displayValidationErrors(errors)
        }
    }
    
    /**
     * Set up the options menu with save functionality.
     */
    private fun setupMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_add_edit_entry, menu)
            }
            
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_save -> {
                        saveEntry()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
    
    /**
     * Populate the form with existing entry data.
     */
    private fun populateForm(entry: com.memorykeeper.journal.data.JournalEntry) {
        binding.apply {
            editTextTitle.setText(entry.title)
            editTextContent.setText(entry.content)
            ratingBarMood.rating = entry.mood.toFloat()
            
            val categoryPosition = when (entry.category) {
                "General" -> 0
                "Personal" -> 1
                "Work" -> 2
                "Travel" -> 3
                "Health" -> 4
                "Creative" -> 5
                else -> 0
            }
            spinnerCategory.setSelection(categoryPosition)
            
            // Handle image
            if (entry.imagePath != null) {
                selectedImagePath = entry.imagePath
                displaySelectedImage(entry.imagePath)
                viewModel.updateImagePath(entry.imagePath)
            }
        }
    }
    
    /**
     * Show dialog for selecting image source (camera or gallery).
     */
    private fun showImageSourceDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Select Image Source")
            .setItems(arrayOf("Camera", "Gallery")) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> openGallery()
                }
            }
            .show()
    }
    
    /**
     * Check camera permission before opening camera.
     */
    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showPermissionRationaleDialog()
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    /**
     * Open the camera to take a photo.
     */
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        imagePickerLauncher.launch(intent)
    }
    
    /**
     * Open the gallery to select an image.
     */
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    /**
     * Handle the selected image from camera or gallery.
     */
    private fun handleImageSelection(uri: Uri) {
        try {
            // Copy the image to app's private directory
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val fileName = "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.jpg"
            val file = File(requireContext().filesDir, fileName)
            
            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            selectedImagePath = file.absolutePath
            displaySelectedImage(file.absolutePath)
            viewModel.updateImagePath(file.absolutePath)
            
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Error loading image: ${e.message}", Snackbar.LENGTH_LONG).show()
        }
    }
    
    /**
     * Display the selected image in the UI.
     */
    private fun displaySelectedImage(imagePath: String) {
        binding.apply {
            imageSelected.visibility = View.VISIBLE
            buttonRemoveImage.visibility = View.VISIBLE
            buttonSelectImage.text = "Change Image"
            
            com.bumptech.glide.Glide.with(this@AddEditEntryFragment)
                .load(imagePath)
                .centerCrop()
                .into(imageSelected)
        }
    }
    
    /**
     * Remove the selected image.
     */
    private fun removeSelectedImage() {
        selectedImagePath = null
        binding.apply {
            imageSelected.visibility = View.GONE
            buttonRemoveImage.visibility = View.GONE
            buttonSelectImage.text = "Add Image"
        }
        viewModel.updateImagePath(null)
    }
    
    /**
     * Save the current entry.
     */
    private fun saveEntry() {
        viewModel.saveEntry()
    }
    
    /**
     * Display validation errors to the user.
     */
    private fun displayValidationErrors(errors: List<ValidationError>) {
        val errorMessages = errors.map { error ->
            when (error) {
                ValidationError.TITLE_EMPTY -> "Title is required"
                ValidationError.CONTENT_EMPTY -> "Content is required"
                ValidationError.TITLE_TOO_LONG -> "Title is too long (max 100 characters)"
                ValidationError.CONTENT_TOO_LONG -> "Content is too long (max 10,000 characters)"
            }
        }
        
        if (errorMessages.isNotEmpty()) {
            val errorText = errorMessages.joinToString("\n")
            Snackbar.make(binding.root, errorText, Snackbar.LENGTH_LONG).show()
        }
    }
    
    /**
     * Show permission rationale dialog.
     */
    private fun showPermissionRationaleDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Camera Permission Required")
            .setMessage("This app needs camera access to take photos for your journal entries.")
            .setPositiveButton("Grant Permission") { _, _ ->
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Show message when permission is denied.
     */
    private fun showPermissionDeniedMessage() {
        Snackbar.make(
            binding.root,
            "Camera permission is required to take photos",
            Snackbar.LENGTH_LONG
        ).show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
