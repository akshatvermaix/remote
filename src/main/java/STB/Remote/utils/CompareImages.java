package STB.Remote.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;

public class CompareImages {

    public boolean compareTwoElements(WebElement ele, String foregroundImageName, String baselineImageName) {
        try {
            File baseImage = new File(System.getProperty("user.dir") + "/src/main/java/STB/Remote/Images/BTRemoteImages/" + baselineImageName + ".png");
            String s = ele.getScreenshotAs(OutputType.BASE64);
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
            return false;
        }
    }
}
