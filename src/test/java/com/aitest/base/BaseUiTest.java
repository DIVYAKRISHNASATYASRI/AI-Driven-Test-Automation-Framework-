package com.aitest.base;

import com.aitest.driver.DriverFactory;
import com.aitest.listeners.TestListener;
import com.aitest.reporting.ExtentReportManager;
import com.aventstack.extentreports.Status;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/**
 * UI test base — manages WebDriver lifecycle per method.
 */
@Listeners(TestListener.class)
public abstract class BaseUiTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected void step(String message) {
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.INFO, message);
        }
    }
}
