package ru.mephi.ui.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated;

public final class DynamicControlsPage extends WebPage {
    private static final By INPUT = By.cssSelector("#input-example input");
    private static final By TOGGLE_INPUT = By.cssSelector("#input-example button");
    private static final By CHECKBOX = By.cssSelector("#checkbox-example input[type='checkbox']");
    private static final By TOGGLE_CHECKBOX = By.cssSelector("#checkbox-example button");
    private static final By CHECKBOX_MESSAGE = By.cssSelector("#checkbox-example #message");

    DynamicControlsPage(WebDriver driver) {
        super(driver);
    }

    public boolean inputEnabled() {
        return visible(INPUT).isEnabled();
    }

    public void enableAndType(String text) {
        click(TOGGLE_INPUT);
        wait.until(elementToBeClickable(INPUT)).sendKeys(text);
    }

    public void disableInput() {
        click(TOGGLE_INPUT);
        wait.until(d -> !d.findElement(INPUT).isEnabled());
    }

    public String inputValue() {
        return visible(INPUT).getDomProperty("value");
    }

    public void removeCheckbox() {
        visible(CHECKBOX);
        click(TOGGLE_CHECKBOX);
        wait.until(invisibilityOfElementLocated(CHECKBOX));
    }

    public void restoreCheckbox() {
        click(TOGGLE_CHECKBOX);
        visible(CHECKBOX);
    }

    public String checkboxMessage() {
        return visible(CHECKBOX_MESSAGE).getText();
    }

    public boolean checkboxPresent() {
        return !driver.findElements(CHECKBOX).isEmpty();
    }

    public void toggleCheckbox() {
        click(CHECKBOX);
    }

    public boolean checkboxSelected() {
        return visible(CHECKBOX).isSelected();
    }
}
