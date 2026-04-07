package STB.Remote.utils;



import STB.Remote.ExtentReports.AddLogsInReport;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;


import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;



public class AppiumUtils {
    public static IOSDriver driver;
    
    public AppiumUtils(IOSDriver driver){AppiumUtils.driver =driver;}

    public void setImplicitWait(int timeout){
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(timeout));}

    public void scroll(String text) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Map<String, Object> params = new HashMap<>();
        params.put("direction", "down"); // up, down, left, right
        params.put("strategy", "-android uiautomator"); // The only supported strategies are: [accessibility id, class name, -android uiautomator].
        params.put("selector", "new UiSelector().text(\""+text+"\")");
        js.executeScript("mobile: scroll", params);
        AddLogsInReport.infoMessage("Scrolled until the target item is found");
    }

//    public void validateInstallation(){
//        boolean isAppInstalled=driver.isAppInstalled(prop.getProperty("Android_App_Package"));
//        if(isAppInstalled) AddLogsInReport.infoMessage("App installation has been verified.");
//        else AddLogsInReport.infoMessage( "App is not installed.");
//    }

    public File screenshotOfWebElement(WebElement ele, String imageName) {
        try {
            File source = ele.getScreenshotAs(OutputType.FILE);
            File dest = new File(System.getProperty("user.dir") + "/Screenshots/"+imageName+".png");
            if (dest.exists()) dest.delete();
            Files.copy(source.toPath(), dest.toPath());
            return dest;
        }
        catch (Exception e){e.printStackTrace();}
        return null;
    }

    public void setWifi(String state) {
        try{
            if(state.equals("Off")){
                driver.terminateApp("com.apple.Preferences");
                driver.activateApp("com.apple.Preferences");
                driver.findElement(AppiumBy.iOSNsPredicateString("name == 'Wi-Fi'")).click();
                driver.findElement(AppiumBy.iOSNsPredicateString("name == 'Wi‑Fi' AND label == 'Wi‑Fi' AND value == '0'")).click();
                driver.terminateApp("com.apple.Preferences");
                driver.activateApp("com.jio.home");
                AddLogsInReport.infoMessage("Turned OFF the WIFI of the mobile");}
            else if(state.equals("On")){
                driver.terminateApp("com.apple.Preferences");
                driver.activateApp("com.apple.Preferences");
                driver.findElement(AppiumBy.iOSNsPredicateString("name == 'Wi-Fi'")).click();
                driver.findElement(AppiumBy.iOSNsPredicateString("name == 'Wi‑Fi' AND label == 'Wi‑Fi' AND value == '1'")).click();
                driver.terminateApp("com.apple.Preferences");
                driver.activateApp("com.jio.home");
                AddLogsInReport.infoMessage("Turned ON the WIFI of the mobile");
                Thread.sleep(3000);}
        }
        catch (Exception e){e.printStackTrace();}
    }

    public boolean compareTwoImages(File file1,File file2) {
        try {
            BufferedImage img1 = ImageIO.read(file1);
            BufferedImage img2 = ImageIO.read(file2);
            if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
                return false;}
            for (int y = 0; y < img1.getHeight(); y++) {
                for (int x = 0; x < img1.getWidth(); x++) {
                    if (img1.getRGB(x, y) != img2.getRGB(x, y)) {
                        return false;}}}
            return true;}
        catch (Exception e)
        {e.printStackTrace();
            return false;}
    }

    public void setOrientation(String orientation){
        if(orientation.equals("LANDSCAPE")) {
            driver.rotate(ScreenOrientation.LANDSCAPE);
            AddLogsInReport.infoMessage("Set the orientation of the mobile to LANDSCAPE mode");
        }
        else if(orientation.equals("PORTRAIT")){
            driver.rotate(ScreenOrientation.PORTRAIT);
            AddLogsInReport.infoMessage("Set the orientation of the mobile to PORTRAIT mode");
        }
    }

    public void scrollInsideElementW3C(WebElement ele, String direction, int times) {
        Point loc = ele.getLocation();
        Dimension size = ele.getSize();

        int startX = loc.getX() + size.getWidth() / 2;
        int startY, endY;

        if (direction.equalsIgnoreCase("up")) {
            startY = loc.getY() + (int)(size.getHeight() * 0.8);
            endY = loc.getY() + (int)(size.getHeight() * 0.2);
        } else if (direction.equalsIgnoreCase("down")) {
            startY = loc.getY() + (int)(size.getHeight() * 0.2);
            endY = loc.getY() + (int)(size.getHeight() * 0.8);
        } else {
            throw new IllegalArgumentException("Only 'up' or 'down' supported.");
        }
    }

    public void threadSleep(int millis){
        try {Thread.sleep(millis);}
        catch (Exception e){e.printStackTrace();}
    }

    public void swipeUp() {
        int width = driver.manage().window().getSize().width;
        int height = driver.manage().window().getSize().height;

        int startX = width / 2;
        int startY = (int) (height * 0.8);
        int endY = (int) (height * 0.2);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(700), PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(swipe));
    }

    public void swipeDown() {
        int width = driver.manage().window().getSize().width;
        int height = driver.manage().window().getSize().height;

        int startX = width / 2;
        int startY = (int) (height * 0.2);
        int endY = (int) (height * 0.4);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(1000), PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(swipe));
    }

    public void swipeUpUntilElementFound(WebElement element){
        boolean flag=true;
        int i=1;
        try{
            if(element.isDisplayed())
                flag=false;
        }
        catch (Exception e){}
         while(flag && i<=5)
         {
             swipeUp();
             try{
                 if(element.isDisplayed())
                        flag=false;
             }
            catch (Exception e){i++;}
         }
    }

    public void swipeUpUntilElementFoundUsingPredicateString(String predicateString){
        setImplicitWait(0);
        boolean flag=true;
        int i=1;
        try{
            if(driver.findElement(AppiumBy.iOSNsPredicateString(predicateString)).isDisplayed())
                flag=false;
        }
        catch (Exception e){}
        while(flag && i<=10)
        {
            swipeUp();
            try{
                if(driver.findElement(AppiumBy.iOSNsPredicateString(predicateString)).isDisplayed())
                    flag=false;
            }
            catch (Exception e){
                i++;
            }
        }
        setImplicitWait(10);
    }
}