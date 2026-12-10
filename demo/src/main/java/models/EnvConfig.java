package models;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class EnvConfig {

    private static Properties prop = null;

    //load env property infirmation
    public static void loadEnvConfigData(String env){
        try {

            String filePath = System.getProperty("user.dir")+"\\src\\test\\resources\\"+ env + ".properties";
            InputStream file = new FileInputStream(filePath);
            System.out.println(filePath);
            prop = new Properties();
            prop.load(file);

        } catch(Exception ex) {
            System.out.println("Unable to read environment data. " + ex.getMessage());
        }
    }

    //get value by key
    public static String getValue(String key) {
        return  prop.getProperty(key);
    }
    
}