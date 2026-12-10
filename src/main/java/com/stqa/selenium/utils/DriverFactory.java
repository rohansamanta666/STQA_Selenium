package com.stqa.selenium.utils;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Creates a fresh ChromeDriver for each test. Headless is controlled with the
 * "headless" system property so the same code runs visibly on a MacBook for
 * the viva, and headlessly on Jenkins:
 *   mvn test -Dheadless=true
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static ChromeDriver createDriver() {
        return createDriver(false);
    }

    /**
     * @param withBiDi when true, enables the WebSocket connection Selenium needs
     *                 for its BiDi API (required by SEL-06).
     */
    public static ChromeDriver createDriver(boolean withBiDi) {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");

        if (withBiDi) {
            // Tells Selenium Manager/ChromeDriver to open the BiDi WebSocket.
            options.setCapability("webSocketUrl", true);
        }

        return new ChromeDriver(options);
    }
}
