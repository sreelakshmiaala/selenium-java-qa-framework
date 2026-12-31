package com.qa.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;

public final class ExtentReportManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExtentReportManager.class);
    private static final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();
    private static ExtentReports extentReports;

    private ExtentReportManager() {}

    public static synchronized void startTest(String className, String methodName) {
        if (extentReports == null) {
            initializeReport();
        }
        currentTest.set(extentReports.createTest(className + "." + methodName));
        LOGGER.debug("Created Extent report entry for {}.{}", className, methodName);
    }

    public static void recordResult(ITestResult result) {
        ExtentTest test = currentTest.get();
        if (test == null) {
            throw new IllegalStateException("No Extent report test is associated with this thread");
        }

        switch (result.getStatus()) {
            case ITestResult.SUCCESS -> test.pass("Test passed");
            case ITestResult.FAILURE -> test.fail(result.getThrowable());
            case ITestResult.SKIP -> {
                if (result.getThrowable() == null) {
                    test.skip("Test skipped");
                } else {
                    test.skip(result.getThrowable());
                }
            }
            default -> test.warning("Test completed with status: " + result.getStatus());
        }
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
            LOGGER.info("Extent report written to target/extent-reports/ExtentReport.html");
        }
    }

    public static void removeCurrentTest() {
        currentTest.remove();
    }

    private static void initializeReport() {
        Path reportPath = Path.of("target", "extent-reports", "ExtentReport.html").toAbsolutePath();
        try {
            Files.createDirectories(reportPath.getParent());
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to create Extent report directory", exception);
        }

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath.toString());
        sparkReporter.config().setDocumentTitle("Selenium Test Results");
        sparkReporter.config().setReportName("Automation Test Results");

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Framework", "Selenium, Java, TestNG");
        LOGGER.info("Initialized Extent report at {}", reportPath);
    }
}
