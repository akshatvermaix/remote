package STB.Remote.Setup;


import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterMethod;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Parameters;

import STB.Remote.ExtentReports.AddLogsInReport;
import STB.Remote.ExtentReports.ConfigureExtentReport;
import STB.Remote.ExtentReports.ExtentReportListener;
import STB.Remote.utils.AppiumUtils;
import STB.Remote.utils.iOSFeatures;
import java.util.Properties;

public class BaseClass {

    
    StartAndStopAllServers servers;
    ExtentReportListener listener;

    public Properties prop;
    public static AppiumUtils appiumFunction;
    public static iOSFeatures iOSFunction;
    public static AndroidDriver driver_STB;
    //public static IOTDeviceOnboarding iotDeviceOnboardingMethods;

    @BeforeSuite
    @Parameters({"Device_Name_ios" ,"udid_ios" ,"platformVersion_ios" ,"port_ios"})
    public void configure(String Device_Name_ios , String udid_ios , String platformVersion_ios , String port_ios) throws InterruptedException {
servers = new StartAndStopAllServers();

        
        // Start and configure Mobile
        System.out.println("=== Starting Mobile Configuration ===");
        servers.StartAppiumServerForMobile();
        Thread.sleep(5000);
       IOSDriver driver = XCUITestOptionsClass.configureMobile(Device_Name_ios, udid_ios , platformVersion_ios , port_ios);

        if (driver == null) {
            throw new RuntimeException("Failed to initialize iOS driver");
        }
        System.out.println(">> iOS driver initialized successfully: " + driver);

        // Start and configure STB
        System.out.println("\n=== Starting STB Configuration ===");
       

        DriverFactory.setIOSDriver(driver);
AddLogsInReport.driver=DriverFactory.getIOSDriver();
        appiumFunction = new AppiumUtils(DriverFactory.getIOSDriver());
        iOSFunction = new iOSFeatures(DriverFactory.getIOSDriver());

        System.out.println("\n=== Configuration Complete ===");
    }

    
	
	@AfterSuite
    public void tearDown(){
        ConfigureExtentReport.extent.flush();
        DriverFactory.quitIOSDriver();
        DriverFactory.quitSTBDriver();

        servers.StopAppiumServerForMobile();
        servers.StopAppiumServerForSTB();
    }
}