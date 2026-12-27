package ru.mephi.ui.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.mephi.ui.config.Config;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

abstract class Screen {
    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    Screen(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Config.timeout("mobile.timeout"));
    }

    protected static By id(String name) {
        return AppiumBy.id(Config.get("android.package") + ":id/" + name);
    }

    protected WebElement visible(By locator) {
        return awaitElement(visibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        awaitElement(elementToBeClickable(locator)).click();
    }

    private WebElement awaitElement(ExpectedCondition<WebElement> condition) {
        return wait.withMessage(condition.toString()).until(d -> {
            try {
                return condition.apply(d);
            } catch (WebDriverException e) {
                // На смене Activity у UiAutomator2 временно нет дерева нового окна.
                if (e.getMessage().contains("waiting for the root AccessibilityNodeInfo")) {
                    return null;
                }
                throw e;
            }
        });
    }
}
