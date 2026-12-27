package ru.mephi.ui.tests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.mephi.ui.config.Config;
import ru.mephi.ui.pages.web.AlertsPage;
import ru.mephi.ui.pages.web.DropdownPage;
import ru.mephi.ui.pages.web.DynamicControlsPage;
import ru.mephi.ui.pages.web.HomePage;

import java.util.List;

import static org.testng.Assert.*;

public class InternetTest {
    private WebDriver driver;
    private HomePage home;

    @BeforeMethod
    public void openSite() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(Config.get("headless"))) {
            options.addArguments("--headless=new");
        }
        if (!Config.get("chrome.binary").isBlank()) {
            options.setBinary(Config.get("chrome.binary"));
        }
        driver = new ChromeDriver(options);
        home = new HomePage(driver);
        home.open();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @DataProvider
    public Object[][] queries() {
        return new Object[][] {
                {"dynamic controls", "Dynamic Controls"},
                {"ALERTS javascript", "JavaScript Alerts"}
        };
    }

    @Test(dataProvider = "queries")
    public void filterFindsExampleByWords(String query, String expected) {
        home.filter(query);
        assertEquals(home.examples(), List.of(expected), "Результаты фильтра по словам");
    }

    @Test
    public void clearingUnmatchedQueryRestoresExamples() {
        List<String> initial = home.examples();
        assertTrue(initial.contains("Dropdown"), "Исходный список не загрузился");
        home.filter("no-such-example-9417");
        assertTrue(home.examples().isEmpty(), "По вымышленному названию нашлись примеры");
        assertEquals(home.noMatchesMessage(), "No examples match.");
        home.clearFilter();
        assertEquals(home.examples(), initial, "После очистки часть примеров пропала");
    }

    @Test
    public void dropdownLinkOpensCorrectPage() {
        DropdownPage dropdown = home.openDropdown();
        assertEquals(dropdown.heading(), "Dropdown List");
        assertEquals(dropdown.path(), "/dropdown");
    }

    @Test
    public void dropdownReplacesPreviousSelection() {
        DropdownPage dropdown = home.openDropdown();
        assertEquals(dropdown.selectedValue(), "");
        dropdown.select("Option 2");
        assertEquals(dropdown.selectedValue(), "2");
        dropdown.select("Option 1");
        assertEquals(dropdown.selectedValue(), "1");
    }

    @Test
    public void disabledFieldRetainsEnteredText() {
        DynamicControlsPage controls = home.openControls();
        assertFalse(controls.inputEnabled(), "Поле изначально доступно для ввода");
        controls.enableAndType("TestNG 17");
        assertEquals(controls.inputValue(), "TestNG 17");
        controls.disableInput();
        assertFalse(controls.inputEnabled());
        assertEquals(controls.inputValue(), "TestNG 17", "Блокировка сбросила значение");
    }

    @Test
    public void restoredCheckboxCanBeSelected() {
        DynamicControlsPage controls = home.openControls();
        controls.removeCheckbox();
        assertFalse(controls.checkboxPresent());
        assertEquals(controls.checkboxMessage(), "It's gone!");
        controls.restoreCheckbox();
        assertEquals(controls.checkboxMessage(), "It's back!");
        assertFalse(controls.checkboxSelected());
        controls.toggleCheckbox();
        assertTrue(controls.checkboxSelected(), "Восстановленный флажок не переключился");
    }

    @Test
    public void cancelIsReportedByPage() {
        AlertsPage alerts = home.openAlerts();
        alerts.cancelConfirmation();
        assertEquals(alerts.result(), "You clicked: Cancel");
    }

    @Test
    public void promptReturnsEnteredText() {
        AlertsPage alerts = home.openAlerts();
        alerts.submitPrompt("Москва 2026");
        assertEquals(alerts.result(), "You entered: Москва 2026");
    }
}
