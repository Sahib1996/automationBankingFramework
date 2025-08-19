package com.inetbanking.utilities;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class Reporting implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        String ts = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());

        Path projectRoot = Paths.get(System.getProperty("user.dir"));
        Path reportDir   = projectRoot.resolve("test-output");
        Path reportFile  = reportDir.resolve("ExtentReport_" + ts + ".html");

        try { Files.createDirectories(reportDir); } catch (IOException ignored) {}

        ExtentSparkReporter spark = new ExtentSparkReporter(reportFile.toString());
        spark.config().setDocumentTitle("Automation Report");
        spark.config().setReportName("Functional Testing");
        spark.config().setTheme(Theme.DARK);

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo("Suite", context.getSuite().getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        // Create a test node per method and bind to current thread
        ExtentTest t = extent.createTest(result.getMethod().getMethodName())
                             .assignCategory(result.getTestContext().getName());
        test.set(t);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest t = currentTest(result);
        t.pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest t = currentTest(result);  // <-- never call test.get() directly
        t.fail(result.getThrowable());

        WebDriver driver = extractDriver(result);
        if (driver == null) {
            t.warning("WebDriver not available; cannot capture screenshot.");
            return;
        }

        try {
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = result.getMethod().getMethodName() + "_" + ts + ".png";

            Path projectRoot     = Paths.get(System.getProperty("user.dir"));
            Path screenshotsDir  = projectRoot.resolve("Screenshots");
            Files.createDirectories(screenshotsDir);

            Path dest = screenshotsDir.resolve(fileName);

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

            // Build relative path from report dir to screenshot
            Path reportDir = projectRoot.resolve("test-output");
            String relPath = reportDir.relativize(dest).toString().replace(File.separatorChar, '/');

            t.fail(MediaEntityBuilder
                    .createScreenCaptureFromPath(relPath, "Failure screenshot")
                    .build());

        } catch (Exception e) {
            t.warning("Failed to capture or attach screenshot: " + e.getMessage());
            // Fallback inline image
            try {
                String b64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                t.fail(MediaEntityBuilder
                        .createScreenCaptureFromBase64String(b64, "Failure screenshot (inline)")
                        .build());
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        currentTest(result).skip("Test skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) extent.flush();
        test.remove(); // cleanup ThreadLocal
    }

    /** Safe accessor that guarantees a non-null ExtentTest for the current thread. */
    private ExtentTest currentTest(ITestResult result) {
        ExtentTest t = test.get();
        if (t == null) {
            // If onTestStart didn't set it (e.g., early failure / mis-ordered callbacks),
            // create a node now to avoid NPE and keep reporting consistent.
            t = extent.createTest(result.getMethod().getMethodName())
                      .assignCategory(result.getTestContext().getName());
            test.set(t);
        }
        return t;
    }

    /** Calls public WebDriver getDriver() on your test instance (BaseClass). */
    private WebDriver extractDriver(ITestResult result) {
        try {
            Object instance = result.getInstance();
            if (instance == null) return null;
            return (WebDriver) instance.getClass().getMethod("getDriver").invoke(instance);
        } catch (Exception ignore) {
            return null;
        }
    }
}
