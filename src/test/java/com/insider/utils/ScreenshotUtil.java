package com.insider.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotUtil {

    private static final String SCREENSHOT_DIR = "target/screenshot";

    private ScreenshotUtil() {
    }

    public static Path takeScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }

        try {
            if (!(driver instanceof TakesScreenshot)) {
                return null;
            }

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            File dir = new File(SCREENSHOT_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String safeName = sanitize(testName);
            Path dest = Path.of(SCREENSHOT_DIR, safeName + "_" + timestamp + ".png");

            Files.copy(src.toPath(), dest);
            return dest;

        } catch (IOException e) {
            return null;
        }
    }

    private static String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return "test";
        }
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
