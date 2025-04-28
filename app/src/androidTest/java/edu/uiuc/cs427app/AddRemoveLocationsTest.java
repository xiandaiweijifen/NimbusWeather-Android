package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class AddRemoveLocationsTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityScenarioRule
            = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void checkAddLocation() throws InterruptedException {
        String cityNameSearch = "Seattle";
        String selectedCityName = "Seattle, Washington, United States";

        // First confirm selectedCityName is not present on MainActivity page
        onView(withText(selectedCityName)).check(doesNotExist());

        onView(withId(R.id.buttonAddLocation)).perform(click());
        Thread.sleep(2000);

        onView(withId(R.id.editTextCity)).perform(typeText(cityNameSearch), closeSoftKeyboard());
        Thread.sleep(2000);

        onView(withText("Confirm")).perform(click());
        Thread.sleep(2000);

        // Wait for API call and SelectLocation dialog to open
        onView(withText("Select City")).check(matches(isDisplayed()));

        // Select specific match
        onView(withText(selectedCityName)).perform(click());
        Thread.sleep(2000);

        onView(withText("Confirm")).perform(click());
        Thread.sleep(2000);

        // Confirm that selectedCityName is listed somewhere on MainActivity page
        onView(withText(selectedCityName)).check(matches(isDisplayed()));

    }

    @Test
    public void checkRemoveLocation() throws InterruptedException {
        String cityNameSearch = "Madison";
        String selectedCityName = "Madison, Wisconsin, United States";

        onView(withId(R.id.buttonAddLocation)).perform(click());
        Thread.sleep(2000);

        onView(withId(R.id.editTextCity)).perform(typeText(cityNameSearch), closeSoftKeyboard());
        Thread.sleep(2000);

        onView(withText("Confirm")).perform(click());
        Thread.sleep(2000);

        // Wait for API call and SelectLocation dialog to open
        onView(withText("Select City")).check(matches(isDisplayed()));

        // Select specific match
        onView(withText(selectedCityName)).perform(click());
        Thread.sleep(2000);

        onView(withText("Confirm")).perform(click());
        Thread.sleep(2000);

        // Confirm that selectedCityName is listed somewhere on MainActivity page
        onView(withText(selectedCityName)).check(matches(isDisplayed()));

        onView(withId(R.id.buttonRemoveLocation)).perform(click());
        Thread.sleep(2000);

        // Wait for dialog to open
        onView(withText("Select Locations to Remove")).check(matches(isDisplayed()));

        // Select city to remove
        onView(withText(selectedCityName)).perform(click());
        Thread.sleep(2000);

        onView(withText("Confirm")).perform(click());
        Thread.sleep(2000);

        // Confirm that selectedCityName is not present on MainActivity page
        onView(withText(selectedCityName)).check(doesNotExist());

    }


}
