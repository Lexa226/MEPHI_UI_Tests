package ru.mephi.ui.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public final class ExploreScreen extends Screen {
    private static final By EXPLORE = id("nav_tab_explore");
    private static final By SEARCH_BAR = id("search_container");
    private static final By SEARCH_TAB = id("nav_tab_search");
    private static final By EMPTY_HISTORY = id("history_empty_title");
    private static final By SAVED = id("nav_tab_reading_lists");

    ExploreScreen(AndroidDriver driver) {
        super(driver);
        visible(EXPLORE);
    }

    public boolean searchAvailable() {
        return visible(SEARCH_BAR).isEnabled();
    }

    public SearchScreen openSearch() {
        tap(SEARCH_BAR);
        return new SearchScreen(driver);
    }

    public String openHistory() {
        tap(SEARCH_TAB);
        return visible(EMPTY_HISTORY).getText();
    }

    public void returnToExplore() {
        tap(EXPLORE);
        visible(id("feed_view"));
    }

    public ReadingListsScreen openSaved() {
        tap(SAVED);
        return new ReadingListsScreen(driver);
    }
}
