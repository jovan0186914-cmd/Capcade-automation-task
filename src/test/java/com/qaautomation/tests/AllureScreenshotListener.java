package com.qaautomation.tests;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

public class AllureScreenshotListener implements IInvokedMethodListener {

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        if (!method.isTestMethod()
                || testResult.getStatus() != ITestResult.FAILURE
                || !(testResult.getInstance() instanceof BaseTest test)
                || !(test.driver instanceof TakesScreenshot screenshotDriver)) {
            return;
        }

        try {
            byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            Allure.attachment(
                    "Failure screenshot",
                    "image/png",
                    new ByteArrayInputStream(screenshot),
                    AttachmentOptions.withFileExtension(".png"));
        } catch (WebDriverException exception) {
            Allure.attachment("Screenshot capture error.txt", exception.toString());
        }
    }
}
