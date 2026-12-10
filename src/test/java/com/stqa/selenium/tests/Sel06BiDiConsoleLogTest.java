package com.stqa.selenium.tests;

import com.stqa.selenium.pages.BiDiLogPage;
import org.openqa.selenium.bidi.log.ConsoleLogEntry;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * SEL-06: subscribe to BiDi "log.entryAdded" console events, click the console-log
 * button, and verify the real WebDriver BiDi event contains "Hello, world!".
 */
@Listeners(ExtentTestListener.class)
public class Sel06BiDiConsoleLogTest extends BaseTest {

    @Override
    protected boolean needsBiDi() {
        return true;
    }

    @Test(description = "Subscribe to BiDi console log.entryAdded events and verify the captured event text")
    public void bidiConsoleLogEventContainsHelloWorld() throws Exception {
        BiDiLogPage bidiPage = new BiDiLogPage(driver);
        bidiPage.open();

        ConsoleLogEntry entry = bidiPage.captureConsoleLogEntryOnClick();

        Assert.assertTrue(entry.getText().contains(BiDiLogPage.EXPECTED_LOG_TEXT),
                "BiDi console log entry did not contain: " + BiDiLogPage.EXPECTED_LOG_TEXT);
    }
}
