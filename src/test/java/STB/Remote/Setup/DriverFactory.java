package STB.Remote.Setup;

import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.android.AndroidDriver;

public class DriverFactory {

    private static ThreadLocal<IOSDriver> iosDriver = new ThreadLocal<>();
    private static ThreadLocal<AndroidDriver> stbDriver = new ThreadLocal<>();

    // ===== iOS Driver =====
    public static void setIOSDriver(IOSDriver driver) {
        iosDriver.set(driver);
    }

    public static IOSDriver getIOSDriver() {
        return iosDriver.get();
    }

    public static void quitIOSDriver() {
        if (iosDriver.get() != null) {
            iosDriver.get().quit();
            iosDriver.remove();
        }
    }

    // ===== STB Driver =====
    public static void setSTBDriver(AndroidDriver driver) {
        stbDriver.set(driver);
    }

    public static AndroidDriver getSTBDriver() {
        return stbDriver.get();
    }

    public static void quitSTBDriver() {
        if (stbDriver.get() != null) {
            stbDriver.get().quit();
            stbDriver.remove();
        }
    }
}

