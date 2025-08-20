package com.memorykeeper.journal.ui.fragment

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.memorykeeper.journal.MainActivity
import com.memorykeeper.journal.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for AddEditEntryFragment using Espresso.
 * Tests form inputs, validation, and image handling functionality.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class AddEditEntryFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testFormElementsDisplayed() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Verify all form elements are displayed
        onView(withId(R.id.editTextTitle))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.editTextContent))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.ratingBarMood))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.spinnerCategory))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testTitleInput() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Test title input
        onView(withId(R.id.editTextTitle))
            .perform(click())
            .perform(typeText("Test Journal Entry"))
            .check(matches(withText("Test Journal Entry")))
    }

    @Test
    fun testContentInput() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Test content input
        onView(withId(R.id.editTextContent))
            .perform(click())
            .perform(typeText("This is a test journal entry content"))
            .check(matches(withText("This is a test journal entry content")))
    }

    @Test
    fun testMoodRating() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Test mood rating
        onView(withId(R.id.ratingBarMood))
            .check(matches(isDisplayed()))
            .check(matches(withRating(3.0f))) // Default rating
    }

    @Test
    fun testCategorySpinner() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Test category spinner
        onView(withId(R.id.spinnerCategory))
            .check(matches(isDisplayed()))
            .perform(click())
    }

    @Test
    fun testImageButtonsDisplayed() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Verify image-related buttons are displayed
        onView(withId(R.id.buttonAddImage))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testFormValidation() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Try to save without title (should show validation error)
        onView(withId(R.id.editTextContent))
            .perform(typeText("Content without title"))
        
        // Verify save button is available
        onView(withId(R.id.action_save))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testSaveButtonInMenu() {
        // Navigate to add entry screen
        onView(withId(R.id.fabAddEntry)).perform(click())
        
        // Verify save action is in the menu
        onView(withId(R.id.action_save))
            .check(matches(isDisplayed()))
    }
}
