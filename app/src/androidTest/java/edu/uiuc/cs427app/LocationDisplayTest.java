package edu.uiuc.cs427app;

// Espresso and Android testing
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.content.Intent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;

// run Espresso instrumented tests on device emulator
@RunWith(AndroidJUnit4.class)
public class LocationDisplayTest {

    // use intent to launch MapActivity w/location data
    private Intent getIntentForCity(String city, double latitude, double longitude) {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, MapActivity.class);
        intent.putExtra("city", city);
        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);
        return intent;
    }

    // test 1: Chicago location data
    @Test
    public void testChicagoLocationDisplay() throws InterruptedException {
        Intent chicagoIntent = getIntentForCity("Chicago", 41.8781, -87.6298);
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(chicagoIntent)) {
            Thread.sleep(2000);
            onView(withId(R.id.city_name)).check(matches(withText("City: Chicago")));
            Thread.sleep(2000);
            onView(withId(R.id.latitude)).check(matches(withText("Latitude: 41.8781")));
            Thread.sleep(2000);
            onView(withId(R.id.longitude)).check(matches(withText("Longitude: -87.6298")));
        }
    }

    // test 2: Champaign location data
    @Test
    public void testChampaignLocationDisplay() throws InterruptedException {
        Intent champaignIntent = getIntentForCity("Champaign", 40.1164, -88.2434);
        try (ActivityScenario<MapActivity> scenario = ActivityScenario.launch(champaignIntent)) {
            Thread.sleep(2000);
            onView(withId(R.id.city_name)).check(matches(withText("City: Champaign")));
            Thread.sleep(2000);
            onView(withId(R.id.latitude)).check(matches(withText("Latitude: 40.1164")));
            Thread.sleep(2000);
            onView(withId(R.id.longitude)).check(matches(withText("Longitude: -88.2434")));
        }
    }
}




