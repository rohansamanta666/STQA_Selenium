package com.stqa.selenium.pages;

import com.stqa.selenium.utils.LoggerUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/** https://www.selenium.dev/selenium/web/web-form.html */
public class WebFormPage extends BasePage {

    public static final String URL = "https://www.selenium.dev/selenium/web/web-form.html";

    private final By textInput = By.id("my-text-id");
    private final By dropdown = By.name("my-select");
    private final By defaultCheckbox = By.id("my-check-2"); // unchecked by default
    private final By submitButton = By.cssSelector("button[type='submit']");

    public WebFormPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
        LoggerUtil.get().info("Opened web form page: {}", URL);
    }

    public WebFormPage enterText(String text) {
        WebElement input = waitVisible(textInput);
        input.clear();
        input.sendKeys(text);
        LoggerUtil.get().info("Entered text '{}' into the text input", text);
        return this;
    }

    public WebFormPage selectDropdownOption(String visibleText) {
        Select select = new Select(waitVisible(dropdown));
        select.selectByVisibleText(visibleText);
        LoggerUtil.get().info("Selected dropdown option '{}'", visibleText);
        return this;
    }

    public String getSelectedDropdownOption() {
        Select select = new Select(waitVisible(dropdown));
        return select.getFirstSelectedOption().getText();
    }

    public WebFormPage checkDefaultCheckbox() {
        WebElement checkbox = waitClickable(defaultCheckbox);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        LoggerUtil.get().info("Checked the initially unchecked checkbox (my-check-2)");
        return this;
    }

    public boolean isDefaultCheckboxSelected() {
        return driver.findElement(defaultCheckbox).isSelected();
    }

    public SubmittedFormPage submit() {
        waitClickable(submitButton).click();
        LoggerUtil.get().info("Submitted the web form");
        return new SubmittedFormPage(driver);
    }
}
