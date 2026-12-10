package com.stqa.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.stqa.selenium.utils.ExtentManager;
import com.stqa.selenium.utils.LoggerUtil;
import com.stqa.selenium.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.HashMap;
import java.util.Map;

/**
 * Drives ExtentReports from TestNG's own lifecycle, so ExtentReport.html is written
 * for every run (pass, fail, or skip) with the scenario ID, status, and - on
 * failure - the error and a screenshot, without any extra calls inside the tests.
 */
public class ExtentTestListener implements ITestListener {

    private static final ExtentReports extent = ExtentManager.getInstance();
    private static final Map<String, ExtentTest> tests = new HashMap<>();

    @Override
    public void onTestStart(ITestResult result) {
        String scenarioId = scenarioIdOf(result);
        ExtentTest test = extent.createTest(scenarioId + " - " + result.getMethod().getMethodName(),
                result.getMethod().getDescription());
        tests.put(result.getMethod().getMethodName(), test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        tests.get(result.getMethod().getMethodName())
                .log(Status.PASS, "Scenario passed.");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = tests.get(result.getMethod().getMethodName());
        test.log(Status.FAIL, "Scenario failed: " + result.getThrowable());

        try {
            WebDriver driver = ((BaseTest) result.getInstance()).getDriver();
            if (driver != null) {
                String absolutePath = ScreenshotUtil.capture(driver, result.getMethod().getMethodName());
                if (absolutePath != null) {
                    String fileName = new java.io.File(absolutePath).getName();
                    test.addScreenCaptureFromPath("../screenshots/" + fileName, "Failure screenshot");
                    LoggerUtil.get().error("Failure screenshot saved: {}", absolutePath);
                }
            }
        } catch (Exception e) {
            LoggerUtil.get().error("Could not attach failure screenshot: {}", e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = tests.get(result.getMethod().getMethodName());
        if (test != null) {
            test.log(Status.SKIP, "Scenario skipped: " + result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
        LoggerUtil.get().info("ExtentReport written to reports/ExtentReport.html");
    }

    private String scenarioIdOf(ITestResult result) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        // Class names follow SelNNDescriptionTest, e.g. Sel01NavigationTest -> SEL-01
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("Sel(\\d{2})").matcher(className);
        return m.find() ? "SEL-" + m.group(1) : className;
    }
}
