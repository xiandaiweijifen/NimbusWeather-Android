package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.widget.Toast;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.intent.VerificationModes;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import static org.junit.Assert.assertEquals;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.intent.VerificationModes.times;


@RunWith(AndroidJUnit4.class)
public class LogOffTest {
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
    public void logOffTest() throws InterruptedException{
        // creating a new account with username as testuser and password as pwd
        Account account = new Account ("testuser", ACCOUNT_TYPE);
        accountManager.addAccountExplicitly(account, "pwd", null);

        // Launching the login activity class
        ActivityScenario.launch(LoginActivity.class);
        Thread.sleep(2000);

        // ensuring the username is entered as testuser
        onView(withId(R.id.editTextUsername)).perform(replaceText("testuser"));
        Thread.sleep(2000);

        // ensuring the password is entered as pwd
        onView(withId(R.id.editTextPassword)).perform(replaceText("pwd"));
        Thread.sleep(2000);

        //ensuring the login button is clicked
        onView(withId(R.id.buttonLogin)).perform(click());
        Thread.sleep(2000);

        // ensuring main activity is launched and the logout button is visible.
        intended(hasComponent(MainActivity.class.getName()));
        onView(withId(R.id.buttonLogout)).check(matches(isDisplayed()));

        // Logout action performed.
        onView(withId(R.id.buttonLogout)).perform(click());
        Thread.sleep(2000);

        // To check if the username is the displayed correctly
        // Xixiang: the original assertion is too strict, I add the times(2) to allow 2 intents
        // this is necessary when creating the JaCoCo report
        intended(hasComponent(LoginActivity.class.getName()), times(2));
        onView(withId(R.id.editTextUsername)).check(matches(isDisplayed()));

        // ensuring the account created is still present after logging out.
        checkUserStillExists("testuser");


    }

    /**
     *
     * @param username
     */
    // To ensure that the account created still exists after logout.
    private void checkUserStillExists (String username){
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        int accountCount = 0;
        for (Account acc : accounts) {
            if (acc.name.equals(username)) {
                accountCount++;
            }
        }
        assertEquals("The account still exists in AccountManager after logout", 1, accountCount);
    }
}
