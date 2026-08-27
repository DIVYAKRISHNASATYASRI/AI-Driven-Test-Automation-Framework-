package com.aitest.base;

import com.aitest.listeners.TestListener;
import com.aitest.reporting.ExtentReportManager;
import com.aventstack.extentreports.Status;
import org.testng.annotations.Listeners;

/**
 * Non-UI base (API / DB / GenAI) — reporting only, no browser.
 */
@Listeners(TestListener.class)
public abstract class BaseApiTest {

    protected void step(String message) {
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.INFO, message);
        }
    }
}
