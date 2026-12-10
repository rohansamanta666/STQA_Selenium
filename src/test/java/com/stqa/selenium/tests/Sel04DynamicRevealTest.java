package com.stqa.selenium.tests;

import com.stqa.selenium.pages.DynamicPage;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * SEL-04: click "Reveal a new input", wait for it to appear, type into it, verify the value.
 */
@Listeners(ExtentTestListener.class)
public class Sel04DynamicRevealTest extends BaseTest {

    @Test(description = "Reveal the hidden input on the dynamic page, type into it, and verify its value")
    public void revealedFieldAcceptsInput() {
        DynamicPage dynamicPage = new DynamicPage(driver);
        dynamicPage.open();

        dynamicPage.clickReveal();
        dynamicPage.waitForRevealedFieldVisible();
        dynamicPage.typeIntoRevealedField("now visible");

        Assert.assertEquals(dynamicPage.getRevealedFieldValue(), "now visible",
                "Revealed field did not retain the typed value");
    }
}
