package STB.Remote.utils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.Setting;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class LocatingStrategies {

    IOSDriver driver;
    FluentWait<IOSDriver> wait;

    public LocatingStrategies(IOSDriver driver){
        this.driver=driver;
        wait=new FluentWait<>(driver).pollingEvery(Duration.ofMillis(5)).withTimeout(Duration.ofSeconds(10));
        this.driver.setSettings(Map.of(
                "imageMatchThreshold", 0.7,
                "fixImageTemplateScale", true,
                "fixImageTemplateSize", true));
    }

    public void click_on_element_using_accessibility_Id(String accessibility_id){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(accessibility_id))).click();
    }

    public void click_on_element_using_XPATH(String xpath){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath))).click();
    }

    public void click_on_element_using_android_ui_automator(String ui_automator){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.androidUIAutomator(ui_automator))).click();
    }

    public void sendkeys_to_element_using_accessibility_Id(String accessibility_id,String value){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(accessibility_id))).sendKeys(value);
    }

    public void clear_editText_using_accessibility_Id(String accessibility_id){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(accessibility_id))).clear();
    }

    public void wait_for_element_to_be_visible_using_accessibility_id(String accessibility_id){
        wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId(accessibility_id)));
    }

    public void wait_for_element_to_be_visible_using_xpath(WebElement xpath){
        wait.until(ExpectedConditions.refreshed(ExpectedConditions.visibilityOf(xpath)));
    }

    public void wait_for_element_to_be_visible_using_accessibility_id(WebElement accessibility_id){
        wait.until(ExpectedConditions.visibilityOf(accessibility_id));
    }

    public String get_text_of_element_using_predicate_String(String predicate_String){
        return wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString(predicate_String))).getText();
    }

    public String get_text_of_element_using_xpath(String xpath){
        return wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath(xpath))).getText();
    }

    public String get_text_of_element_using_xpath(WebElement xpath){
        return wait.until(ExpectedConditions.visibilityOf(xpath)).getText();
    }

    public void wait_for_element_to_be_visible_using_xpath(String xpath){
        wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath(xpath)));
    }

    public void wait_for_element_to_be_clickable_using_accessibility_id(String accessibility_id){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(accessibility_id)));
    }

    public void wait_for_element_to_be_clickable_using_accessibility_id(WebElement accessibility_id){
        wait.until(ExpectedConditions.elementToBeClickable(accessibility_id));
    }

    public WebElement wait_for_element_to_be_clickable_using_xpath(String xpath){
        return wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
    }

    public void click_on_element_using_accessibility_Id(WebElement accessibility_id){
        wait.until(ExpectedConditions.elementToBeClickable(accessibility_id)).click();
    }

    public void click_on_element_using_XPATH(WebElement xpath){
        wait.until(ExpectedConditions.elementToBeClickable(xpath)).click();
    }

    public void click_on_element_using_android_ui_automator(WebElement ui_automator){
        wait.until(ExpectedConditions.elementToBeClickable(ui_automator)).click();
    }

    public void sendkeys_to_element_using_accessibility_Id(WebElement accessibility_id,String value){
        wait.until(ExpectedConditions.elementToBeClickable(accessibility_id)).sendKeys(value);
    }

    public void sendkeys_to_element_using_xpath(WebElement xpath,String value){
        wait.until(ExpectedConditions.elementToBeClickable(xpath)).sendKeys(value);
    }

    public void sendkeys_to_element_using_predicateString(WebElement predicateString,String value){
        wait.until(ExpectedConditions.visibilityOf(predicateString)).sendKeys(value);
    }

    public void sendkeys_to_element_using_predicateString(String predicateString,String value){
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSNsPredicateString(predicateString))).sendKeys(value);
    }

    public void clear_editText_using_predicateString(String predicateString){
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSNsPredicateString(predicateString))).clear();
    }

    public void clear_editText_using_accessibility_Id(WebElement accessibility_id){
        wait.until(ExpectedConditions.elementToBeClickable(accessibility_id)).clear();
    }

    public void click_on_element_using_predicateString(WebElement predicateString){
        wait.until(ExpectedConditions.elementToBeClickable(predicateString)).click();
    }

    public void click_on_element_using_predicateString(String predicateString){
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.iOSNsPredicateString(predicateString))).click();
    }

    public void wait_for_element_to_become_invisible_using_accessibility_id(WebElement accessibility_id){
        wait.until(ExpectedConditions.invisibilityOf(accessibility_id));
    }

    public void wait_for_element_to_become_visible_using_ios_predicateString(String predicateString){
        wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.iOSNsPredicateString(predicateString)));
    }

    public void wait_for_element_to_become_invisible_using_ios_predicateString(String predicateString){
        wait.until(ExpectedConditions.invisibilityOfElementLocated(AppiumBy.iOSNsPredicateString(predicateString)));
    }

    public WebElement get_webelement_using_predicate_string(String preciateString){
       return  wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.iOSNsPredicateString(preciateString)));
    }

    public void clickElementBasedOnImage(String imageName) {
        try {
            byte[] fileContent = null;
            fileContent = Files.readAllBytes(Paths.get(System.getProperty("user.dir") + "/src/main/java/STB/Remotes/Images/" + imageName + ".png"));
            String base64Image = Base64.getEncoder().encodeToString(fileContent);
            WebElement button =driver.findElement(AppiumBy.image(base64Image));
            button.click();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isImageDisplayed(String imageName) {
        try {
            driver.setSettings(Map.of(
                    "imageMatchThreshold", 0.7,
                    "fixImageTemplateScale", true,
                    "fixImageTemplateSize", true
            ));

            byte[] fileContent = null;
            fileContent = Files.readAllBytes(Paths.get(System.getProperty("user.dir") + "/src/main/java/STB/Remotes/Images/" + imageName + ".png"));
            String base64Image = Base64.getEncoder().encodeToString(fileContent);
            return driver.findElement(AppiumBy.image(base64Image)).isDisplayed();
        }
        catch (NoSuchElementException ignored) {}
        catch (Exception e){e.printStackTrace();}
        return false;
    }

    String shimmer_pc_preload_base64="";
    public void preLoadImage(String imageName){
        try {
            driver.setSettings(Map.of(
                    "imageMatchThreshold", 0.7,
                    "fixImageTemplateScale", true,
                    "fixImageTemplateSize", true
            ));

            byte[] fileContent = null;
            fileContent = Files.readAllBytes(Paths.get(System.getProperty("user.dir") + "/src/main/java/STB/Remotes/Images/" + imageName + ".png"));
            shimmer_pc_preload_base64= Base64.getEncoder().encodeToString(fileContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void waitForInvisibilityOfShimmerOfPC(){
        try {
            driver.setSettings(Map.of(
                    "imageMatchThreshold", 0.7,
                    "fixImageTemplateScale", true,
                    "fixImageTemplateSize", true
            ));
            new FluentWait<>(driver).withTimeout(Duration.ofSeconds(5)).pollingEvery(Duration.ofMillis(2)).until(ExpectedConditions.invisibilityOfElementLocated(AppiumBy.image(shimmer_pc_preload_base64)));
            System.out.println("Image disappeared");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clickElementBasedOnImage_identicalCase(String imageName,int i) {
        try {
            driver.setSetting(Setting.IMAGE_MATCH_THRESHOLD, 0.6);

            driver.setSettings(Map.of(
                    "imageMatchThreshold", 0.5,
                    "fixImageTemplateScale", true,
                    "fixImageTemplateSize", true
            ));

            byte[] fileContent = null;
            fileContent = Files.readAllBytes(Paths.get(System.getProperty("user.dir") + "/src/main/java/STB/Remotes/Images/" + imageName + ".png"));
            String base64Image = Base64.getEncoder().encodeToString(fileContent);
            List<WebElement> l=driver.findElements(AppiumBy.image(base64Image));
            System.out.println("LIST SIZE is ="+l.size());
            l.get(i).click();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
