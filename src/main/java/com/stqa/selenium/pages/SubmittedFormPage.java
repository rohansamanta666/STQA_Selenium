package com.stqa.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** https://www.selenium.dev/selenium/web/submitted-form.html (reached after submitting the web form) */
public class SubmittedFormPage extends BasePage {

    private final By message = By.id("message");

    public SubmittedFormPage(WebDriver driver) {
        super(driver);
    }

    public String getMessage() {
        return waitVisible(message).getText();
    }
}
