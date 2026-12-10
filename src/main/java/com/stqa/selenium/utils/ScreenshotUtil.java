package com.stqa.selenium.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Saves PNG screenshots under screenshots/ with a timestamp, for failures and for the viva. */
public final class ScreenshotUtil {

    private static final String SCREENSHOT_DIR = "screenshots";
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
    }

    public static String capture(WebDriver driver, String testName) {
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = testName + "_" + LocalDateTime.now().format(TS) + ".png";
            File dest = new File(SCREENSHOT_DIR, fileName);
            Files.copy(src.toPath(), dest.toPath());
            return dest.getAbsolutePath();
        } catch (IOException e) {
            LoggerUtil.get().error("Could not save screenshot for {}: {}", testName, e.getMessage());
            return null;
        }
    }
}
