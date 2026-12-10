package com.stqa.selenium.tests;

import com.stqa.selenium.pages.AlertsPage;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * SEL-05: trigger the documented example alert, verify its text, and accept it.
 */
@Listeners(ExtentTestListener.class)
public class Sel05AlertsTest extends BaseTest {

    @Test(description = "Trigger the example alert on the alerts doc page, verify its text, and accept it")
    public void exampleAlertTextIsVerifiedAndAccepted() {
        AlertsPage alertsPage = new AlertsPage(driver);
        alertsPage.open();

        alertsPage.triggerAlert();
        String alertText = alertsPage.getAlertText();
        alertsPage.acceptAlert();

        Assert.assertEquals(alertText, AlertsPage.EXPECTED_ALERT_TEXT, "Alert text did not match the documented text");
    }
}
