package STB.Remote.Setup;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.URI;
import java.time.Duration;
import java.util.Properties;





public class XCUITestOptionsClass {

    public static Properties prop;

    
    public static IOSDriver configureMobile(String Device_Name , String udid , String platformVersion , String port){
    	IOSDriver driver = null;
        try {
            prop=SetPropertiesFile.loadPropertiesFile("/src/test/java/STB/Remote/resources/EnvironmentDetails.properties");

            XCUITestOptions options= new XCUITestOptions();
            options.setDeviceName(Device_Name);
            options.setUdid(udid);
            options.setPlatformName("iOS");
            options.setBundleId(prop.getProperty("iOS_app_bundleId"));
            options.setPlatformVersion(platformVersion);
            options.setAutomationName("XCUITest");
            options.setNewCommandTimeout(Duration.ofSeconds(300));
            options.setCapability("shouldWaitForQuiescence",false);
            options.setCapability("useNewWDA",false);
            options.setCapability("noReset",true);
            options.setCapability("animationCoolOffTimeout",0);
             driver=new IOSDriver(new URI("http://127.0.0.1:"+port).toURL(),options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            System.out.println(prop.getProperty("iOS_Device_Model")+ " CONFIGURED SUCCESSFULLY");
            System.out.println("Driver created inside phone configure: " + driver);
        }
        catch (Exception e)
        { System.err.println("ERROR: Failed to configure iOS Mobile Driver");
        e.printStackTrace();
        throw new RuntimeException("Failed to initialize iOS driver", e);
    }
    return driver;
    }
   
    public static AndroidDriver configureSTB( String platformVersion ,String udid , String server_port, String device_model){
    	AndroidDriver driver_additional_device = null;
        try {
            prop=SetPropertiesFile.loadPropertiesFile("/src/test/java/STB/Remote/resources/EnvironmentDetails.properties");
            UiAutomator2Options options2 = new UiAutomator2Options();
            options2.setCapability("appium:platformVersion", platformVersion);
            options2.setCapability("udid", udid);
            options2.setCapability("appium:automationName", "uiautomator2");
          // options2.setCapability("appium:package", App_package);
            options2.setCapability("noReset", true);
            options2.setCapability("autoGrantPermissions", true);
            options2.setCapability("appium:ignoreHiddenApiPolicyError", true);
            options2.setCapability("fullReset", false);
            options2.setNewCommandTimeout(Duration.ofMillis(120000));
            options2.setAdbExecTimeout(Duration.ofMillis(120000));
            options2.setUiautomator2ServerLaunchTimeout(Duration.ofMillis(120000));
            options2.setUiautomator2ServerInstallTimeout(Duration.ofMillis(120000));
           //mv options2.skipServerInstallation();
            driver_additional_device = new AndroidDriver(new URI("http://127.0.0.1:" +server_port).toURL(), options2);
            driver_additional_device.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            System.out.println("DEVICE : " + device_model + " CONFIGURED SUCCESSFULLY");
            System.out.println("STB Driver created successfully: " + driver_additional_device);
           
        }
        catch (Exception e)
        { System.err.println("ERROR: Failed to configure STB Android Driver");
        System.err.println("Check if:");
        System.err.println("1. Appium server is running on port: " + prop.getProperty("STB_Appium_server_port"));
        System.err.println("2. STB device is connected (adb devices)");
        System.err.println("3. UDID is correct: " + prop.getProperty("STB_UDID"));
        e.printStackTrace();
        throw new RuntimeException("Failed to initialize STB driver", e);}
        return driver_additional_device;
    }

}
