package ru.mephi.ui.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.net.URI;

public final class DropdownPage extends WebPage {
    private static final By HEADING = By.cssSelector("#content h3");
    private static final By DROPDOWN = By.id("dropdown");

    DropdownPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public void select(String label) {
        new Select(visible(DROPDOWN)).selectByVisibleText(label);
    }

    public String selectedValue() {
        return visible(DROPDOWN).getDomProperty("value");
    }
}
