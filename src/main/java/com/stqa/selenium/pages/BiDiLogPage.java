package com.stqa.selenium.pages;

import com.stqa.selenium.utils.LoggerUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.log.ConsoleLogEntry;
import org.openqa.selenium.bidi.module.LogInspector;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * https://www.selenium.dev/selenium/web/bidi/logEntryAdded.html
 *
 * Uses Selenium's WebDriver BiDi API (the "logEntryAdded" event) rather than the
 * legacy Chrome DevTools Protocol logging API, as required by SEL-06.
 */
public class BiDiLogPage extends BasePage {

    public static final String URL = "https://www.selenium.dev/selenium/web/bidi/logEntryAdded.html";
    public static final String EXPECTED_LOG_TEXT = "Hello, world!";

    private final By consoleLogButton = By.id("consoleLog");

    public BiDiLogPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
        LoggerUtil.get().info("Opened BiDi console-log demo page: {}", URL);
    }

    /**
     * Subscribes to the BiDi "log.entryAdded" event BEFORE clicking the button that
     * produces the console.log, then clicks and waits (bounded) for the event to arrive.
     */
    public ConsoleLogEntry captureConsoleLogEntryOnClick() throws Exception {
        try (LogInspector logInspector = new LogInspector(driver)) {
            CompletableFuture<ConsoleLogEntry> future = new CompletableFuture<>();
            logInspector.onConsoleEntry(future::complete);
            LoggerUtil.get().info("Subscribed to BiDi log.entryAdded console events");

            waitClickable(consoleLogButton).click();
            LoggerUtil.get().info("Clicked the console-log button");

            ConsoleLogEntry entry = future.get(10, TimeUnit.SECONDS);
            LoggerUtil.get().info("Received BiDi console log entry: {}", entry.getText());
            return entry;
        }
    }
}
