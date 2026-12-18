package com.qaautomation.pages;

import com.qaautomation.models.WebTableRecord;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WebTablesPage extends BasePage {

    private static final String URL = "https://demoqa.com/webtables";
    private static final By ADD_RECORD_BUTTON = By.id("addNewRecordButton");
    private static final By REGISTRATION_FORM = By.id("userForm");
    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By EMAIL = By.id("userEmail");
    private static final By AGE = By.id("age");
    private static final By SALARY = By.id("salary");
    private static final By DEPARTMENT = By.id("department");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By INVALID_FIRST_NAME = By.cssSelector("#firstName:invalid");
    private static final By INVALID_EMAIL = By.cssSelector("#userEmail:invalid");

    public WebTablesPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URL);
    }

    public void submitRecord(WebTableRecord record) {
        click(ADD_RECORD_BUTTON);
        type(FIRST_NAME, record.firstName());
        type(LAST_NAME, record.lastName());
        type(EMAIL, record.email());
        type(AGE, record.age());
        type(SALARY, record.salary());
        type(DEPARTMENT, record.department());
        click(SUBMIT_BUTTON);
    }

    public String getRecordRowText(String email) {
        return getText(recordRow(email));
    }

    public boolean isRecordPresent(String email) {
        return !driver.findElements(recordRow(email)).isEmpty();
    }

    public boolean isRegistrationFormVisible() {
        return waitForVisibility(REGISTRATION_FORM).isDisplayed();
    }

    public boolean isFirstNameInvalid() {
        return !driver.findElements(INVALID_FIRST_NAME).isEmpty();
    }

    public boolean isEmailInvalid() {
        return !driver.findElements(INVALID_EMAIL).isEmpty();
    }

    private By recordRow(String email) {
        return By.xpath("//tbody/tr[td[normalize-space()='" + email + "']]");
    }
}
