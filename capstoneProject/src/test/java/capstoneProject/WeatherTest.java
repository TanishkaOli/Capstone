package capstoneProject;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;

import org.apache.commons.io.FileUtils;

public class WeatherTest {

    // List of cities for data-driven approach
    static String[] cities = {"Bengaluru", "Delhi", "Mumbai"};
    static String csvFilePath = "./data/weatherData.csv"; // CSV inside 'data' folder

    public static void main(String[] args) throws MalformedURLException, InterruptedException {

        AndroidDriver driver = null;

        try {
            // Create 'data' folder if it doesn't exist
            File dataDir = new File("./data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
                System.out.println("[INFO] 'data' folder created.");
            }

            // Write CSV header if file doesn't exist
            File csvFile = new File(csvFilePath);
            if (!csvFile.exists()) {
                FileWriter writer = new FileWriter(csvFile);
                writer.append("City,TODAY,TOMORROW,14-DAYS\n");
                writer.flush();
                writer.close();
            }

            var capabilities = new org.openqa.selenium.remote.DesiredCapabilities();
            capabilities.setCapability("deviceName", "realme RMP2105");
            capabilities.setCapability("platformName", "Android");
            capabilities.setCapability("automationName", "UiAutomator2");
            capabilities.setCapability("appPackage", "com.bvl.weatherapp");
            capabilities.setCapability("appActivity", "com.bvl.weatherapp.MainActivity");
            capabilities.setCapability("noReset", true);
            capabilities.setCapability("newCommandTimeout", 300);

            URL url = URI.create("http://127.0.0.1:4723/").toURL();
            driver = new AndroidDriver(url, capabilities);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            Thread.sleep(5000);
            System.out.println("[INFO] ✅ Weather App Launched!");

            // Loop through all cities
            for (String cityName : cities) {
                System.out.println("\n[INFO] ===== Starting weather test for: " + cityName + " =====");
                searchCityWeather(driver, wait, cityName);
            }

        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
                System.out.println("[INFO] ✅ Weather Test Completed & App Closed.");
            }
        }
    }

    // -----------------------------
    // Reusable Method: Search City & Fetch Forecasts with Screenshots and CSV
    // -----------------------------
    public static void searchCityWeather(AndroidDriver driver, WebDriverWait wait, String city) throws InterruptedException {

        String todayTempText = "";
        String tomorrowTempText = "";
        String fourteenDaysText = "";

        // Search city
        WebElement searchBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//android.view.View[@content-desc='Search']")));
        searchBtn.click();
        System.out.println("[PASS] Search Clicked!");

        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("android.widget.EditText")));
        searchInput.sendKeys(city);
        System.out.println("[INFO] Weather search typed: " + city);
        Thread.sleep(2000);

        try {
            WebElement firstSuggestion = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//android.widget.TextView[@text='" + city + "']")));
            firstSuggestion.click();
            System.out.println("[PASS] First search suggestion clicked: " + city);
        } catch (Exception e) {
            driver.pressKey(new KeyEvent(AndroidKey.ENTER));
            System.out.println("[WARN] No suggestions, pressed ENTER");
        }

        // TODAY Forecast
        try {
            WebElement todayTemp = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//android.widget.TextView[contains(@text,'°')]")));
            todayTempText = todayTemp.getText();
            System.out.println("[INFO] 🌡️ TODAY temperature for " + city + ": " + todayTempText);
            takeScreenshot(driver, city, "Today_Forecast");
        } catch (Exception e) {
            System.out.println("[WARN] TODAY forecast not found.");
        }

        // TOMORROW Forecast
        try {
            WebElement tomorrowTab = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//android.widget.TextView[@text='TOMORROW']")));
            tomorrowTab.click();
            Thread.sleep(2000);

            WebElement tomorrowTemp = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//android.widget.TextView[contains(@text,'°')]")));
            tomorrowTempText = tomorrowTemp.getText();
            System.out.println("[INFO] 🌡️ TOMORROW temperature for " + city + ": " + tomorrowTempText);
            takeScreenshot(driver, city, "Tomorrow_Forecast");
        } catch (Exception e) {
            System.out.println("[WARN] TOMORROW forecast not found.");
        }

        // 14-DAYS Forecast
        try {
            WebElement fourteenDaysTab = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//android.widget.TextView[@text='14 DAYS']")));
            fourteenDaysTab.click();
            Thread.sleep(2000);

            List<WebElement> dayTemps = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.xpath("//android.widget.TextView[contains(@text,'°')]")));
            StringBuilder sb = new StringBuilder();
            for (WebElement temp : dayTemps) {
                sb.append(temp.getText()).append(" ");
            }
            fourteenDaysText = sb.toString().trim();
            System.out.println("[INFO] 🌡️ 14-DAYS forecast temperatures for " + city + ": " + fourteenDaysText);
            takeScreenshot(driver, city, "14Days_Forecast");
        } catch (Exception e) {
            System.out.println("[WARN] 14-DAYS forecast not found.");
        }

        // -----------------------------
        // Write city data to CSV
        // -----------------------------
        try (FileWriter writer = new FileWriter(csvFilePath, true)) { // append mode
            writer.append(city).append(",")
                  .append(todayTempText).append(",")
                  .append(tomorrowTempText).append(",")
                  .append("\"").append(fourteenDaysText).append("\"")
                  .append("\n");
            writer.flush();
            System.out.println("[INFO] Data saved to CSV for: " + city);
        } catch (IOException e) {
            System.out.println("[WARN] Could not write to CSV: " + e.getMessage());
        }
    }

    // -----------------------------
    // Screenshot method with city-wise folders
    // -----------------------------
    public static void takeScreenshot(AndroidDriver driver, String city, String fileName) {
        try {
            // Create main screenshots folder if it doesn't exist
            File mainDir = new File("./screenshots/");
            if (!mainDir.exists()) {
                mainDir.mkdirs();
                System.out.println("[INFO] Screenshots folder created.");
            }

            // Create city-specific folder
            File cityDir = new File(mainDir, city);
            if (!cityDir.exists()) {
                cityDir.mkdirs();
                System.out.println("[INFO] Folder created for city: " + city);
            }

            // Capture screenshot
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File(cityDir, fileName + ".png");
            FileUtils.copyFile(src, dest);

            System.out.println("[INFO] Screenshot saved: " + dest.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("[WARN] Could not take screenshot: " + e.getMessage());
        }
    }
}
