package ru.mephi.ui.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import static org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated;

public final class SearchScreen extends Screen {
    private static final By QUERY = id("search_src_text");
    private static final By CLEAR = id("search_close_btn");

    SearchScreen(AndroidDriver driver) {
        super(driver);
    }

    public void type(String query) {
        visible(QUERY).sendKeys(query);
        visible(CLEAR);
    }

    public String queryText() {
        return visible(QUERY).getText();
    }

    public void clearQuery() {
        tap(CLEAR);
        wait.until(invisibilityOfElementLocated(CLEAR));
    }
}
