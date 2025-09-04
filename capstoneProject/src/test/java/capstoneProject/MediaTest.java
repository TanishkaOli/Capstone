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

public class MediaTest {


	public static void main(String[] args) throws MalformedURLException, InterruptedException {

        // -----------------------------
        // Step 1: Setup Desired Capabilities
        // -----------------------------
    	 DesiredCapabilities capabilities = new DesiredCapabilities();
    	 capabilities.setCapability("deviceName", "realme RMP2105");  
    	 capabilities.setCapability("platformName", "Android");
    	 capabilities.setCapability("automationName", "UiAutomator2");
    	 capabilities.setCapability("appPackage", "com.google.android.youtube");
    	 capabilities.setCapability("appActivity", "com.google.android.youtube.app.honeycomb.Shell$HomeActivity");
    	 capabilities.setCapability("noReset", true);  
    	 capabilities.setCapability("newCommandTimeout", 300);

        // -----------------------------
        // Step 2: Start Appium session
        // -----------------------------
        URL url = URI.create("http://127.0.0.1:4723/").toURL();
        AndroidDriver driver = new AndroidDriver(url, capabilities);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

        Thread.sleep(5000); // wait for app to fully load
        System.out.println("✅ YouTube Launched!");

        // -----------------------------
        // Step 3: Tap on Search button
        // -----------------------------
        WebElement searchBtn = null;
        try {
            searchBtn = wait.until(ExpectedConditions
                    .elementToBeClickable(By.id("com.google.android.youtube:id/menu_search")));
            System.out.println("🔎 Search button found by ID");
        } catch (Exception e1) {
            try {
                searchBtn = wait.until(ExpectedConditions
                        .elementToBeClickable(By.xpath("//*[@content-desc='Search']")));
                System.out.println("🔎 Search button found by content-desc");
            } catch (Exception e2) {
                searchBtn = wait.until(ExpectedConditions
                        .elementToBeClickable(By.className("android.widget.ImageView")));
                System.out.println("🔎 Search button found by generic ImageView");
            }
        }
        searchBtn.click();
        System.out.println("✅ Search Clicked!");

        // -----------------------------
        // Step 4: Enter search query
        // -----------------------------
        WebElement searchInput = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.id("com.google.android.youtube:id/search_edit_text")));
        searchInput.sendKeys("Coldplay Yellow");
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
        System.out.println("📺 Video search executed!");

        // -----------------------------
     // Step 5: Click first video result (simplified)
        WebElement firstVideo = wait.until(ExpectedConditions
                .elementToBeClickable(By.xpath("(//android.view.ViewGroup[@content-desc])[1]")));
        firstVideo.click();
        System.out.println("▶️ First video clicked!");



        // -----------------------------
        // Step 6: Let video play for 20s
        // -----------------------------
        Thread.sleep(20000);

        driver.quit();
        System.out.println("✅ Test Completed & App Closed.");
    }
}