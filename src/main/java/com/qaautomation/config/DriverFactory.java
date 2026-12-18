package com.qaautomation.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Map;

public final class DriverFactory {

    private static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);
    private static final Path DOWNLOAD_DIRECTORY = Paths.get("target", "downloads").toAbsolutePath();

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        createDownloadDirectory();

        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", DOWNLOAD_DIRECTORY.toString(),
                "download.prompt_for_download", false,
                "safebrowsing.enabled", true));

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(PAGE_LOAD_TIMEOUT);
        return driver;
    }

    private static void createDownloadDirectory() {
        try {
            Files.createDirectories(DOWNLOAD_DIRECTORY);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Could not create browser download directory: " + DOWNLOAD_DIRECTORY, exception);
        }
    }
}
