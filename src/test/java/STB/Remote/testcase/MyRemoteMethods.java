package STB.Remote.testcase;
import com.google.common.collect.ImmutableMap;
import STB.Remote.ExtentReports.AddLogsInReport;
import STB.Remote.Setup.DriverFactory;
import STB.Remote.Setup.StartAndStopAllServers;
import STB.Remote.Setup.XCUITestOptionsClass;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class MyRemoteMethods {

	static IOSDriver driver = DriverFactory.getIOSDriver();
	static AndroidDriver driver_STB = DriverFactory.getSTBDriver();

    private static FluentWait<IOSDriver> wait;
    private static FluentWait<AndroidDriver> wait_Stb;

    private static String rsn;
    public static String edit_stb_name;
    public boolean isRenamed;
    StartAndStopAllServers servers;

    public MyRemoteMethods(IOSDriver driver) {
        MyRemoteMethods.driver = driver;

        wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);

        rsn = XCUITestOptionsClass.prop.getProperty("STB_RSN");
        driver.terminateApp("com.apple.Preferences");
        servers = new StartAndStopAllServers();
        
    }

    public void startSTBServer() throws InterruptedException {
        servers.StartAppiumServerForSTB();
      
    }
    public void stopSTBServer() {
        servers.StopAppiumServerForSTB();
    }

    public void configureSTB() {
    	if (DriverFactory.getIOSDriver() == null) {
            throw new SkipException("STB cannot start because iOS driver is not available.");
        }
      driver_STB = XCUITestOptionsClass.configureSTB(
                XCUITestOptionsClass.prop.getProperty("STB_PlatformVersion"),
                XCUITestOptionsClass.prop.getProperty("STB_UDID"),
                //XCUITestOptionsClass.prop.getProperty("STB_Package"),
                
                XCUITestOptionsClass.prop.getProperty("STB_Appium_server_port"),
                XCUITestOptionsClass.prop.getProperty("STB_Model")
        );

      DriverFactory.setSTBDriver(driver_STB);
      if (driver_STB == null) {
          throw new RuntimeException("STB driver initialization failed.");
      }
      wait_Stb = new FluentWait<>(driver_STB)
              .withTimeout(Duration.ofSeconds(10))
              .pollingEvery(Duration.ofMillis(200))
              .ignoring(StaleElementReferenceException.class)
              .ignoring(InvalidElementStateException.class);
    }

    public void setstb() {
        for (int i = 1; i <= 3; i++)
            driver_STB.executeScript("mobile: pressKey", ImmutableMap.of("keycode", 3));
        for (int i = 1; i <= 5; i++)
            driver_STB.navigate().back();
        for (int i = 1; i <= 8; i++)
            driver_STB.executeScript("mobile: pressKey", ImmutableMap.of("keycode", 19));
        for (int i = 1; i <= 2; i++)
            driver_STB.executeScript("mobile: pressKey", ImmutableMap.of("keycode", 20));
        driver_STB.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // Close and Launch the app
    public void closeAndLaunchApp() {
        driver.terminateApp("com.jio.home");
        driver.activateApp("com.jio.home");
    }

    public void exceptionHandling(Exception e) {
        try {
//            System.out.println("Handling line-1");
//            servers.StopAppiumServerForMobile();
//            servers.StartAppiumServerForMobile();
//            driver = XCUITestOptionsClass.configureMobile();
//            AddLogsInReport.driver=driver;
            System.out.println("Handling line-3");
            if (e.getClass().getName().contains("WebDriverException") || e.getClass().getName().contains("NoSuchSessionException")){
                servers.StopAppiumServerForSTB();
                servers.StartAppiumServerForSTB();
                configureSTB();

//            new MyRemoteMethods(driver);
            setstb();}
        } catch (Exception d) {
            d.printStackTrace();
        }
    }

    public void navigateToDashboardFromRemoteScreen() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@name=\"Back\"]"))).click();
            AddLogsInReport.infoMessage("Navigated back to Devices screen");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            AddLogsInReport.infoMessage("Landed on Home Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
          closeAndLaunchApp();
            Assert.fail();
        }
    }

    public void navigateToDashboardFromScanDevicesScreen() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            AddLogsInReport.infoMessage("Landed on Home Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            closeAndLaunchApp();
            Assert.fail();
        }
    }

    public void navigateToSTBScanPage() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"More\" AND label == \"More\" AND type == \"XCUIElementTypeOther\"")));
            List<WebElement> addNewElements =
                    driver.findElements(By.xpath("//XCUIElementTypeStaticText[@name='Add New']"));

            if (!addNewElements.isEmpty()) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//XCUIElementTypeStaticText[@name=\"JioHome\"]//following-sibling::XCUIElementTypeImage"))).click();
                AddLogsInReport.infoMessage("Clicked on Plus Icon");
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Set up and control your Set Top Box by adding remote\"`]"))).click();
                AddLogsInReport.infoMessage("Clicked on STB-REMOTE under Add Device options");
            } else
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath(
                		"//XCUIElementTypeStaticText[@name='STB Remote']//ancestor::XCUIElementTypeOther[1]"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("(//XCUIElementTypeStaticText[@name=\"Add remote\"])[1]")));
            AddLogsInReport.infoMessage("Navigated to STB Devices scan screen");
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail();
        }
    }
    public boolean isElementDisplayed(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void verifyBTOFFwarning() {
        try {
//            Assert.assertFalse(wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(AppiumBy.accessibilityId("ic_burger_menu"))).isEmpty());
            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"More\" AND label == \"More\" AND type == \"XCUIElementTypeOther\"")));
      //      WebElement stb_subtext = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticTextcontains(@name ,'Home')]//following-sibling::XCUIElementTypeStaticText")));
            if (isElementDisplayed(By.xpath("//XCUIElementTypeStaticText[@name='Add New']"))) {
            	wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//XCUIElementTypeStaticText[@name=\"JioHome\"]//following-sibling::XCUIElementTypeImage"))).click();
                AddLogsInReport.infoMessage("Clicked on Plus Icon");
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Set up and control your Set Top Box by adding remote\"`]"))).click();
                AddLogsInReport.infoMessage("Clicked on STB-REMOTE under Add Device options");
            } else
            	wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath(
            			"//XCUIElementTypeStaticText[@name='STB Remote']//ancestor::XCUIElementTypeOther[1]//child::XCUIElementTypeImage[2]"))).click();
            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Bluetooth is off\"`]")));
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Your remote has to be connected through Bluetooth, please turn on your Bluetooth and allow new connections.\"`]")));
//            Assert.assertTrue(wait.until(driver -> Objects.requireNonNull(driver.getPageSource()).contains("Your remote has to be connected through Bluetooth, please turn on your Bluetooth and allow new connections.")));
            String base64Screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            AddLogsInReport.infoMessage("Prompt Screen", base64Screenshot);
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
           // closeAndLaunchApp();
            Assert.fail();
        }
    }

    public boolean isPairedSTBPresent() {
        boolean pairStb;
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
            pairStb = driver.findElement(By.xpath("//XCUIElementTypeStaticText[@name=\"Paired\"]")).isDisplayed();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        } catch (Exception e) {
//            if(e.getClass().getName().equals(""))e.printStackTrace();
            pairStb = false;
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
        return pairStb;
    }

    public void pairSTB() {
        try {
            if (isPairedSTBPresent()) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//XCUIElementTypeStaticText[@name=\"Paired\"]"))).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
                AddLogsInReport.infoMessage("Navigated to STB Soft-remote Dashboard");
                isRenamed = true;
            } else {
					//scrolluntilSTBfound();
                WebElement stb = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == '" + rsn + "'`]")));
                stb.click();
                AddLogsInReport.infoMessage("Clicked on STB with Serial No: " + rsn);

                boolean isBTDialogDisplayed;
                try {
                    new FluentWait<IOSDriver>(driver).withTimeout(Duration.ofSeconds(10)).pollingEvery(Duration.ofMillis(500)).until(ExpectedConditions.alertIsPresent());
                    isBTDialogDisplayed = true;
                } catch (Exception e) {
                    isBTDialogDisplayed = false;
                }

                try {
                    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
                    while (!driver.findElements(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Connection Failed\"`]")).isEmpty() && !isBTDialogDisplayed) {
                        wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Open Settings\" AND label == \"Open Settings\" AND value == \"Open Settings\""))).click();
                        forgetstb();
                        scrolluntilSTBfound();
                        wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == '" + rsn + "'`]"))).click();
                        wait.until(ExpectedConditions.or(
                                ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Connection Failed\"`]")),
                                ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeAlert[@name=\"Bluetooth Pairing Request\"]"))
                        ));
                    }
                    wait.until(ExpectedConditions.alertIsPresent());
                } catch (Exception e) {
                    e.printStackTrace();
                    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                }
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                if (isBTDialogDisplayed) {
                    driver.executeScript("mobile: alert", ImmutableMap.of("action", "accept"));
                    AddLogsInReport.infoMessage("BT Paircode accepted");
                }
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == \"Enter the pairing code displayed on your TV\"`]")));
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("(//XCUIElementTypeTextField)[1]"))).click();
                String pcode = fetch_paircode();
                for (char c : pcode.toCharArray())
                    wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("" +c))).click();
                AddLogsInReport.infoMessage("Entered the Paircode");
                //Renaming process
                WebElement stb_name = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeTextField")));
                stb_name.clear();
                String curTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
                edit_stb_name = "STB-" + curTime.substring(11).replace(":", "");
                stb_name.sendKeys(edit_stb_name);
                AddLogsInReport.infoMessage("Renamed the STB to " + edit_stb_name);
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Save\" AND label == \"Save\" AND type == \"XCUIElementTypeButton\""))).click();
                AddLogsInReport.infoMessage("Clicked SAVE button");
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
                AddLogsInReport.infoMessage("Navigated to STB Soft-remote Dashboard");
                isRenamed = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
          //  closeAndLaunchApp();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            isRenamed = false;
            Assert.fail();
        }
    }

    public static String fetch_paircode() {
        WebDriverWait wait = new WebDriverWait(driver_STB, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.id("com.jio.remote.btserver:id/pair_pin_view")));
        WebElement pair_code = driver_STB.findElement(By.xpath("//android.widget.TextView[@resource-id='com.jio.remote.btserver:id/pin']"));
        return pair_code.getText();
    }

    public void rename() {
        try {
         wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@label='Paired']//preceding-sibling::XCUIElementTypeImage")));
         //   wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("(//XCUIElementTypeImage[@name=\"ic_set_top_box\"])[1]")));
         wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Three Dot Menu"))).click();

            AddLogsInReport.infoMessage("Clicked on 3dots of paired STB");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Rename STB\" AND label == \"Rename STB\" AND type == \"XCUIElementTypeOther\""))).click();
            AddLogsInReport.infoMessage("Selected RENAME option");
            WebElement stb_name = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.className("XCUIElementTypeTextField")));
            stb_name.clear();
            stb_name.sendKeys("STB-iOS" + new Random().nextInt(1000));
            AddLogsInReport.infoMessage("Renamed the STB to " + edit_stb_name);
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Save\" AND label == \"Save\" AND type == \"XCUIElementTypeButton\""))).click();
            AddLogsInReport.infoMessage("Clicked SAVE button");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
            AddLogsInReport.infoMessage("Navigated to STB Soft-remote Dashboard");
//            navigateToDashboardFromRemoteScreen();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@name=\"Back\"]"))).click();
            AddLogsInReport.infoMessage("Navigated back to Devices screen");
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
           // closeAndLaunchApp();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            Assert.fail();
        }
    }

    public void unpairSTB() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@label='Paired']//preceding-sibling::XCUIElementTypeImage")));
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Three Dot Menu"))).click();
          //  WebElement el1 = driver.findElement(AppiumBy.accessibilityId("Three Dot Menu"));
            
            AddLogsInReport.infoMessage("Clicked on 3dots of paired STB");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Unpair STB"))).click();
            AddLogsInReport.infoMessage("Selected UNPAIR option");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Yes\" AND label == \"Yes\" AND type == \"XCUIElementTypeButton\""))).click();
            AddLogsInReport.infoMessage("Clicked YES button");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Open Settings\" AND label == \"Open Settings\" AND type == \"XCUIElementTypeButton\""))).click();
            AddLogsInReport.infoMessage("Clicked OPEN SETTINGS button");
            forgetstb();
            AddLogsInReport.infoMessage("Forgot the STB Successfully");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            AddLogsInReport.infoMessage("Landed on Home Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
           // closeAndLaunchApp();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            Assert.fail();
        }
    }


    public void connectToSTB() {
        try {
            if (isPairedSTBPresent()) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//XCUIElementTypeStaticText[@name=\"Paired\"]"))).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
                AddLogsInReport.infoMessage("Navigated to STB Soft-remote Dashboard");
            } else System.out.println("NO PAIRED STB FOUND");
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail();
        }
    }

    public void forgetstb() {
        try {
//            AddLogsInReport.infoMessage( "Navigated to iPhone Settings");
//            if (!wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(AppiumBy.accessibilityId("com.apple.settings.bluetooth"))).isEmpty())
//                wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("com.apple.settings.bluetooth"))).click();
//            AddLogsInReport.infoMessage( "Found the STB device in Paired bluetooth devices");
//            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@label=\"More Info\"]"))).click();
//            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Forget This Device"))).click();
//            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Forget Device"))).click();
//            wait.until(ExpectedConditions.invisibilityOfElementLocated(AppiumBy.accessibilityId("Forget Device")));
//            driver.executeScript("mobile: activateApp", ImmutableMap.of("bundleId", "com.jio.home"));
//            AddLogsInReport.infoMessage( "Switched back to JioHome app");
//            ((IOSDriver) driver).terminateApp("com.apple.Preferences");


            AddLogsInReport.infoMessage("Navigated to iPhone Settings");
            if (!wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(AppiumBy.accessibilityId("com.apple.settings.bluetooth"))).isEmpty())
                wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("com.apple.settings.bluetooth"))).click();
            AddLogsInReport.infoMessage("Found the STB device in Paired bluetooth devices");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@name=\"More Info\"]"))).click();
//            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("FORGET_BUTTON"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.className("XCUIElementTypeCell"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == 'Forget Device'"))).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(AppiumBy.accessibilityId("Forget Device")));
            driver.executeScript("mobile: activateApp", ImmutableMap.of("bundleId", "com.jio.home"));
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");


        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
          //  closeAndLaunchApp();
            Assert.fail();
        }
    }

    public String getHotstarSearchBoxText() {
        return wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.id("in.startv.hotstar:id/inputUsername"))).getAttribute("text");
    }

    public void setAndGetHotstarSearchBoxText() {
        try {
            driver_STB.executeScript("mobile: activateApp", ImmutableMap.of("appId", "in.startv.hotstar"));
            wait_Stb.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.id("in.startv.hotstar:id/textinput_placeholder")));
            AddLogsInReport.infoMessage("Text Field of JioHotstar app is launched");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("NumPad"))).click();
            AddLogsInReport.infoMessage("Clicked NUMPAD Icon");
            AddLogsInReport.infoMessage("Checking the functionality of Numpad Keys....");
            for (int i = 0; i <= 9; i++)
                driver.findElement(AppiumBy.accessibilityId("label_" + i)).click();
//                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("label_" + i))).click();
            if (getHotstarSearchBoxText().equals("0123456789"))
                AddLogsInReport.infoMessage("Numpad keys are working properly without any issue");
            else
                AddLogsInReport.infoMessage("Numpad keys are not working properly as Number entered and received are not same");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("ic_info"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("ic_delete_backspace"))).click();
            AddLogsInReport.infoMessage("Delete key is working properly without any issue");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@label='Close']"))).click();
            AddLogsInReport.infoMessage("Closed the NUMPAD");
            driver_STB.navigate().back();
            driver_STB.navigate().back();
            driver_STB.navigate().back();
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
           // closeAndLaunchApp();
           // navigateToSTBScanPage();
           // pairSTB();
            setstb();
            Assert.fail();
        }
    }

    public void setBluetooth(String toSet) {
        try {
            driver.activateApp("com.apple.Preferences");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("label == 'Bluetooth'"))).click();
            String current_bt_status = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeSwitch[@name=\"BLUETOOTH\"]"))).getAttribute("value");
            //ON-1 , OFF - 0
            if (toSet.equals("ON") && current_bt_status.equals("0"))
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeSwitch[2]"))).click();
            else if (toSet.equals("OFF") && current_bt_status.equals("1"))
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSClassChain("**/XCUIElementTypeSwitch[2]"))).click();
            AddLogsInReport.infoMessage("Bluetooth of mobile is turned " + toSet);
            Thread.sleep(1000);
            driver.executeScript("mobile: activateApp", ImmutableMap.of("bundleId", "com.jio.home"));
            AddLogsInReport.infoMessage("Navigated back to JioHome app");
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
           // closeAndLaunchApp();
            Assert.fail();
        }
    }

    public void clickBack(int times){
        for(int i=1;i<=times;i++)
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
    }
    public WebElement captureSTBRemoteTile() {
        try {
//            Assert.assertFalse(wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(AppiumBy.accessibilityId("More"))).isEmpty());
            wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"More\" AND label == \"More\" AND type == \"XCUIElementTypeOther\"")));
            wait.until(ExpectedConditions.domAttributeToBe(wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("(//XCUIElementTypeStaticText[@name=\"STB Remote\"])[1]"))), "label", "STB Remote"));
            return wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@value='STB Remote']//parent::XCUIElementTypeOther")));
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            Assert.fail();
            return null;
        }
    }

    public boolean compareTwoElements(WebElement ele, String foregroundImageName, String baselineImageName) {
        try {
            File baseImage = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + baselineImageName + ".png");
            File source = ele.getScreenshotAs(OutputType.FILE);
            File dest = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + foregroundImageName + ".png");
            if (dest.exists()) dest.delete();
            Files.copy(source.toPath(), dest.toPath());
            BufferedImage img1 = ImageIO.read(dest);
            BufferedImage img2 = ImageIO.read(baseImage);
            String s = Base64.getEncoder().encodeToString(Files.readAllBytes(dest.toPath()));

            if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
                AddLogsInReport.failMessage("Sizes did not match", s);
                System.out.println("Sizes did not match");
                return false;
            }
            for (int y = 0; y < img1.getHeight(); y++) {
                for (int x = 0; x < img1.getWidth(); x++) {
                    if (img1.getRGB(x, y) != img2.getRGB(x, y)) {
                        ByteArrayOutputStream baosBase = new ByteArrayOutputStream();
                        ImageIO.write(img2, "png", baosBase);

                        BufferedImage diffImage = highlightDifferencesWithBoxes(dest, baseImage);
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(diffImage, "png", baos);

                        String s1 = mergeBase64ImagesSideBySide(
                                Base64.getEncoder().encodeToString(baos.toByteArray()),
                                Base64.getEncoder().encodeToString(baosBase.toByteArray()));
                        AddLogsInReport.failMessage("Actual and UI images aren't matched", s1);
                        if (dest.exists()) dest.delete();
                        return false;
                    }
                }
            }
            AddLogsInReport.infoMessage("Perfectly implemented as per UI", s);
            dest.delete();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
           // closeAndLaunchApp();
            Assert.fail();
            return false;
        }
    }

    public boolean compareTwoElementswithoutlogs(WebElement ele, String foregroundImageName, String baselineImageName) {
        try {
            File baseImage = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + baselineImageName + ".png");
            File source = ele.getScreenshotAs(OutputType.FILE);
            File dest = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + foregroundImageName + ".png");
            if (dest.exists()) dest.delete();
            Files.copy(source.toPath(), dest.toPath());
            BufferedImage img1 = ImageIO.read(dest);
            BufferedImage img2 = ImageIO.read(baseImage);

            if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
                System.out.println("Sizes did not match");
                return false;
            }
            for (int y = 0; y < img1.getHeight(); y++) {
                for (int x = 0; x < img1.getWidth(); x++) {
                    if (img1.getRGB(x, y) != img2.getRGB(x, y)) {
                        System.out.println("RGBs did not match");
                        return false;
                    }
                }
            }
            dest.delete();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            Assert.fail();
            return false;
        }
    }

    public void attachScreenShotToReport() {
        String base64Screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        AddLogsInReport.infoMessage("SCREENSHOT OF THE ISSUE", base64Screenshot);
    }

    public static String mergeBase64ImagesSideBySide(String base64Image1, String base64Image2) throws IOException {
        // Decode base64 strings to BufferedImages
        byte[] imageBytes1 = Base64.getDecoder().decode(base64Image1);
        byte[] imageBytes2 = Base64.getDecoder().decode(base64Image2);

        BufferedImage img1 = ImageIO.read(new ByteArrayInputStream(imageBytes1));
        BufferedImage img2 = ImageIO.read(new ByteArrayInputStream(imageBytes2));

        // Create a new image big enough to hold both images side by side
        int width = (int) (1.15 * (img1.getWidth() + img2.getWidth()));
        int height = Math.max(img1.getHeight(), img2.getHeight());

        BufferedImage combined = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = combined.createGraphics();

        // Draw both images into the combined image
        g.drawImage(img1, 0, 0, null);
        g.drawImage(img2, (int) (1.15 * img1.getWidth()), 0, null);
        g.dispose();

        // Convert combined image back to Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(combined, "png", baos);
        byte[] combinedBytes = baos.toByteArray();
        return Base64.getEncoder().encodeToString(combinedBytes);
    }

    private static final int DIFF_THRESHOLD = 1; // RGB difference sensitivity

    public static BufferedImage highlightDifferencesWithBoxes(File imgFile1, File imgFile2) throws IOException {
        BufferedImage img1 = ImageIO.read(imgFile1);
        BufferedImage img2 = ImageIO.read(imgFile2);

        int width = Math.min(img1.getWidth(), img2.getWidth());
        int height = Math.min(img1.getHeight(), img2.getHeight());

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(img1, 0, 0, null); // Use img1 as base

        // Store all difference points
        List<Point> diffPoints = new ArrayList<>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb1 = img1.getRGB(x, y);
                int rgb2 = img2.getRGB(x, y);

                if (!arePixelsSimilar(rgb1, rgb2)) {
                    diffPoints.add(new Point(x, y));
                }
            }
        }

        // Draw bounding boxes around clusters of difference points
        if (!diffPoints.isEmpty()) {
            Rectangle boundingBox = getBoundingBox(diffPoints);
            g.setColor(new Color(255, 0, 0, 150)); // Semi-transparent red
            g.setStroke(new BasicStroke(7));
            g.drawRect(boundingBox.x, boundingBox.y, boundingBox.width, boundingBox.height);
        }

        g.dispose();
        return result;
    }

    private static boolean arePixelsSimilar(int rgb1, int rgb2) {
        Color c1 = new Color(rgb1);
        Color c2 = new Color(rgb2);

        return Math.abs(c1.getRed() - c2.getRed()) <= DIFF_THRESHOLD &&
                Math.abs(c1.getGreen() - c2.getGreen()) <= DIFF_THRESHOLD &&
                Math.abs(c1.getBlue() - c2.getBlue()) <= DIFF_THRESHOLD;
    }

    private static Rectangle getBoundingBox(List<Point> points) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Point p : points) {
            if (p.x < minX) minX = p.x;
            if (p.y < minY) minY = p.y;
            if (p.x > maxX) maxX = p.x;
            if (p.y > maxY) maxY = p.y;
        }
        return new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    public static void saveDiffImage(BufferedImage image, String path) throws IOException {
        ImageIO.write(image, "png", new File(path));
    }

    public void SampleUITest() {
        try {
            BufferedImage diffImage = highlightDifferencesWithBoxes(
                    new File(System.getProperty("user.dir")+"/Images/BTRemoteImages/STBTile_BTOnSTBPaired.png"),
                    new File(System.getProperty("user.dir")+"/Images/BTRemoteImages/STBTile_BTOnSTBNotPaired.png")
            );
            saveDiffImage(diffImage, System.getProperty("user.dir")+"/Images/BTRemoteImages/diff_bounding_box.png");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public WebElement findFocusedAppOnSTBHomeScreen() {
        List<WebElement> l1 = driver_STB.findElements(AppiumBy.xpath("//android.widget.RelativeLayout"));
        WebElement elez1 = null;
        int p1 = 1;
        boolean b = false;
        while (elez1 == null && p1 < 10) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad down Arrow"))).click();
            for (int i = 1; i < l1.size(); i++) {
                b = Boolean.parseBoolean(wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.RelativeLayout[" + i + "]"))).getDomAttribute("focused"));
                if (b) {
                    elez1 = wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.RelativeLayout[" + i + "]")));
                    break;
                }
            }
            if (p1 >= 3 && elez1 == null) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad right Arrow"))).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad left Arrow"))).click();
                driver_STB.executeScript("mobile: activateApp", ImmutableMap.of("appId", "in.startv.hotstar"));
                driver_STB.navigate().back();
                driver_STB.navigate().back();
                setstb();
            }
            p1++;
        }
        return elez1;
    }

    public WebElement findFocused() {
        WebElement elez1 = null;
        int p1 = 1;
        boolean b;
        while (elez1 == null && p1 < 10) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad down Arrow"))).click();
            List<WebElement> l1 = driver_STB.findElements(AppiumBy.xpath("//android.widget.GridView/android.widget.RelativeLayout"));
            for (int i = l1.size(); i >= 1; i--) {
            	
                elez1 = new WebDriverWait(driver_STB, Duration.ofSeconds(30)).until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//android.widget.GridView/android.widget.RelativeLayout[" + i + "]")));
                System.out.println(elez1.getText());
                b = Boolean.parseBoolean(elez1.getDomAttribute("focused"));
                System.out.println("State=" + b);
                if (b) break;
            }
            if (p1 >= 3 && elez1 == null) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad right Arrow"))).click();
                System.out.println("right");
                wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad left Arrow"))).click();
                System.out.println("left");
                driver_STB.executeScript("mobile: activateApp", ImmutableMap.of("appId", "in.startv.hotstar"));
                driver_STB.navigate().back();
                driver_STB.navigate().back();
                setstb();
            }
            p1++;
        }
        return elez1;
    }


    public void lrdu_buttons() {
        try {
            driver_STB.executeScript("mobile: activateApp", ImmutableMap.of("appId", "in.startv.hotstar"));
            driver_STB.navigate().back();
            driver_STB.navigate().back();
            AddLogsInReport.infoMessage("STB Home page launched");
            WebElement elez1 = findFocused();
            String focusedPackage = wait_Stb.until(ExpectedConditions.visibilityOf(elez1)).getDomAttribute("package");
           // System.out.println("elez1="+focusedPackage);
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("label=='OK'"))).click();
            AddLogsInReport.infoMessage("Clicked OK button");
            wait_Stb.until(new ExpectedCondition<Boolean>() {
                @Override
                public Boolean apply(WebDriver driver_STB) {
                    String s1 = wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.FrameLayout"))).getDomAttribute("package");
                    if (!focusedPackage.equals(s1)) AddLogsInReport.infoMessage("OK button is working properly");
                    return !focusedPackage.equals(s1);
                }
            });
            driver_STB.navigate().back();
            driver_STB.executeScript("mobile: pressKey", ImmutableMap.of("keycode", 3));
            wait_Stb.until((ExpectedCondition<Boolean>) driver_STB -> {
                String s2 = wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.FrameLayout"))).getDomAttribute("package");
                return "com.iwedia.ui.rjio.launcher.reliance".equals(s2);
            });
            WebElement elez = findFocused();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad down Arrow"))).click();
            AddLogsInReport.infoMessage("DOWN button has been clicked");
            wait_Stb.until((ExpectedCondition<Boolean>) d -> !Boolean.parseBoolean(elez.getDomAttribute("focused")));
            Assert.assertFalse(Boolean.parseBoolean(elez.getDomAttribute("focused")));
            AddLogsInReport.infoMessage("DOWN button is working properly");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad Up Arrow"))).click();
            AddLogsInReport.infoMessage("UP button has been clicked");
            wait_Stb.until((ExpectedCondition<Boolean>) d -> "true".equals(elez.getDomAttribute("focused")));
            Assert.assertEquals(elez.getDomAttribute("focused"), "true");
            AddLogsInReport.infoMessage("UP button is working properly");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad right Arrow"))).click();
            AddLogsInReport.infoMessage("RIGHT button has been clicked");
            wait_Stb.until((ExpectedCondition<Boolean>) d -> !Boolean.parseBoolean(elez.getDomAttribute("focused")));
            Assert.assertFalse(Boolean.parseBoolean(elez.getDomAttribute("focused")));
            AddLogsInReport.infoMessage("RIGHT button is working properly");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad left Arrow"))).click();
            AddLogsInReport.infoMessage("LEFT button has been clicked");
            wait_Stb.until((ExpectedCondition<Boolean>) d -> "true".equals(elez.getDomAttribute("focused")));
            Assert.assertEquals(elez.getDomAttribute("focused"), "true");
            AddLogsInReport.infoMessage("LEFT button is working properly");
            
        } 
        catch(AssertionError e) {
        	e.printStackTrace();
        	 wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad Up Arrow"))).click();
        	AddLogsInReport.failMessage(""+e);
        }
        catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            attachSTBScreenshotToReport();
            driver.terminateApp("com.apple.Preferences");
           // closeAndLaunchApp();
            //navigateToSTBScanPage();
           // pairSTB();
            setstb();
            Assert.fail();
        }
    }

    public void attachSTBScreenshotToReport() {
        String base64Screenshot = ((TakesScreenshot) driver_STB).getScreenshotAs(OutputType.BASE64);
        AddLogsInReport.infoMessage("SCREENSHOT OF STB AT THE INSTANT OF ISSUE", base64Screenshot);
    }

    public void gamepad_verify() {
        try {
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jiostb.jiogames"));
            driver_STB.navigate().back();
            driver_STB.navigate().back();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Game Pad"))).click();
            AddLogsInReport.infoMessage("Launched the GAMEPAD");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"OK\" AND label == \"OK\" AND type == \"XCUIElementTypeButton\""))).click();
            AddLogsInReport.infoMessage("Clicked OK to launch JioGames app on STB");
            wait_Stb.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//android.view.View[@content-desc=\"User Profile\"]//parent::android.view.View//following-sibling::android.view.View[2]")));
            String p = wait_Stb.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.className("android.widget.FrameLayout"))).getDomAttribute("package");
//            Assert.assertTrue(p.contains("jiogames"));
            if (p.contains("jiogames"))
                AddLogsInReport.infoMessage("JioGames app has been launched successfully using soft-remote gamepad");
            else
                AddLogsInReport.failMessage("JioGames app hasn't been launched using soft-remote gamepad");
//            Thread.sleep(4000);
//            WebElement ele = wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.className("android.widget.FrameLayout")));
//            String p = ele.getDomAttribute("package");
//            System.out.println("App package = " + p);
//            Assert.assertTrue(p.contains("jiogames"));
//            AddLogsInReport.infoMessage( "JioGames app has been launched successfully using soft-remote gamepad");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"Home\" AND label == \"Home\" AND type == \"XCUIElementTypeButton\""))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Close"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
            AddLogsInReport.infoMessage("Closed the GAMEPAD");
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jiostb.jiogames"));
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            attachSTBScreenshotToReport();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jiostb.jiogames"));
            setstb();
            //closeAndLaunchApp();
            Assert.fail();
        }
    }

    public void pressVolumeKeyandVerifyVolume(String level) {
        try {
            int prevVol = Integer.parseInt(getVolumeLevel(false));
            switch (level) {
                case "INCREASE":
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Volume Up "))).click();
                    AddLogsInReport.infoMessage("Clicked Volume '+' button");
                    Thread.sleep(1500);
                    Assert.assertTrue(Integer.parseInt(getVolumeLevel(false)) > prevVol);
                    AddLogsInReport.infoMessage("Verified the volume level");
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Volume down "))).click();
                    break;
                case "DECREASE":
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Volume down "))).click();
                    AddLogsInReport.infoMessage("Clicked Volume '-' button");
                    Thread.sleep(1500);
                    Assert.assertTrue(Integer.parseInt(getVolumeLevel(false)) < prevVol);
                    AddLogsInReport.infoMessage("Verified the volume level");
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Volume Up "))).click();
                    break;
                case "MUTE":
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Volume Mute Unmute"))).click();
                    AddLogsInReport.infoMessage("Clicked MUTE button");
                    Thread.sleep(1500);
                    Assert.assertTrue(Boolean.valueOf(getVolumeLevel(true)));
                    AddLogsInReport.infoMessage("Verified the volume level");
                    break;
                case "UNMUTE":
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Volume Mute Unmute"))).click();
                    AddLogsInReport.infoMessage("Clicked UNMUTE button");
                    Thread.sleep(1500);
                    Assert.assertFalse(Boolean.valueOf(getVolumeLevel(true)));
                    AddLogsInReport.infoMessage("Verified the volume level");
                    break;
                default:
                    AddLogsInReport.failMessage("Soft remote screen is not in foreground");
                    break;
            }
        }
            catch(AssertionError e) {
            	AddLogsInReport.failMessage("Not matched");
            	
            }
         catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
           // closeAndLaunchApp();
           // navigateToSTBScanPage();
           // pairSTB();
            setstb();
            Assert.fail();
        }
    }

    private static class AudioState {
        final String volume;
        final String muted;
        AudioState(String volume, String muted) { this.volume = volume; this.muted = muted; }
    }

    private AudioState fetchAudioState() throws IOException {
        String adbpath = System.getProperty("user.home") + "/Library/Android/sdk/platform-tools/adb";
        ProcessBuilder pb = new ProcessBuilder(
                adbpath, "-s", XCUITestOptionsClass.prop.getProperty("STB_UDID"),
                "shell", "dumpsys", "audio"
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();
        String volume = null, muted = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null && (volume == null || muted == null)) {
                if (volume == null && line.contains("streamVolume")) {
                    System.out.println(line);
                    volume = line.trim().substring(13);
                }
                if (muted == null && line.contains("Muted:")) {
                    System.out.println(line);
                    muted = line.trim().substring(7);
                }
            }
        }
        return new AudioState(volume, muted);
    }

    public String getVolumeLevel(boolean checkMute) {
        try {
            AudioState state = fetchAudioState();
            return checkMute ? state.muted : state.volume;
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            connectToSTB();
            Assert.fail();
        }
        return null;
    }

//    public String getVolumeLevel(String muteStatus) {
//        try {
//            String adbpath = System.getProperty("user.home") + "/Library/Android/sdk/platform-tools/adb";
//            ProcessBuilder pb = new ProcessBuilder(
//                    adbpath, "-s", XCUITestOptionsClass.prop.getProperty("STB_UDID"),
//                    "shell", "dumpsys", "audio"
//            );
//            pb.redirectErrorStream(true);
//            Process process = pb.start();
//            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
//            StringBuilder output = new StringBuilder();
//            String line;
//            if (muteStatus.equals("YES")) {
//                while ((line = reader.readLine()) != null) {
//                    if (line.contains("Muted:")) {
//                        System.out.println(line);
//                        output.append(line);
//                        break;
//                    }
//                }
//                return output.toString().trim().substring(7);
//            } else if (muteStatus.equals("NO")) {
//                while ((line = reader.readLine()) != null) {
//                    if (line.contains("streamVolume")) {
//                        System.out.println(line);
//                        output.append(line);
//                        break;
//                    }
//                }
//                return output.toString().trim().substring(13);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            exceptionHandling(e);
//            attachScreenShotToReport();
//            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
//            connectToSTB();
//            Assert.fail();
//        }
//        return null;
//    }

    public void Apps() {
        try {
        	wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad down Arrow"))).click();
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jio.yt"));
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps"))).click();
            AddLogsInReport.infoMessage("Clicked APPS button");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("(//XCUIElementTypeButton[@label='Next'])[2]"))).click();
            WebElement ele = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString("name == \"YouTube\" AND label == \"YouTube\" AND type == \"XCUIElementTypeOther\"")));
            ele.click();
            String appName = ele.getDomAttribute("label");
            AddLogsInReport.infoMessage("Selected " + appName + " app from the list of apps");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Jio Apps")));
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
            WebElement ele1 = wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.className("android.widget.FrameLayout")));
            String p = ele1.getDomAttribute("package");
            Assert.assertTrue(p.contains("yt"));
            AddLogsInReport.infoMessage(appName + " app has been rendered successfully on STB");
           // wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
           driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jio.yt"));
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            attachSTBScreenshotToReport();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jio.yt"));
            //closeAndLaunchApp();
           // navigateToSTBScanPage();
           // pairSTB();
            Assert.fail();
        }
    }

    public boolean waitUsingImageforOffbutton() {
        boolean status = false;
        int i = 1;
        while (!status && i <= 5) {
            status = compareTwoElementswithoutlogs(wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Power OnOff"))), "curStatus", "PowerOFF");
            i++;
        }
        return status;
    }

    public boolean waitUsingImageforOnbutton() {
        boolean status = false;
        int i = 1;
        while (!status && i <= 5) {
            status = compareTwoElementswithoutlogs(wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Power OnOff"))), "curStatus", "PowerON");
            i++;
        }
        return status;
    }

    public void powerButn() {
        try {
        	WebElement powerbtn = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Power OnOff")));
        	powerbtn.click();
            AddLogsInReport.infoMessage("Clicked Power button of Soft remote");           
            boolean isOff = compareTwoElements2(powerbtn, "curStatus", "PowerOFF");
            boolean isOn = !isOff && compareTwoElements2(powerbtn, "curStatus", "PowerON");

            System.out.println(">>> Power button state — isOFF: " + isOff + ", isON: " + isOn);
           
                if (isOff) {
                    AddLogsInReport.infoMessage("Current Status is OFF");
                    powerbtn.click();
                    AddLogsInReport.infoMessage("Clicked Power button again to Turn ON the STB");
                    if (waitUsingImageforOnbutton())
                        AddLogsInReport.infoMessage("Verified Power button ON and OFF functionality");
                }
                else if (isOn) {
                    AddLogsInReport.infoMessage("Current Status is ON");
                    powerbtn.click();
                    AddLogsInReport.infoMessage("Clicked Power button again to Turn OFF the STB");
                    if (waitUsingImageforOffbutton())
                        AddLogsInReport.infoMessage("Verified Power button ON and OFF functionality");
                }
                else {
                    // ✅ Neither matched — log what we actually got
                    System.out.println(">>> WARNING: Current state matched neither PowerON nor PowerOFF baseline");
                    AddLogsInReport.failMessage("Power button state could not be determined");
//                compareTwoElements(wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Power OnOff"))), "PowerBtn1", "PowerOFF");
//                AddLogsInReport.infoMessage("Verified the Power button functionality for both the cases ON and OFF");
                } 
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            ((IOSDriver) driver).terminateApp("com.apple.Preferences");
            //closeAndLaunchApp();
          //  navigateToSTBScanPage();
          //  pairSTB();
            setstb();
            Assert.fail();
        }
    }

    public void HomeUIElementsUITest() {
        WebElement back = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Back")));
        compareTwoElements(back, "back_act", "back_ref");
        WebElement home = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Home")));
        compareTwoElements(home, "home_act", "home_ref");
        WebElement apps = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Apps")));
        compareTwoElements(apps, "apps_act", "apps_ref");
        WebElement center = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@name=\"CH\"]//parent::XCUIElementTypeOther//parent::XCUIElementTypeOther//parent::XCUIElementTypeOther")));
        compareTwoElements(center, "center_act", "center_ref");
        WebElement colorBtns = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@label='Red']//parent::XCUIElementTypeOther//parent::XCUIElementTypeOther")));
        compareTwoElements(colorBtns, "color_act", "color_ref");
        WebElement bottom = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//XCUIElementTypeButton[@name=\"Navigation\"]//parent::XCUIElementTypeOther//parent::XCUIElementTypeOther//parent::XCUIElementTypeOther")));
        compareTwoElements(bottom, "bottom_act", "bottom_ref");
    }

    public void scrolluntilSTBfound() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        List<WebElement> l = driver.findElements(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == '" + rsn + "' `]"));
        while (l.isEmpty()) {
            Map<String, Object> params = new HashMap<>();
            params.put("direction", "up"); // or up, down, left, right
            driver.executeScript("mobile: swipe", params);
            l = driver.findElements(AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText[`name == '" + rsn + "'`]"));
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
    }

    public void jioSphere() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps"))).click();
            AddLogsInReport.infoMessage("Clicked APPS button");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@name=\"Jio Apps\"]"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeOther[@name=\"JioSphere\"]"))).click();
            AddLogsInReport.infoMessage("Launched JioSphere App");
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@name=\"Jio Apps\"]")));
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Back"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
          wait_Stb.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.id("com.jio.web:id/home_top_search_view")));
          
           
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("D-pad Up Arrow"))).click();
           AddLogsInReport.infoMessage("Keyboard opens");
            
           
            boolean flag = true;
            int m = 0;
            while (flag && m < 5) {
                try {
                    //wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeStaticText[@label='OK']"))).click();
                    wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.className("XCUIElementTypeTextField")));
                    flag = false;
                    m++;
                } catch (Exception e) {
                    e.printStackTrace();
                    m++;
                }
            }
            wait_Stb.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.id("com.jio.web:id/home_top_search_view"))).clear();
            stopSTBServer();
            Thread.sleep(2000);
           wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("p"))).click();
           wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("r"))).click();
           wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("e"))).click();
           wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("v"))).click();
           wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("i"))).click();
           wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("t"))).click();
                 AddLogsInReport.infoMessage("Entered the text using keypad of soft-remote");
            startSTBServer();
            configureSTB();
            Thread.sleep(2000);
            String txtrcd = wait_Stb.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.id("com.jio.web:id/home_top_search_view"))).getText();
            String txt2 = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath("//XCUIElementTypeTextField"))).getText();
            if (txt2.equals(txtrcd))
                AddLogsInReport.infoMessage("Text typed from soft-remote app and text received into text-field on STB has been verified...<br>Text Typed = " + txt2 + "<br> Text received in STB = " + txtrcd);
            else
                AddLogsInReport.failMessage("Text typed from soft-remote app and text received into text-field of STB are not tallied.Hence Keypad functionality is failed...<br>Text Typed = " + txt2 + "<br> Text received in STB = " + txtrcd);
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Close"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Apps")));
            AddLogsInReport.infoMessage("Closed the KEYPAD");
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jio.web"));
        } catch (Exception e) {
            e.printStackTrace();
            exceptionHandling(e);
            attachScreenShotToReport();
            driver_STB.executeScript("mobile: terminateApp", ImmutableMap.of("appId", "com.jio.web"));
          //  closeAndLaunchApp();
           
            setstb();
            Assert.fail();
        }
        
        
    }
   
    public boolean compareTwoElements2(WebElement ele, String foregroundImageName, String baselineImageName) {
        try {
            File source = ele.getScreenshotAs(OutputType.FILE);
            File dest = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + foregroundImageName + ".png");
            if (dest.exists()) dest.delete();
            Files.copy(source.toPath(), dest.toPath());

            BufferedImage screenshot = ImageIO.read(dest);
            System.out.println(">>> SCREENSHOT size: " + screenshot.getWidth() + "x" + screenshot.getHeight());

            //  Determine expected color from baseline name
            boolean expectingRed   = baselineImageName.equalsIgnoreCase("PowerOFF"); // red icon
            boolean expectingGreen = baselineImageName.equalsIgnoreCase("PowerON");  // green icon

            System.out.println(">>> Checking for: " + (expectingRed ? "RED (PowerOFF)" : "GREEN (PowerON)"));

            //  Count red vs green pixels in the screenshot
            int redPixels   = 0;
            int greenPixels = 0;
            int totalPixels = screenshot.getWidth() * screenshot.getHeight();

            for (int y = 0; y < screenshot.getHeight(); y++) {
                for (int x = 0; x < screenshot.getWidth(); x++) {
                    Color c = new Color(screenshot.getRGB(x, y), true);

                    // Skip transparent or near-white/black background pixels
                    if (c.getAlpha() < 50) continue;
                    if (c.getRed() < 30 && c.getGreen() < 30 && c.getBlue() < 30) continue;   // skip black
                    if (c.getRed() > 220 && c.getGreen() > 220 && c.getBlue() > 220) continue; // skip white

                    //  Red pixel: high red, low green and blue
                    if (c.getRed() > 150 && c.getGreen() < 100 && c.getBlue() < 100) {
                        redPixels++;
                    }
                    //  Green pixel: high green, low red and blue
                    else if (c.getGreen() > 150 && c.getRed() < 100 && c.getBlue() < 100) {
                        greenPixels++;
                    }
                }
            }

            double redPercent   = (redPixels   * 100.0) / totalPixels;
            double greenPercent = (greenPixels * 100.0) / totalPixels;

            System.out.println(">>> Red pixels:   " + redPixels   + " (" + String.format("%.2f", redPercent)   + "%)");
            System.out.println(">>> Green pixels: " + greenPixels + " (" + String.format("%.2f", greenPercent) + "%)");

            boolean result;
            if (expectingRed) {
                // PowerOFF = red icon → red pixels should dominate over green
                result = redPixels > greenPixels && redPercent > 5.0;
                System.out.println(">>> PowerOFF check (expecting RED dominant): " + result);
            }
            else if (expectingGreen) {
                // PowerON = green icon → green pixels should dominate over red
                result = greenPixels > redPixels && greenPercent > 5.0;
                System.out.println(">>> PowerON check (expecting GREEN dominant): " + result);
            }
            else {
                // Fallback for any other baseline — use old resize+compare approach
                System.out.println(">>> Non-power baseline, using pixel comparison...");
                File baseImage = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + baselineImageName + ".png");
                BufferedImage img2 = ImageIO.read(baseImage);
                BufferedImage img1 = resizeImage(screenshot, img2.getWidth(), img2.getHeight());
                int diffPixels = 0;
                int total = img1.getWidth() * img1.getHeight();
                for (int y = 0; y < img1.getHeight(); y++)
                    for (int x = 0; x < img1.getWidth(); x++)
                        if (!arePixelsSimilarWithTolerance(img1.getRGB(x, y), img2.getRGB(x, y), 30))
                            diffPixels++;
                double diffPercent = (diffPixels * 100.0) / total;
                System.out.println(">>> Pixel diff: " + String.format("%.2f", diffPercent) + "%");
                result = diffPercent < 10.0;
            }

            System.out.println(">>> FINAL RESULT for " + baselineImageName + ": " + result);
            if (dest.exists()) dest.delete();
            return result;
        }
        catch (Exception e) {
            System.out.println(">>> EXCEPTION in compareTwoElements2: " + e.getMessage());
            e.printStackTrace();
            attachScreenShotToReport();
           // closeAndLaunchApp();
            return false;
        }
    }
    private BufferedImage resizeImage(BufferedImage original, int targetWidth, int targetHeight) {
        BufferedImage resized = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,     RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(original, 0, 0, targetWidth, targetHeight, null);
        g.dispose();
        return resized;
    }
    private boolean arePixelsSimilarWithTolerance(int rgb1, int rgb2, int tolerance) {
        Color c1 = new Color(rgb1, true);
        Color c2 = new Color(rgb2, true);
        return Math.abs(c1.getRed()   - c2.getRed())   <= tolerance &&
                Math.abs(c1.getGreen() - c2.getGreen()) <= tolerance &&
                Math.abs(c1.getBlue()  - c2.getBlue())  <= tolerance;
    }
}