package com.qaautomation.tests.frontend;

import com.qaautomation.pages.UploadDownloadPage;
import com.qaautomation.tests.AllureScreenshotListener;
import com.qaautomation.tests.BaseTest;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Listeners(AllureScreenshotListener.class)
public class UploadDownloadTest extends BaseTest {

    private static final Path UPLOAD_FILES_DIRECTORY =
            Paths.get("src", "test", "resources", "files").toAbsolutePath();
    private static final Path DOWNLOAD_FILE =
            Paths.get("target", "downloads", "sampleFile.jpeg").toAbsolutePath();
    private static final Path CHROMIUM_PARTIAL_DOWNLOAD_FILE =
            DOWNLOAD_FILE.resolveSibling(DOWNLOAD_FILE.getFileName() + ".crdownload");
    private static final Path FIREFOX_PARTIAL_DOWNLOAD_FILE =
            DOWNLOAD_FILE.resolveSibling(DOWNLOAD_FILE.getFileName() + ".part");

    @DataProvider(name = "uploadFiles")
    public Object[][] uploadFiles() {
        return new Object[][]{
                {"sample-upload.txt"},
                {"sample-upload.pdf"},
                {"sample-upload.png"}
        };
    }

    @Test(dataProvider = "uploadFiles")
    public void shouldUploadFileAndDisplayItsPath(String fileName) {
        Path uploadFile = UPLOAD_FILES_DIRECTORY.resolve(fileName);
        assertTrue(Files.isRegularFile(uploadFile), "Upload fixture does not exist: " + uploadFile);

        UploadDownloadPage page = new UploadDownloadPage(driver);
        page.open();
        page.upload(uploadFile);

        assertTrue(
                page.getUploadedFilePath().endsWith(uploadFile.getFileName().toString()),
                "Displayed path should end with the selected filename and extension");
    }

    @Test
    public void shouldDownloadValidJpegFile() throws IOException {
        Files.createDirectories(DOWNLOAD_FILE.getParent());
        Files.deleteIfExists(DOWNLOAD_FILE);
        Files.deleteIfExists(CHROMIUM_PARTIAL_DOWNLOAD_FILE);
        Files.deleteIfExists(FIREFOX_PARTIAL_DOWNLOAD_FILE);

        UploadDownloadPage page = new UploadDownloadPage(driver);
        page.open();
        page.downloadSampleFile();

        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ignored -> {
                    if (!Files.exists(DOWNLOAD_FILE)
                            || Files.exists(CHROMIUM_PARTIAL_DOWNLOAD_FILE)
                            || Files.exists(FIREFOX_PARTIAL_DOWNLOAD_FILE)) {
                        return false;
                    }
                    try {
                        return Files.size(DOWNLOAD_FILE) > 3;
                    } catch (IOException exception) {
                        throw new UncheckedIOException(
                                "Could not check the downloaded file: " + DOWNLOAD_FILE, exception);
                    }
                });

        byte[] content = Files.readAllBytes(DOWNLOAD_FILE);
        assertTrue(content.length > 3, "Downloaded JPEG should contain data");
        assertEquals(content[0] & 0xFF, 0xFF);
        assertEquals(content[1] & 0xFF, 0xD8);
        assertEquals(content[2] & 0xFF, 0xFF);
    }
}
