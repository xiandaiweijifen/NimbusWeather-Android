package edu.uiuc.cs427app;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.matcher.BoundedMatcher;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyString;

@RunWith(AndroidJUnit4.class)
public class WeatherInsightsActivityTest {

    private ActivityScenario<WeatherInsightsActivity> scenario;
    // Wait time, adjust based on network conditions
    private static final long WAIT_MS = 5000;

    @Before
    public void setUp() {
        Intent intent = new Intent(
                InstrumentationRegistry.getInstrumentation().getTargetContext(),
                WeatherInsightsActivity.class);
        intent.putExtra("weatherInfo", "Sunny, 25°C");
        scenario = ActivityScenario.launch(intent);
    }

    @After
    public void tearDown() {
        scenario.close();
    }

    @Test
    public void testQuestionsAreGenerated() throws InterruptedException {
        Thread.sleep(WAIT_MS);
        // Verify the container has at least one Button child
        onView(withId(R.id.questions_container))
                .check(matches(hasChildOfType(Button.class)));
    }

    @Test
    public void testClickFirstQuestionShowsAnswer() throws InterruptedException {
        Thread.sleep(WAIT_MS);
        // Click the first button (index 0)
        onView(childAtPosition(withId(R.id.questions_container), 0))
                .perform(click());
        Thread.sleep(WAIT_MS);
        // Assert the answer text is not empty
        onView(withId(R.id.answer_text))
                .check(matches(not(withText(isEmptyString()))));
    }

    @Test
    public void testClickSecondQuestionShowsAnswer() throws InterruptedException {
        Thread.sleep(WAIT_MS);
        // Click the second button (index 1)
        onView(childAtPosition(withId(R.id.questions_container), 1))
                .perform(click());
        Thread.sleep(WAIT_MS);
        onView(withId(R.id.answer_text))
                .check(matches(not(withText(isEmptyString()))));
    }

    @Test
    public void testClickThirdQuestionShowsAnswer() throws InterruptedException {
        Thread.sleep(WAIT_MS);
        // Click the third button (index 2)
        onView(childAtPosition(withId(R.id.questions_container), 2))
                .perform(click());
        Thread.sleep(WAIT_MS);
        onView(withId(R.id.answer_text))
                .check(matches(not(withText(isEmptyString()))));
    }

    // Matcher: verify ViewGroup has at least one child of the specified type
    private static Matcher<View> hasChildOfType(final Class<?> cls) {
        return new BoundedMatcher<View, ViewGroup>(ViewGroup.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("has at least one child of type " + cls.getSimpleName());
            }
            @Override
            protected boolean matchesSafely(ViewGroup parent) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    if (cls.isInstance(parent.getChildAt(i))) {
                        return true;
                    }
                }
                return false;
            }
        };
    }

    // Matcher: match the child at the given position in the parent ViewGroup
    private static Matcher<View> childAtPosition(
            final Matcher<View> parentMatcher,
            final int position) {
        return new BoundedMatcher<View, View>(View.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("child at position " + position + " in parent ");
                parentMatcher.describeTo(description);
            }
            @Override
            protected boolean matchesSafely(View view) {
                if (!(view.getParent() instanceof ViewGroup)) {
                    return false;
                }
                ViewGroup parent = (ViewGroup) view.getParent();
                return parentMatcher.matches(parent)
                        && parent.getChildAt(position).equals(view);
            }
        };
    }
}
