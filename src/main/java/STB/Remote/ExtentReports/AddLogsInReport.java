package STB.Remote.ExtentReports;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.OutputType;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class AddLogsInReport {

    public static IOSDriver driver;

    public static void infoMessage(String message){
        ExtentReportListener.node.log(Status.INFO, message);
    }

    public static void infoMessage(String message,String base64String){
        ExtentReportListener.node.log(Status.INFO, message,MediaEntityBuilder.createScreenCaptureFromBase64String(base64String).build());
    }

    public static void failMessage(String message,String base64String){
        ExtentReportListener.node.log(Status.FAIL, MediaEntityBuilder.createScreenCaptureFromBase64String(base64String).build());
    }

    public static void failMessage(String message){
        ExtentReportListener.node.log(Status.FAIL, message);
    }

    public static void attachScreenshot(){
        String ss=driver.getScreenshotAs(OutputType.BASE64);
        ExtentReportListener.node.log(Status.INFO,"Screenshot ⤵️", MediaEntityBuilder.createScreenCaptureFromBase64String(ss).build());
    }

    private static Process scrcpyProcess;
    private static int random_no;

    public static void startRecording(String folderPath, String fileName)  {
        try {
            random_no = new Random().nextInt(1000);
            String fullPath = Paths.get(folderPath, fileName).toString();
            ProcessBuilder pb = new ProcessBuilder("scrcpy","--no-playback", "--record", "file"+random_no+".mp4");
            scrcpyProcess = pb.start();
            System.out.println("Started scrcpy recording: " + fullPath);
        }
        catch (Exception e){e.printStackTrace();}
    }

    public static String stopRecording() {
        try{
        if (scrcpyProcess != null) {
            scrcpyProcess.destroy();
            scrcpyProcess.waitFor(10, TimeUnit.SECONDS);
            System.out.println("Stopped scrcpy recording.");}
            byte[] videoBytes = Files.readAllBytes(Paths.get(System.getProperty("user.dir")+"/file"+random_no+".mp4"));
            return Base64.getEncoder().encodeToString(videoBytes);
        }
        catch (Exception e) {e.printStackTrace();return null;}
    }

    public static void attachVideo() {
//        ExtentReportListener.node.createNode("VIDEO OF THE TEST CASE EXECUTION File no:"+random_no).log(Status.INFO, MarkupHelper.createLabel("CLICK TO PLAY", ExtentColor.BLUE), MediaEntityBuilder.createVideoFromBase64String(stopRecording(),"VIDEO RECORDING...").build());
    }
}
