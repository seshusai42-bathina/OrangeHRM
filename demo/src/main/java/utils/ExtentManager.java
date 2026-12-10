package utils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.nio.file.Files;
import java.nio.file.Path;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
public class ExtentManager {
    private static ExtentReports extent=null;
    public static ExtentReports getInstance(){
        if(extent == null){
            String timestamp = new SimpleDateFormat("MM_dd_HH_ss").format(new Date());
            Path reportDirectory = Path.of("Extent_Test");
            try {
                Files.createDirectories(reportDirectory);
            } catch (Exception e) {
                throw new IllegalStateException("Unable to create Extent report directory", e);
            }
            String reportPath = reportDirectory.resolve("Report_" + timestamp + ".html").toString();
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setReportName("Automation Report");
            spark.config().setDocumentTitle("Test Result");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("java", System.getProperty("java.version"));
        }
        return extent;
    }
}