package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class UserSignUpLoginTest {

    private Context context;
    private AccountManager accountManager;
    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app.account";

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        accountManager = AccountManager.get(context);

        // Clean up existing test accounts
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        for (Account account : accounts) {
            accountManager.removeAccountExplicitly(account);
        }

        Intents.init(); // initialize Espresso-Intents
    }

    @After
    public void tearDown() {
        // Remove accounts created during tests
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        for (Account account : accounts) {
            accountManager.removeAccountExplicitly(account);
        }

        Intents.release(); // release Espresso-Intents
    }

    @Test
    public void testUserRegistrationSuccess() throws InterruptedException {
        ActivityScenario.launch(RegisterActivity.class);

        onView(withId(R.id.editTextUsername)).perform(replaceText("newuser"));
        Thread.sleep(2000);

        onView(withId(R.id.editTextPassword)).perform(replaceText("password123"));
        Thread.sleep(2000);

        onView(withId(R.id.buttonRegister)).perform(click());
        Thread.sleep(2000);

        // Check MainActivity is launched after successful registration
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void testUserLoginSuccess() throws InterruptedException {
        // Set up a pre-existing account for login
        Account account = new Account("testuser", ACCOUNT_TYPE);
        accountManager.addAccountExplicitly(account, "testpassword", null);

        ActivityScenario.launch(LoginActivity.class);
        Thread.sleep(2000);

        onView(withId(R.id.editTextUsername)).perform(replaceText("testuser"));
        Thread.sleep(2000);

        onView(withId(R.id.editTextPassword)).perform(replaceText("testpassword"));
        Thread.sleep(2000);

        onView(withId(R.id.buttonLogin)).perform(click());
        Thread.sleep(2000);

        // Check MainActivity is launched after successful login
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void testUserLoginFailureInvalidCredentials() throws InterruptedException {
        // Set up a valid account
        Account account = new Account("validuser", ACCOUNT_TYPE);
        accountManager.addAccountExplicitly(account, "validpassword", null);

        ActivityScenario.launch(LoginActivity.class);
        Thread.sleep(2000);

        onView(withId(R.id.editTextUsername)).perform(replaceText("validuser"));
        Thread.sleep(2000);

        onView(withId(R.id.editTextPassword)).perform(replaceText("wrongpassword"));
        Thread.sleep(2000);

        onView(withId(R.id.buttonLogin)).perform(click());
        Thread.sleep(2000);

        // Stay on LoginActivity (editTextUsername still displayed)
        onView(withId(R.id.editTextUsername)).check(matches(isDisplayed()));
    }

    @Test
    public void testUserRegistrationEmptyFields() throws InterruptedException {
        ActivityScenario.launch(RegisterActivity.class);
        Thread.sleep(2000);

        // Click register button without entering username/password
        onView(withId(R.id.buttonRegister)).perform(click());
        Thread.sleep(2000);

        // Stay on RegisterActivity (editTextUsername still displayed)
        onView(withId(R.id.editTextUsername)).check(matches(isDisplayed()));
    }

    @Test
    public void testUserLoginEmptyFields() throws InterruptedException {
        ActivityScenario.launch(LoginActivity.class);
        Thread.sleep(2000);

        // Click login button without entering username/password
        onView(withId(R.id.buttonLogin)).perform(click());
        Thread.sleep(2000);

        // Stay on LoginActivity (editTextUsername still displayed)
        onView(withId(R.id.editTextUsername)).check(matches(isDisplayed()));
    }
}
