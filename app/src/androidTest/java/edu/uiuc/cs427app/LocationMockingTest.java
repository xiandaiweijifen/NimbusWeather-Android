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
public class LocationMockingTest {
    // use intent to launch MapActivity w/location data
    private Intent getIntentForCity(String city, double latitude, double longitude) {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, MapActivity.class);
        intent.putExtra("city", city);
        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);
        return intent;
    }
}
