package STB.Remote.Setup;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class StartAndStopAllServers {

    public static AppiumDriverLocalService service_Mob;
    public static AppiumDriverLocalService service_STB;

    // Specify path to node and appium if needed
    static String nodePath = "/usr/local/bin/node";
    static String appiumMainJs = "/usr/local/lib/node_modules/appium/build/lib/main.js";

    public void StartAppiumServerForMobile()
    {
        try {
            Properties prop=SetPropertiesFile.loadPropertiesFile("/src/test/java/STB/Remote/resources/EnvironmentDetails.properties");

            assert prop != null;
            service_Mob = new AppiumServiceBuilder()
                    .usingDriverExecutable(new File(nodePath))
                    .withAppiumJS(new File(appiumMainJs))
                    .withArgument(() -> "--relaxed-security")
                    .withArgument(() -> "--allow-insecure", "adb_shell")
                    .withArgument(() -> "--use-plugins", "images")
                    .withIPAddress("127.0.0.1")
                    .withArgument(() -> "--log-level", "debug")
                    .withLogFile(new File("appium-server-Mobile.log"))
                    .usingPort(Integer.parseInt(prop.getProperty("iOS_Appium_server_port")))
                    .build();
            service_Mob.start();
            while (!service_Mob.isRunning()){}
            System.out.println("Mobile Appium server started on: " + service_Mob.getUrl());
        }
        catch (Exception e) {e.printStackTrace();}
    }

    public void StartAppiumServerForSTB()
    {
        try{
            Properties prop=SetPropertiesFile.loadPropertiesFile("/src/test/java/STB/Remote/resources/EnvironmentDetails.properties");

            assert prop != null;
            Map<String, String> env = new HashMap<>(System.getenv());
            if (!env.containsKey("ANDROID_HOME") && !env.containsKey("ANDROID_SDK_ROOT")) {
                env.put("ANDROID_HOME", "/Users/akshat.verma/Library/Android/SDK");
                env.put("ANDROID_SDK_ROOT", "/Users/akshat.verma/Library/Android/SDK");
            }
            service_STB = new AppiumServiceBuilder()
                    .usingDriverExecutable(new File(nodePath))
                    .withAppiumJS(new File(appiumMainJs))
                    .withIPAddress("127.0.0.1")
                    .withArgument(() -> "--log-level", "error")
//                  .withLogFile(new File("appium-server-STB.log"))         // <-- Log file output here
                    .usingPort(Integer.parseInt(prop.getProperty("STB_Appium_server_port")))
                    .withEnvironment(env)
                    .build();
            service_STB.start();
            while (!service_STB.isRunning()){}
            System.out.println("STB Appium server started on: " + service_STB.getUrl());
        }
        catch (Exception e) {e.printStackTrace();}
    }

    public void StopAppiumServerForMobile()
    {
        try {
            if (service_Mob != null && service_Mob.isRunning()) {
                service_Mob.stop();
                Thread.sleep(10000);
                while (service_Mob.isRunning()){}
                System.out.println("Mobile Appium server stopped.");
            }
        }
        catch (Exception e) {e.printStackTrace();}
    }

    public void StopAppiumServerForSTB()
    {
        try {
            if (service_STB != null && service_STB.isRunning()) {
                service_STB.stop();
                Thread.sleep(10000);
                while (service_STB.isRunning()){}
                System.out.println("STB Appium server stopped.");
            }
        }
        catch (Exception e) {e.printStackTrace();}
    }
}
/*
Log Level --  Description
info	Default level. Shows general Appium logs including session creation, commands, etc.
debug	Very verbose. Shows all internal debugging logs and is useful for deep troubleshooting.
warn	Only logs warnings. Skips most routine messages.
error	Shows only error messages. Hides everything else.
fatal	Shows only fatal errors that cause the server to crash. Rarely used.
trace	Extremely detailed logging (even more than debug). For tracing fine-grained steps.
silent	No logs at all. (This level is undocumented in some cases but usually works.)
 */