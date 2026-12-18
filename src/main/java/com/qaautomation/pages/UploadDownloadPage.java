package com.qaautomation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.nio.file.Path;

public class UploadDownloadPage extends BasePage {

    private static final String URL = "https://demoqa.com/upload-download";
    private static final By DOWNLOAD_BUTTON = By.id("downloadButton");
    private static final By UPLOAD_INPUT = By.id("uploadFile");
    private static final By UPLOADED_FILE_PATH = By.id("uploadedFilePath");

    public UploadDownloadPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
    }

    public void upload(Path file) {
        driver.findElement(UPLOAD_INPUT).sendKeys(file.toAbsolutePath().toString());
    }

    public String getUploadedFilePath() {
        return getText(UPLOADED_FILE_PATH);
    }

    public void downloadSampleFile() {
        click(DOWNLOAD_BUTTON);
    }
}
