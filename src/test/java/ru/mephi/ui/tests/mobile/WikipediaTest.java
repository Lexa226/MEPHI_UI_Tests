package ru.mephi.ui.tests.mobile;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ru.mephi.ui.config.Config;
import ru.mephi.ui.pages.mobile.ExploreScreen;
import ru.mephi.ui.pages.mobile.OnboardingScreen;
import ru.mephi.ui.pages.mobile.ReadingListsScreen;
import ru.mephi.ui.pages.mobile.SearchScreen;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

import static org.testng.Assert.*;

public class WikipediaTest {
    private final String appPackage = Config.get("android.package");
    private AndroidDriver driver;
    private OnboardingScreen onboarding;

    @BeforeClass
    public void connectToEmulator() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setUdid(Config.get("android.udid"))
                .setAppPackage(appPackage)
                .setAppActivity(Config.get("android.activity"))
                .setAdbExecTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerInstallTimeout(Duration.ofSeconds(180))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(180))
                .setNoReset(true);
        options.setCapability("appium:autoLaunch", false);
        options.setCapability("appium:settings[waitForIdleTimeout]", 1500);
        options.setCapability("appium:shouldTerminateApp", true);

        AppiumClientConfig client = AppiumClientConfig.defaultConfig()
                .baseUri(URI.create(Config.get("appium.url")))
                .readTimeout(Duration.ofMinutes(8));
        driver = new AndroidDriver(client, options);
    }

    @BeforeMethod
    public void startWithEmptyProfile() {
        driver.terminateApp(appPackage);
        driver.executeScript("mobile: clearApp", Map.of("appId", appPackage));
        driver.executeScript("mobile: startActivity", Map.of(
                "wait", true,
                "component", appPackage + "/" + Config.get("android.activity"),
                "action", "android.intent.action.MAIN",
                "categories", "android.intent.category.LAUNCHER"));
        onboarding = new OnboardingScreen(driver);
    }

    @AfterClass(alwaysRun = true)
    public void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void firstLaunchLeadsToExplore() {
        assertEquals(onboarding.nextTitle(), "New ways to explore");
        assertEquals(onboarding.nextTitle(), "Reading lists with sync");
        assertEquals(onboarding.nextTitle(), "Data & Privacy");
        assertTrue(onboarding.finish().searchAvailable(), "После знакомства с приложением поиск недоступен");
    }

    @Test
    public void clearedQueryDoesNotAffectNextSearch() {
        SearchScreen search = onboarding.skip().openSearch();
        search.type("Mars");
        assertEquals(search.queryText(), "Mars");
        search.clearQuery();
        search.type("Jupiter");
        assertEquals(search.queryText(), "Jupiter", "В поле осталась часть первого запроса");
    }

    @Test
    public void newProfileHasNoViewedArticles() {
        ExploreScreen explore = onboarding.skip();
        assertEquals(explore.openHistory(), "No recently viewed articles");
        explore.returnToExplore();
        assertTrue(explore.searchAvailable(), "При возврате на главный экран пропала строка поиска");
    }

    @Test
    public void readingListRequiresNameAndTrimsSpaces() {
        ReadingListsScreen lists = onboarding.skip().openSaved();
        lists.startNewList();
        assertFalse(lists.canSave(), "Можно сохранить список без названия");
        lists.enterName("  Astronomy  ");
        lists.save();
        assertEquals(lists.createdListTitle(), "Astronomy");
    }
}
