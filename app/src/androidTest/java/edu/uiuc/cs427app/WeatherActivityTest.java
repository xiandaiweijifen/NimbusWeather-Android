package edu.uiuc.cs427app;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import android.content.Intent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.platform.app.InstrumentationRegistry;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertNotNull;

@RunWith(AndroidJUnit4.class)
public class WeatherActivityTest {

    private ActivityScenario<WeatherActivity> scenario;

    // Closes the activity scenario.
    @After
    public void tearDown() {
        if (scenario != null) {
            scenario.close();
        }
    }

    // To launch weather activity intent with given params.
    private void launchIntent(String city, double lat, double lng, String username) {
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), WeatherActivity.class);
        intent.putExtra("city", city);
        intent.putExtra("latitude", lat);
        intent.putExtra("longitude", lng);
        intent.putExtra("username", username);
        scenario = ActivityScenario.launch(intent);
    }

    // Test for displaying Weather for Chicago
    @Test
    public void testWeatherDisplayForChicago() throws Exception {
        // Launch activity with Chicago coordinates
        launchIntent("Chicago, Illinois, United States", 41.8781, -87.6298, "testuser");
        // Making use of an array to hold JSONObject of weather data and string array to hold weather icon
        long startTime = System.currentTimeMillis();
        final JSONObject[] actualWeatherData = {null};
        final String[] expectedWeatherIcon = {null};

        // Wait for 5 seconds for actual weather to be loaded.
        while (actualWeatherData[0] == null && (System.currentTimeMillis() - startTime) < 3000) {
            scenario.onActivity(activity -> {
                try {
                    actualWeatherData[0] = activity.getLastWeatherData();
                    if (actualWeatherData[0] != null) {
                        // extracting the weather icon from weather data
                        int weatherIconId = actualWeatherData[0].getInt("WeatherIcon");
                        expectedWeatherIcon[0] = activity.getWeatherIcon(weatherIconId);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Error while getting data for Chicago", e);
                }
            });
        }

        // To assert that the weather data was retrieved.
        assertNotNull("Weather data should not be null for Chicago", actualWeatherData[0]);

        // Extracting the Fields from json object
        try {
            // To extract date and time (parsing the accuweather date and time according to local time)
            String dateTimeStr = actualWeatherData[0].getString("LocalObservationDateTime");
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault());
            isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = isoFormat.parse(dateTimeStr);
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault());
            displayFormat.setTimeZone(TimeZone.getTimeZone("America/Chicago"));
            String expectedDateTime = displayFormat.format(date);

            // To extract the temp.
            double temperature = actualWeatherData[0].getJSONObject("Temperature").getJSONObject("Imperial").getDouble("Value");
            String expectedTemperature = String.format(Locale.getDefault(), "%.1f°F", temperature);

            // To extract Weather
            String expectedWeather = actualWeatherData[0].getString("WeatherText");

            // To extract humidity
            int humidity = actualWeatherData[0].getInt("RelativeHumidity");
            String expectedHumidity = String.format(Locale.getDefault(), "%d%%", humidity);

            // To extract wind speed
            double windSpeed = actualWeatherData[0].getJSONObject("Wind").getJSONObject("Speed").getJSONObject("Imperial").getDouble("Value");
            String expectedWindSpeed = String.format(Locale.getDefault(), "%.1f mph", windSpeed);

            // Comparing extracted data values with data that is being displayed.
            Thread.sleep(500);
            onView(withId(R.id.cityname)).check(matches(withText("Chicago, Illinois, United States")));
            Thread.sleep(500);
            onView(withId(R.id.date)).check(matches(withText(expectedDateTime)));
            Thread.sleep(500);
            onView(withId(R.id.temperature)).check(matches(withText(expectedTemperature)));
            Thread.sleep(500);
            onView(withId(R.id.weather)).check(matches(withText(expectedWeather)));
            Thread.sleep(500);
            onView(withId(R.id.humidity)).check(matches(withText(expectedHumidity)));
            Thread.sleep(500);
            onView(withId(R.id.wind)).check(matches(withText(expectedWindSpeed)));
            Thread.sleep(500);
            onView(withId(R.id.weatherIcon)).check(matches(withText(expectedWeatherIcon[0])));
            Thread.sleep(1000);
        } catch (Exception e) {
            throw new RuntimeException("Error comparing weather data for Chicago", e);
        }
    }

    // Test for displaying Weather for New York
    @Test
    public void testWeatherDisplayNewYork() throws Exception {
        // Launch activity with Chicago coordinates
        launchIntent("New York, New York, United States", 40.7128, -74.0060, "testuser");
        // Making use of an array to hold JSONObject of weather data and string array to hold weather icon
        long startTime = System.currentTimeMillis();
        final JSONObject[] actualWeatherData = {null};
        final String[] expectedWeatherIcon = {null};

        // Wait for 5 seconds for actual weather to be loaded.
        while (actualWeatherData[0] == null && (System.currentTimeMillis() - startTime) < 3000) {
            scenario.onActivity(activity -> {
                try {
                    actualWeatherData[0] = activity.getLastWeatherData();
                    if (actualWeatherData[0] != null) {
                        int weatherIconId = actualWeatherData[0].getInt("WeatherIcon");
                        expectedWeatherIcon[0] = activity.getWeatherIcon(weatherIconId);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Error while getting data for New York", e);
                }
            });
        }
        // To assert that the weather data was retrieved.
        assertNotNull("Weather data should not be null for New York", actualWeatherData[0]);

        // Extract fields from JSON
        try {
            // To extract date and time (parsing the accuweather date and time according to local time)
            String dateTimeStr = actualWeatherData[0].getString("LocalObservationDateTime");
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault());
            // isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            // Date date = isoFormat.parse(dateTimeStr);
            // SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault());
            // displayFormat.setTimeZone(TimeZone.getDefault());
            // Xixiang: the above causes error. We use the city's own offset
            TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault());
            displayFormat.setTimeZone(nyZone);
            Date date = isoFormat.parse(dateTimeStr);
            String expectedDateTime = displayFormat.format(date);

            // To extract the temp.
            double temperature = actualWeatherData[0].getJSONObject("Temperature").getJSONObject("Imperial").getDouble("Value");
            String expectedTemperature = String.format(Locale.getDefault(), "%.1f°F", temperature);

            // To extract Weather
            String expectedWeather = actualWeatherData[0].getString("WeatherText");

            // To extract humidity
            int humidity = actualWeatherData[0].getInt("RelativeHumidity");
            String expectedHumidity = String.format(Locale.getDefault(), "%d%%", humidity);

            // To extract wind speed
            double windSpeed = actualWeatherData[0].getJSONObject("Wind").getJSONObject("Speed").getJSONObject("Imperial").getDouble("Value");
            String expectedWindSpeed = String.format(Locale.getDefault(), "%.1f mph", windSpeed);

            // Comparing extracted data values with data that is being displayed.
            onView(withId(R.id.cityname)).check(matches(withText("New York, New York, United States")));
            Thread.sleep(500);
            onView(withId(R.id.date)).check(matches(withText(expectedDateTime)));
            Thread.sleep(500);
            onView(withId(R.id.temperature)).check(matches(withText(expectedTemperature)));
            Thread.sleep(500);
            onView(withId(R.id.weather)).check(matches(withText(expectedWeather)));
            Thread.sleep(500);
            onView(withId(R.id.humidity)).check(matches(withText(expectedHumidity)));
            Thread.sleep(500);
            onView(withId(R.id.wind)).check(matches(withText(expectedWindSpeed)));
            Thread.sleep(500);
            onView(withId(R.id.weatherIcon)).check(matches(withText(expectedWeatherIcon[0])));
            Thread.sleep(1000);
        } catch (Exception e) {
            throw new RuntimeException("Error comparing weather data for New York", e);
        }
    }
}