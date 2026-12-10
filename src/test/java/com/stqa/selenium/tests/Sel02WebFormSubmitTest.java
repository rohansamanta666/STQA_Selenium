package com.stqa.selenium.tests;

import com.stqa.selenium.pages.SubmittedFormPage;
import com.stqa.selenium.pages.WebFormPage;
import com.stqa.selenium.utils.ScreenshotUtil;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * SEL-02: enter sample text on the web form, submit, verify "Received!".
 */
@Listeners(ExtentTestListener.class)
public class Sel02WebFormSubmitTest extends BaseTest {

    @Test(description = "Submit the web form with sample text and verify the 'Received!' confirmation")
    public void submitWebFormShowsReceived() {
        WebFormPage webForm = new WebFormPage(driver);
        webForm.open();
        webForm.enterText("STQA sample text");

        SubmittedFormPage result = webForm.submit();
        String message = result.getMessage();

        // Kept for the viva: a saved screenshot of a known-good submission.
        ScreenshotUtil.capture(driver, "SEL-02_viva_successful_form_submission");

        Assert.assertEquals(message, "Received!", "Submission confirmation text did not match");
    }
}
