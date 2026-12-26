package portfolio.driver;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.time.Duration;

import static portfolio.config.TestConfig.url;
import static portfolio.config.TestConfig.value;

public final class AndroidDriverFactory {
    private AndroidDriverFactory() {
    }

    public static AndroidDriver create() {
        String appPackage = value("mobile.appPackage");
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(value("mobile.deviceName"))
                .setAppPackage(appPackage)
                .setAppActivity(value("mobile.appActivity"))
                .setAppWaitPackage(appPackage)
                .setAppWaitActivity("*")
                .setAppWaitDuration(Duration.ofSeconds(30))
                .setNoReset(true)
                .setForceAppLaunch(true)
                .setShouldTerminateApp(true);

        String deviceId = value("mobile.udid");
        if (!deviceId.isEmpty()) {
            options.setUdid(deviceId);
        }

        return new AndroidDriver(url("mobile.serverUrl"), options);
    }
}
