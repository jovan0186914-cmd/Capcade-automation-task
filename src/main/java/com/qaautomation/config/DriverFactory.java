package com.qaautomation.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;

public final class DriverFactory {

    private static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);
    private static final Path DOWNLOAD_DIRECTORY = Paths.get("target", "downloads").toAbsolutePath();
    private static final String BROWSER_PROPERTY = "browser";

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        createDownloadDirectory();

        WebDriver driver = switch (System.getProperty(BROWSER_PROPERTY, "chrome").toLowerCase(Locale.ROOT)) {
            case "chrome" -> createChromeDriver();
            case "firefox" -> createFirefoxDriver();
            case "edge" -> createEdgeDriver();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser. Set -D" + BROWSER_PROPERTY + " to chrome, firefox, or edge.");
        };
        if (!Boolean.getBoolean("headless")) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().pageLoadTimeout(PAGE_LOAD_TIMEOUT);
        return driver;
    }

    private static WebDriver createChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        configureChromiumOptions(options, "--headless=new");
        return new ChromeDriver(options);
    }

    private static WebDriver createEdgeDriver() {
        EdgeOptions options = new EdgeOptions();
        configureChromiumOptions(options, "--headless");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--disable-dev-shm-usage");
        }
        return new EdgeDriver(options);
    }

    private static WebDriver createFirefoxDriver() {
        FirefoxOptions options = new FirefoxOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("-headless");
        }
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.dir", DOWNLOAD_DIRECTORY.toString());
        options.addPreference("browser.download.useDownloadDir", true);
        options.addPreference("browser.download.manager.showWhenStarting", false);
        options.addPreference("browser.download.always_ask_before_handling_new_types", false);
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", "image/jpeg,application/octet-stream");
        options.addPreference("pdfjs.disabled", true);
        return new FirefoxDriver(options);
    }

    private static void configureChromiumOptions(ChromiumOptions<?> options, String headlessArgument) {
        if (Boolean.getBoolean("headless")) {
            options.addArguments(headlessArgument, "--window-size=1920,1080");
        }
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", DOWNLOAD_DIRECTORY.toString(),
                "download.prompt_for_download", false,
                "safebrowsing.enabled", true));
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
