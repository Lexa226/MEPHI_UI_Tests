package ru.mephi.ui.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import ru.mephi.ui.config.Config;

import java.util.List;

public final class HomePage extends WebPage {
    private static final By FILTER = By.id("example-filter");
    private static final By EMPTY_MESSAGE = By.id("example-filter-empty");
    private static final By RESULTS = By.cssSelector("#content li:not([hidden]) > a");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(Config.get("web.url"));
        visible(FILTER);
    }

    public void filter(String query) {
        visible(FILTER).sendKeys(query);
    }

    public void clearFilter() {
        WebElement input = visible(FILTER);
        input.sendKeys(Keys.HOME, Keys.chord(Keys.SHIFT, Keys.END), Keys.BACK_SPACE);
    }

    public List<String> examples() {
        return driver.findElements(RESULTS).stream().map(WebElement::getText).toList();
    }

    public String noMatchesMessage() {
        return visible(EMPTY_MESSAGE).getText();
    }

    public DropdownPage openDropdown() {
        click(By.linkText("Dropdown"));
        return new DropdownPage(driver);
    }

    public DynamicControlsPage openControls() {
        click(By.linkText("Dynamic Controls"));
        return new DynamicControlsPage(driver);
    }

    public AlertsPage openAlerts() {
        click(By.linkText("JavaScript Alerts"));
        return new AlertsPage(driver);
    }
}
