package com.stqa.selenium.tests;

import com.stqa.selenium.utils.DriverFactory;
import com.stqa.selenium.utils.LoggerUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every test class extends this. @BeforeMethod/@AfterMethod give each @Test
 * method its own, independent browser session instead of sharing one driver
 * across scenarios.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    /** Override and return true in the one scenario (SEL-06) that needs the BiDi WebSocket. */
    protected boolean needsBiDi() {
        return false;
    }

    @BeforeMethod
    public void setUp(java.lang.reflect.Method method) {
        LoggerUtil.get().info("===== Starting test: {} =====", method.getName());
        driver = DriverFactory.createDriver(needsBiDi());
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (driver != null) {
            driver.quit();
        }
        LoggerUtil.get().info("===== Finished test: {} with status {} =====",
                result.getMethod().getMethodName(), statusName(result.getStatus()));
    }

    public WebDriver getDriver() {
        return driver;
    }

    private String statusName(int status) {
        switch (status) {
            case ITestResult.SUCCESS: return "PASS";
            case ITestResult.FAILURE: return "FAIL";
            case ITestResult.SKIP: return "SKIP";
            default: return String.valueOf(status);
        }
    }
}
