package STB.Remote.Setup;

import java.io.FileInputStream;
import java.util.Properties;

public class SetPropertiesFile {

    public static Properties loadPropertiesFile(String propertiesFilePath){
        try {
            Properties prop = new Properties();
            FileInputStream fis = new FileInputStream(System.getProperty("user.dir")+propertiesFilePath);
            prop.load(fis);
            return prop;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
