package com.stqa.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/** Builds a single shared ExtentReports (Spark) instance for the whole TestNG run. */
public final class ExtentManager {

    private static final String REPORT_PATH = "reports/ExtentReport.html";
    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Project 68 - Selenium / BiDi Automation Report");
            spark.config().setReportName("Selenium WebDriver BiDi - Test Execution Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Project 68 - Selenium WebDriver BiDi / Selenium Examples");
            extent.setSystemInfo("Application Under Test", "https://www.selenium.dev/documentation/");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("Headless", System.getProperty("headless", "false"));
        }
        return extent;
    }
}
