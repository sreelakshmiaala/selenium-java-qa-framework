package com.qa.base;

import com.qa.reports.ExtentReportManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseTest.class);

    protected WebDriver driver;
    protected Properties config;

    @BeforeMethod
    protected void setUp(Method testMethod) throws IOException {
        LOGGER.info("Starting test {}.{}", getClass().getSimpleName(), testMethod.getName());
        ExtentReportManager.startTest(getClass().getSimpleName(), testMethod.getName());

        config = new Properties();
        try (InputStream input = BaseTest.class.getResourceAsStream("/config/config.properties")) {
            if (input == null) {
                throw new IOException("Configuration resource not found: /config/config.properties");
            }
            config.load(input);
        }

        String browser = config.getProperty("browser", "chrome").trim().toLowerCase(Locale.ROOT);
        LOGGER.info("Starting {} browser", browser);
        try {
            driver = switch (browser) {
                case "chrome" -> {
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions options = new ChromeOptions();
                    options.setExperimentalOption("prefs", Map.of(
                            "credentials_enable_service", false,
                            "profile.password_manager_enabled", false,
                            "profile.password_manager_leak_detection", false));
                    yield new ChromeDriver(options);
                }
                case "firefox" -> {
                    WebDriverManager.firefoxdriver().setup();
                    yield new FirefoxDriver();
                }
                case "edge" -> {
                    WebDriverManager.edgedriver().setup();
                    yield new EdgeDriver();
                }
                default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
            };
        } catch (RuntimeException exception) {
            LOGGER.error("Unable to start {} browser", browser, exception);
            throw exception;
        }

        driver.manage().window().maximize();
        String url = config.getProperty("url");
        LOGGER.info("Navigating to the configured application URL");
        driver.get(url);
    }

    @AfterMethod
    protected void tearDown(ITestResult result) {
        try {
            ExtentReportManager.recordResult(result);
            switch (result.getStatus()) {
                case ITestResult.SUCCESS -> LOGGER.info("Test passed: {}", result.getName());
                case ITestResult.FAILURE -> LOGGER.error("Test failed: {}", result.getName(), result.getThrowable());
                case ITestResult.SKIP -> LOGGER.warn("Test skipped: {}", result.getName());
                default -> LOGGER.warn(
                        "Test {} completed with status {}", result.getName(), result.getStatus());
            }
        } finally {
            try {
                if (driver != null) {
                    LOGGER.info("Closing browser after {}", result.getName());
                    driver.quit();
                }
            } finally {
                ExtentReportManager.removeCurrentTest();
            }
        }
    }

    @AfterSuite(alwaysRun = true)
    protected void flushExtentReport() {
        ExtentReportManager.flush();
        LOGGER.info("Extent report flushed");
    }
}
