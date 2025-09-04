package capstoneProject;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.AppiumBy;

public class NavigationTest {

    public static void main(String[] args) throws MalformedURLException, InterruptedException {

        // Step 1: Setup Desired Capabilities
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("deviceName", "realme RMP2105");   // your device name
        capabilities.setCapability("platformName", "Android");
        capabilities.setCapability("automationName", "UiAutomator2");
        capabilities.setCapability("appPackage", "com.google.android.apps.maps");
        capabilities.setCapability("appActivity", "com.google.android.maps.MapsActivity");

        // Step 2: Start Appium session
        URL url = URI.create("http://127.0.0.1:4723/").toURL();
        AndroidDriver driver = new AndroidDriver(url, capabilities);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        Thread.sleep(5000);
        System.out.println("✅ Google Maps Launched Successfully!");

        // Step 3: Tap on Search Box
        WebElement searchContainer = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.id("com.google.android.apps.maps:id/search_omnibox_container")));
        searchContainer.click();
        System.out.println("✅ Search Box Clicked!");

        // Step 4: Enter destination
        WebElement searchInput = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.id("com.google.android.apps.maps:id/search_omnibox_edit_text")));
        searchInput.sendKeys("India Gate Delhi");
        System.out.println("📍 Destination Typed: India Gate Delhi");

        // Step 5: Press Enter to search
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
        System.out.println("🔎 Destination Searched!");

        // Step 6: Click Directions Button
        WebElement directionsBtn = wait.until(ExpectedConditions
                .elementToBeClickable(By.xpath("//*[@text='Directions' or @content-desc='Directions']")));
        directionsBtn.click();
        System.out.println("🧭 Directions Clicked!");

        // Step 7: Handle "Choose start location" automatically
        try {
            WebElement startLocationBox = wait.until(ExpectedConditions
                    .visibilityOfElementLocated(By.id("com.google.android.apps.maps:id/directions_startpoint_textbox")));
            startLocationBox.click();
            System.out.println("📍 Start location box opened.");

            try {
                WebElement myLocationOption = wait.until(ExpectedConditions
                        .elementToBeClickable(By.xpath("//*[@text='Your location' or @content-desc='Your location']")));
                myLocationOption.click();
                System.out.println("📍 Start location set to 'Your location' (clicked option).");
            } catch (Exception e2) {
                try {
                    WebElement uiLocation = driver.findElement(
                            new AppiumBy.ByAndroidUIAutomator("new UiSelector().textContains(\"Your location\")"));
                    uiLocation.click();
                    System.out.println("📍 Start location set to 'Your location' (via UiAutomator).");
                } catch (Exception e3) {
                    driver.pressKey(new KeyEvent(AndroidKey.ENTER));
                    System.out.println("📍 Start location defaulted to 'Your location' (pressed ENTER).");
                }
            }
        } catch (Exception e) {
            System.out.println("ℹ️ Start location selection not required, skipping...");
        }

        // Step 8: Start Navigation (enhanced with travel mode handling)
        try {
            // First try the direct Start button
            WebElement startBtn = wait.until(ExpectedConditions
                    .elementToBeClickable(By.id("com.google.android.apps.maps:id/start_button")));
            startBtn.click();
            System.out.println("🚗 Navigation Started via Start Button!");
        } catch (Exception e1) {
            System.out.println("⚠️ Direct Start button not found, checking travel modes...");

            try {
                // Look for "Car/Driving" mode option
                WebElement drivingMode = wait.until(ExpectedConditions
                        .elementToBeClickable(By.xpath("//*[@content-desc='Driving' or @text='Driving']")));
                drivingMode.click();
                System.out.println("🚘 Driving mode selected!");

                // Now try Start again
                WebElement startBtnAfterMode = wait.until(ExpectedConditions
                        .elementToBeClickable(By.id("com.google.android.apps.maps:id/start_button")));
                startBtnAfterMode.click();
                System.out.println("🚗 Navigation Started after selecting Driving mode!");
            } catch (Exception e2) {
                try {
                    WebElement altStart = wait.until(ExpectedConditions
                            .elementToBeClickable(By.xpath("//*[@text='Start' or @content-desc='Start']")));
                    altStart.click();
                    System.out.println("🚗 Navigation Started via Prompt!");
                } catch (Exception e3) {
                    System.out.println("❌ Navigation could not be started, route screen may be different.");
                }
            }
        }


        // Step 9: Keep app open for manual inspection
        System.out.println("⏳ Keeping app open for inspection (2 minutes)...");
        Thread.sleep(120000);  // keep app open for 2 minutes
        driver.quit(); // Disabled to prevent auto-close
        System.out.println("❎ App left open for manual inspection. Close it manually when done.");
    }
}
