package com.memorykeeper.journal

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for MainActivity using Espresso.
 * Tests navigation, toolbar setup, and basic app functionality.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testMainActivityLaunches() {
        // Verify the main activity launches successfully
        onView(withId(R.id.toolbar))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.nav_host_fragment))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testToolbarTitle() {
        // Verify toolbar shows correct title
        onView(withText("Journal"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testFloatingActionButtonDisplayed() {
        // Verify FAB is visible on the main screen
        onView(withId(R.id.fabAddEntry))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testNavigationHostSetup() {
        // Verify navigation host fragment is properly configured
        onView(withId(R.id.nav_host_fragment))
            .check(matches(isDisplayed()))
    }
}
