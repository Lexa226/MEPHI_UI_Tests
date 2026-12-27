package ru.mephi.ui.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;

public final class OnboardingScreen extends Screen {
    private static final By TITLE = id("primaryTextView");
    private static final By NEXT = id("fragment_onboarding_forward_button");
    private static final By SKIP = id("fragment_onboarding_skip_button");
    private static final By DONE = id("fragment_onboarding_done_button");

    public OnboardingScreen(AndroidDriver driver) {
        super(driver);
        visible(SKIP);
    }

    public String nextTitle() {
        String previous = visible(TITLE).getText();
        tap(NEXT);
        // У всех слайдов один resource-id. Ждём смены текста после перелистывания.
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            String title = d.findElement(TITLE).getText();
            return title.isBlank() || previous.equals(title) ? null : title;
        });
    }

    public ExploreScreen finish() {
        tap(DONE);
        return new ExploreScreen(driver);
    }

    public ExploreScreen skip() {
        tap(SKIP);
        return new ExploreScreen(driver);
    }
}
