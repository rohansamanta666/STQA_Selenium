package com.stqa.selenium.tests;

import com.stqa.selenium.pages.DocumentationHomePage;
import com.stqa.selenium.pages.GettingStartedPage;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * SEL-01: homepage -> WebDriver -> Getting Started, verify heading and URL.
 */
@Listeners(ExtentTestListener.class)
public class Sel01NavigationTest extends BaseTest {

    @Test(description = "Navigate from the documentation homepage to WebDriver > Getting Started")
    public void navigateToGettingStarted() {
        DocumentationHomePage home = new DocumentationHomePage(driver);
        home.open();

        GettingStartedPage gettingStarted = home.goToWebDriverGettingStarted();

        Assert.assertEquals(gettingStarted.getHeadingText(), "Getting started",
                "Destination heading did not match");
        Assert.assertTrue(gettingStarted.getCurrentUrl().contains(GettingStartedPage.URL_FRAGMENT),
                "Destination URL did not contain: " + GettingStartedPage.URL_FRAGMENT);
    }
}
