# QA Automation Framework

Test automation for the DemoQA application, covering frontend workflows and the BookStore REST API.

## Technology

- Java 27
- Maven
- Selenium WebDriver 4.55.0
- TestNG 7.10.2
- REST Assured 7.0.1

## Prerequisites

- JDK 27 and Maven installed and available on `PATH`
- The browser you want to test installed: Chrome or Firefox
- Network access to `https://demoqa.com` for the tests

On Windows Command Prompt, if `JAVA_HOME` is not configured, set it to your JDK installation directory:

```cmd
set "JAVA_HOME=C:\Path\To\jdk-27"
set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
mvn -version
```

Replace `C:\Path\To\jdk-27` with the actual JDK path on your machine.

## Run tests

Run frontend tests (Chrome opens in a visible window by default):

```cmd
mvn -Pfrontend-tests test
```

Select a browser with the `browser` system property:

```cmd
mvn -Pfrontend-tests test -Dbrowser=chrome
mvn -Pfrontend-tests test -Dbrowser=firefox
```

Chrome is the default when `browser` is not specified. To run a selected browser headlessly, add `-Dheadless=true`.

Run backend API tests only:

```cmd
mvn -Pbackend-tests test
```

Run all tests:

```cmd
mvn test
```

Frontend tests can also run headlessly:

```cmd
mvn -Pfrontend-tests test -Dheadless=true
```

## Allure reports

Test results are written to `target/allure-results`. After running tests, generate the interactive HTML report:

```cmd
mvn allure:report
```

Open `target\site\allure-maven-plugin\index.html` in a browser. Failed frontend tests include a screenshot attachment when the browser supports screenshots. GitHub Actions uploads the Surefire reports, Allure results, and generated HTML report as artifacts.

## Continuous integration

GitHub Actions runs frontend tests headlessly in Chrome and Firefox, and runs backend tests once on pull requests targeting `main` and on pushes to `main`. Surefire reports are uploaded as separate workflow artifacts, including when tests fail.

The API base URL defaults to `https://demoqa.com`. To override it:

```cmd
mvn -Pbackend-tests test -Dapi.base.url=https://demoqa.com
```

The override must point to a compatible DemoQA API. Backend tests create uniquely named test users and delete them during cleanup.

## Coverage

- **Web Tables:** frontend table record workflows, including validation cases.
- **Upload and Download:** uploads TXT, PDF, and PNG fixtures and verifies a downloaded file.
- **BookStore API:** user creation and authentication, book collection lifecycle, and negative cases for missing authorization, unavailable ISBN, and duplicate books.

## Project layout

```text
src/
  main/java/              Selenium driver configuration
  test/java/
    com/qaautomation/api/ API configuration, specifications, and client
    com/qaautomation/tests/
      frontend/           Web Tables and upload/download tests
      backend/            BookStore API tests
  test/resources/files/   Upload test fixtures
target/
  downloads/              Files downloaded by frontend tests
  surefire-reports/       Maven test reports
```
