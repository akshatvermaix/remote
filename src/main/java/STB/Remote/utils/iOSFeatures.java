package STB.Remote.utils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;

import STB.Remote.ExtentReports.AddLogsInReport;

import static STB.Remote.ExtentReports.ConfigureExtentReport.prop;

import java.util.Map;

public class iOSFeatures {
    public static IOSDriver driver;
    AppiumUtils appiumUtils;

    public iOSFeatures(IOSDriver driver){
        iOSFeatures.driver =driver;
        appiumUtils=new AppiumUtils(driver);
    }

    public void startRecordingScreen(){driver.startRecordingScreen();}

    public String stopRecordingScreen(){return driver.stopRecordingScreen();}

    public static void killApp() {
        driver.terminateApp(prop.getProperty("iOS_app_bundleId"));
        AddLogsInReport.infoMessage("App has been killed");}

    public void killAppWithoutLogs() {
        driver.terminateApp(prop.getProperty("iOS_app_bundleId"));}

    public static void launchApp() {
        driver.activateApp(prop.getProperty("iOS_app_bundleId"));
        AddLogsInReport.infoMessage("App has been launched successfully");}

    public void launchAppWithoutLogs() {
        driver.activateApp(prop.getProperty("iOS_app_bundleId"));}

    /*
    private void clearAppData() {
        try {
            int ios_ver=Integer.parseInt(prop.getProperty("iOS_Device_platformVersion"));

            if(ios_ver>=13){
                driver.terminateApp("com.android.settings");
                killApp();
//                driver.getCurrentPackage();
                driver.activateApp("com.android.settings");
                appiumUtils.scroll("Apps");
                appiumUtils.setImplicitWait(2);
                driver.findElement(By.xpath("//android.widget.TextView[@text='Apps']")).click();
                driver.findElement(By.xpath("//android.widget.TextView[@text='App management']")).click();
                appiumUtils.scroll("JioHome");
                driver.findElement(AppiumBy.accessibilityId("JioHome")).click();
                driver.findElement(By.xpath("//android.widget.TextView[@text='Storage usage']")).click();
                driver.findElement(By.xpath("//android.widget.Button[@text='Clear data']")).click();
                driver.findElement(By.xpath("//android.widget.Button[@text='Delete']")).click();
                driver.terminateApp("com.android.settings");
                appiumUtils.setImplicitWait(10);
                AddLogsInReport.infoMessage("App data has been cleared successfully to start the setup from the beginning");
            }
            if(ios_ver<13) {
                driver.executeScript("mobile: shell", Map.of("command", "pm clear " + prop.getProperty("Android_App_Package")));
                AddLogsInReport.infoMessage("App data has been cleared successfully to start the setup from the beginning");
            }
            Thread.sleep(5000);
        }
        catch (Exception e){e.printStackTrace();}
    }
     */
}
