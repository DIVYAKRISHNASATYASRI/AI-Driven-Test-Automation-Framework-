package com.aitest.listeners;

import com.aitest.driver.DriverFactory;
import com.aitest.reporting.ExtentReportManager;
import com.aitest.utils.ScreenshotUtils;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Hooks Extent reporting + failure screenshots into every TestNG test.
 */
public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        ExtentReportManager.getInstance();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentReportManager.createTest(
                result.getMethod().getMethodName(),
                result.getMethod().getDescription() == null ? "" : result.getMethod().getDescription());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.PASS, "Passed");
        }
        ExtentReportManager.unload();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.FAIL, result.getThrowable());
            try {
                DriverFactory.getDriver();
                String path = ScreenshotUtils.capture(result.getMethod().getMethodName());
                if (path != null) {
                    ExtentReportManager.getTest().fail("Screenshot",
                            MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                }
            } catch (Exception ignored) {
                // API/DB/AI tests may not have a browser session
            }
        }
        ExtentReportManager.unload();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.SKIP, "Skipped");
        }
        ExtentReportManager.unload();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentReportManager.flush();
    }
}
