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
 * UI tests for JournalListFragment using Espresso.
 * Tests search functionality, filtering, and list interactions.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class JournalListFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testSearchBarDisplayed() {
        // Verify search bar is visible
        onView(withId(R.id.searchLayout))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testSearchFunctionality() {
        // Test search input
        onView(withId(R.id.searchView))
            .perform(click())
            .perform(typeText("test entry"))
            .check(matches(withText("test entry")))
    }

    @Test
    fun testFilterChipsDisplayed() {
        // Verify filter chips are visible
        onView(withId(R.id.chipGroupFilters))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testRecyclerViewDisplayed() {
        // Verify RecyclerView is visible
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testEmptyStateDisplayed() {
        // Verify empty state is visible when no entries
        onView(withId(R.id.emptyState))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testFloatingActionButtonClickable() {
        // Verify FAB is clickable
        onView(withId(R.id.fabAddEntry))
            .check(matches(isClickable()))
    }

    @Test
    fun testSearchIconDisplayed() {
        // Verify search icon is visible in search bar
        onView(withId(R.id.searchLayout))
            .check(matches(hasDescendant(withId(R.id.searchView))))
    }
}
