package com.qaautomation.tests.frontend;

import com.qaautomation.models.WebTableRecord;
import com.qaautomation.pages.WebTablesPage;
import com.qaautomation.tests.AllureScreenshotListener;
import com.qaautomation.tests.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Listeners(AllureScreenshotListener.class)
public class WebTablesTest extends BaseTest {

    @Test
    public void shouldAddValidRecordToTable() {
        WebTablesPage webTablesPage = new WebTablesPage(driver);
        WebTableRecord record = new WebTableRecord(
                "Ada", "Lovelace", "ada.lovelace@example.com", "36", "120000", "Engineering");

        webTablesPage.open();
        webTablesPage.submitRecord(record);

        String rowText = webTablesPage.getRecordRowText(record.email());
        assertTrue(rowText.contains(record.firstName()));
        assertTrue(rowText.contains(record.lastName()));
        assertTrue(rowText.contains(record.age()));
        assertTrue(rowText.contains(record.email()));
        assertTrue(rowText.contains(record.salary()));
        assertTrue(rowText.contains(record.department()));
    }

    @Test
    public void shouldRejectRecordWithoutFirstName() {
        WebTablesPage webTablesPage = new WebTablesPage(driver);
        WebTableRecord record = new WebTableRecord(
                "", "Lovelace", "missing.name@example.com", "36", "120000", "Engineering");

        webTablesPage.open();
        webTablesPage.submitRecord(record);

        assertTrue(webTablesPage.isFirstNameInvalid());
        assertTrue(webTablesPage.isRegistrationFormVisible());
        assertFalse(webTablesPage.isRecordPresent(record.email()));
    }

    @Test
    public void shouldRejectRecordWithInvalidEmail() {
        WebTablesPage webTablesPage = new WebTablesPage(driver);
        WebTableRecord record = new WebTableRecord(
                "Ada", "Lovelace", "invalid-email", "36", "120000", "Engineering");

        webTablesPage.open();
        webTablesPage.submitRecord(record);

        assertTrue(webTablesPage.isEmailInvalid());
        assertTrue(webTablesPage.isRegistrationFormVisible());
        assertFalse(webTablesPage.isRecordPresent(record.email()));
    }
}
