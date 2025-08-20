package com.memorykeeper.journal

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
import com.memorykeeper.journal.data.JournalDatabase
import com.memorykeeper.journal.data.repository.JournalRepository
import com.memorykeeper.journal.databinding.ActivityMainBinding
import com.memorykeeper.journal.ui.viewmodel.JournalListViewModel
import com.memorykeeper.journal.ui.viewmodel.JournalListViewModelFactory

/**
 * Main activity for the MemoryKeeper journal application.
 * This activity serves as the main entry point and hosts the navigation
 * between different screens of the app. It follows Material Design guidelines
 * and implements proper lifecycle management.
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: JournalListViewModel
    private lateinit var repository: JournalRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize view binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Set up the toolbar
        setSupportActionBar(binding.toolbar)
        
        // Initialize the database and repository
        val database = JournalDatabase.getDatabase(this)
        repository = JournalRepository(database.journalEntryDao())
        
        // Create ViewModel with factory
        val factory = JournalListViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[JournalListViewModel::class.java]
        
        // Set up navigation
        setupNavigation()
        
        // Set up action bar with navigation controller
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        setupActionBarWithNavController(navController)
    }

    fun getRepository(): JournalRepository = repository
    
    /**
     * Set up the navigation components and fragments.
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Set up the bottom navigation if needed
        // binding.bottomNavigation.setupWithNavController(navController)
        
        // Set up navigation graph
        navController.setGraph(R.navigation.nav_graph)
    }
    
    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
    
    /**
     * Handle back button press.
     */
    override fun onBackPressed() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        if (navController.currentDestination?.id == R.id.journalListFragment) {
            // If we're at the main list, exit the app
            finish()
        } else {
            // Otherwise, navigate back
            super.onBackPressed()
        }
    }
}
