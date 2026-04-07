package STB.Remote.ExtentReports;

import com.aventstack.extentreports.AnalysisStrategy;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.FileInputStream;
import java.util.Properties;
import java.util.Random;

public class ConfigureExtentReport {

    public static ExtentReports extent;
    static ExtentSparkReporter reporter;
    public static Properties prop;

    public static void configExtent(){
        try {
            prop = new Properties();
            FileInputStream fis = new FileInputStream(System.getProperty("user.dir") + "/src/test/java/STB/Remote/resources/EnvironmentDetails.properties");
            prop.load(fis);
            reporter = new ExtentSparkReporter("ExtentReports/JioHome Automation Testing Report - iOS-app.html");
            extent = new ExtentReports();
            reporter.config().setTimeStampFormat("hh:mm:ss");
            reporter.config().setTimelineEnabled(false);
            reporter.config().setTheme(Theme.STANDARD);
            reporter.config().thumbnailForBase64(true);
            reporter.config().setReportName("JioHome PreVIT Automation report");
            reporter.config().setDocumentTitle("JioHome Automation Report");
            extent.attachReporter(reporter);
            extent.setAnalysisStrategy(AnalysisStrategy.TEST);
            extent.setSystemInfo("Platform", "iOS");
            extent.setSystemInfo("JioHome", prop.getProperty("JioHome_iOS_app_version"));
//            extent.setSystemInfo("STB Model", prop.getProperty("STB_Model"));
//            extent.setSystemInfo("Firmware", prop.getProperty("STB_Firmware"));
//            extent.setSystemInfo("BTServer version", prop.getProperty("STB_JHRServer_version"));
            extent.setSystemInfo("Mobile", prop.getProperty("iOS_Device_Model"));
            extent.setSystemInfo("iOS version", prop.getProperty("iOS_Device_platformVersion"));
            extent.setSystemInfo("Log Files", "<a href='"+ prop.getProperty("Logs_link")+"' target='_blank'>View Logs</a>");
        }
        catch (Exception e) {e.printStackTrace();}
    }
}