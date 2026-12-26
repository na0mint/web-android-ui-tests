package portfolio.reporting;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FailureArtifacts {
    private FailureArtifacts() {
    }

    public static void capture(WebDriver driver, ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String name = result.getTestClass().getRealClass().getSimpleName()
                    + "-" + result.getMethod().getMethodName();
            capture(driver, name);
        }
    }

    public static void capture(WebDriver driver, String name) {
        if (!(driver instanceof TakesScreenshot screenshot)) {
            return;
        }

        try {
            byte[] png = screenshot.getScreenshotAs(OutputType.BYTES);
            Path directory = Path.of("target", "failure-artifacts");
            Files.createDirectories(directory);
            Path file = Files.createTempFile(directory, name + "-", ".png");
            Files.write(file, png);
            Reporter.log("Screenshot: " + file, true);
        } catch (IOException | RuntimeException error) {
            Reporter.log("Could not save screenshot: " + error.getMessage(), true);
        }
    }
}
