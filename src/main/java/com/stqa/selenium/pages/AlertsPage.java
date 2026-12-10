package com.stqa.selenium.pages;

import com.stqa.selenium.utils.LoggerUtil;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** https://www.selenium.dev/documentation/webdriver/interactions/alerts/ */
public class AlertsPage extends BasePage {

    public static final String URL = "https://www.selenium.dev/documentation/webdriver/interactions/alerts/";
    public static final String EXPECTED_ALERT_TEXT = "Sample alert";

    private final By exampleAlertLink = By.linkText("See an example alert");

    public AlertsPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
        LoggerUtil.get().info("Opened alerts documentation page: {}", URL);
    }

    public void triggerAlert() {
        waitClickable(exampleAlertLink).click();
        LoggerUtil.get().info("Clicked the 'See an example alert' link");
    }

    public String getAlertText() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        return alert.getText();
    }

    public void acceptAlert() {
        driver.switchTo().alert().accept();
        LoggerUtil.get().info("Accepted the alert");
    }
}
