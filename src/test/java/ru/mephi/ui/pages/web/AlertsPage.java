package ru.mephi.ui.pages.web;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import static org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent;

public final class AlertsPage extends WebPage {
    private static final By CONFIRM = By.cssSelector("button[onclick='jsConfirm()']");
    private static final By PROMPT = By.cssSelector("button[onclick='jsPrompt()']");
    private static final By RESULT = By.id("result");

    AlertsPage(WebDriver driver) {
        super(driver);
    }

    public void cancelConfirmation() {
        click(CONFIRM);
        wait.until(alertIsPresent()).dismiss();
    }

    public void submitPrompt(String value) {
        click(PROMPT);
        Alert prompt = wait.until(alertIsPresent());
        prompt.sendKeys(value);
        prompt.accept();
    }

    public String result() {
        return visible(RESULT).getText();
    }
}
