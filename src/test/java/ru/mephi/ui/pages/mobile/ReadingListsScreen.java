package ru.mephi.ui.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class ReadingListsScreen extends Screen {
    private static final By MENU = id("menu_overflow_button");
    private static final By CREATE_LIST = id("reading_lists_overflow_create_new_list");
    private static final By NAME = id("text_input");
    private static final By CONFIRM = AppiumBy.id("android:id/button1");
    private static final By LIST_TITLE = id("item_title");

    ReadingListsScreen(AndroidDriver driver) {
        super(driver);
    }

    public void startNewList() {
        tap(MENU);
        tap(CREATE_LIST);
        visible(NAME).clear();
    }

    public boolean canSave() {
        return visible(CONFIRM).isEnabled();
    }

    public void enterName(String title) {
        visible(NAME).sendKeys(title);
    }

    public void save() {
        tap(CONFIRM);
    }

    public String createdListTitle() {
        return wait.until(d -> d.findElements(LIST_TITLE).stream()
                .map(WebElement::getText)
                .filter(title -> !title.isBlank() && !title.equals("Saved"))
                .findFirst().orElse(null));
    }
}
