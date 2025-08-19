package com.inetbanking.testCases;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
// import org.openqa.selenium.ie.InternetExplorerDriver; // only if you actually use IE

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

import com.inetbanking.utilities.ReadConfig;

public class BaseClass {

    private final ReadConfig readconfig = new ReadConfig();

    public String baseURL  = readconfig.getApplicationURL();
    public String username = readconfig.getUsername();
    public String password = readconfig.getPassword();

    public static WebDriver driver;
    public static Logger logger;

    /** Listener calls this via reflection; must be public. */
    public WebDriver getDriver() {
        return driver;
    }

    @Parameters("browser")
    @BeforeClass(alwaysRun = true)
    public void setup(String br) {
        logger = Logger.getLogger("ebanking");
        PropertyConfigurator.configure("Log4j.properties");

        if ("chrome".equalsIgnoreCase(br)) {
            // FIXED: correct system property key
            System.setProperty("webdriver.chrome.driver", readconfig.getChromePath());
            driver = new ChromeDriver();

        } else if ("firefox".equalsIgnoreCase(br)) {
            System.setProperty("webdriver.gecko.driver", readconfig.getFirefoxPath());
            driver = new FirefoxDriver();

        } else if ("ie".equalsIgnoreCase(br)) {
            System.setProperty("webdriver.ie.driver", readconfig.getIEPath());
            // driver = new InternetExplorerDriver();
            throw new RuntimeException("IE driver not initialized. Uncomment InternetExplorerDriver if needed.");
        } else {
            throw new IllegalArgumentException("Unknown browser: " + br);
        }
        
        driver.manage().deleteAllCookies();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(baseURL);
        logger.info("URL is opened");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            logger.info("Browser closed");
        }
    }

    /** Optional: file-based screenshot helper (your listener uses its own capture). */
    public String captureScreen(WebDriver driver, String tname) throws IOException {
        TakesScreenshot ts = (TakesScreenshot) driver;
        File source = ts.getScreenshotAs(OutputType.FILE);

        String tsStr = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File targetDir = new File(System.getProperty("user.dir") + File.separator + "test-output" + File.separator + "screenshots");
        if (!targetDir.exists()) targetDir.mkdirs();

        File target = new File(targetDir, tname + "_" + tsStr + ".png");
        FileUtils.copyFile(source, target);
        logger.info("Screenshot saved: " + target.getAbsolutePath());
        return target.getAbsolutePath();
    }
}
