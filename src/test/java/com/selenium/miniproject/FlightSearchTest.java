package com.selenium.miniproject;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.ITestResult;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import java.io.File;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightSearchTest {

    WebDriver driver;
    WebDriverWait wait;
    
    SoftAssert softAssert = new SoftAssert();

    @Parameters("browser")
    @BeforeClass
    // Setup the Browser and running in both browser (Chrome & Edge)
    public void setUp(@Optional("chrome") String browser) {
        driver = browser.equalsIgnoreCase("edge") ? new EdgeDriver() : new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        System.out.println("Browser: " + browser);
    }

    // Screenshot captured after every test method automatically
    @AfterMethod
    public void captureScreenshot(ITestResult result) throws Exception {
        String ts       = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String status   = result.isSuccess() ? "PASS" : "FAIL";
        String fileName = result.getMethod().getMethodName() + "_" + status + "_" + ts + ".png";
        File   src      = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Path   dir      = Paths.get(System.getProperty("user.dir"), "screenshots");
        Files.createDirectories(dir);
        Files.copy(src.toPath(), dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot: " + fileName);
    }

    // TC-01: Launch IRCTC site
    @Test(priority = 1)
    public void tc01_LaunchSite() {
        driver.get("https://www.air.irctc.co.in/");
        softAssert.assertTrue(driver.getCurrentUrl().contains("irctc"), "Site not loaded");
        System.out.println("TC-01 | " + driver.getTitle());
        softAssert.assertAll();
    }

    // TC-02: Type "Hyd" in Origin and select HYDERABAD from suggestions
    @Test(priority = 2)
    public void tc02_FromCity() {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//input[@type='text' and contains(@class,'form-control')])[1]")));
        input.click();
        input.sendKeys("Hyd");
        pause(1800);
        selectSuggestion("HYDERABAD");
        System.out.println("TC-02 | HYDERABAD selected");
    }

    // TC-03: Type "Pune" in Destination and select PUNE — date picker opens automatically
    @Test(priority = 3)
    public void tc03_ToCity() {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//input[@type='text' and contains(@class,'form-control')])[2]")));
        input.click();
        input.sendKeys("Pune");
        pause(1800);
        selectSuggestion("PUNE");
        pause(1200);
        System.out.println("TC-03 | PUNE selected");
    }

    // TC-04: Click today's date — today's Date in IRCTC calendar DOM
    @Test(priority = 4)
    public void tc04_SelectDate() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'rdeparturedate')]")));

        List<WebElement> today = driver.findElements(
                By.xpath("//td[@class='date']//span[contains(@class,'act active-red')]"));
        if (!today.isEmpty()) {
            jsClick(today.get(0));
        } else {
            List<WebElement> available = driver.findElements(By.xpath(
                    "//td[@class='date']//span[contains(@class,'act') and not(contains(@class,'dimmed'))]"));
            if (!available.isEmpty()) jsClick(available.get(0));
        }
        pause(800);
        System.out.println("TC-04 | Date selected: " + LocalDate.now());
    }

    // TC-05: Open traveller panel and select Business class
    @Test(priority = 5)
    public void tc05_SelectClass() {
        // Open panel
        wait.until(ExpectedConditions.elementToBeClickable(By.id("noOfpaxEtc"))).click();
        pause(800);

        // Select Business
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("TravellerEconomydropdown")));
        new Select(driver.findElement(By.id("travelClass"))).selectByValue("Business");
        pause(400);

        // Close panel
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        pause(400);
        System.out.println("TC-05 | Business class selected");
    }

    // TC-06: Click Search; if validation alert appears, dismiss and retry
    @Test(priority = 6)
    public void tc06_Search() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Search']"))).click();
        pause(2000);

        List<WebElement> alertBtn = driver.findElements(By.cssSelector("button.swal2-confirm"));
        if (!alertBtn.isEmpty()) {
            System.out.println("TC-06 | Alert: " +
                    driver.findElement(By.cssSelector(".swal2-html-container")).getText());
            alertBtn.get(0).click();
            pause(400);
            tc02_FromCity(); tc03_ToCity(); tc04_SelectDate(); tc05_SelectClass();
            driver.findElement(By.xpath("//button[normalize-space()='Search']")).click();
        }
        pause(5000);
        System.out.println("TC-06 | Search done");
    }

    // TC-07: Verify results page shows HYD and PUNE
    @Test(priority = 7)
    public void tc07_ValidateResults() {
        String body = driver.findElement(By.tagName("body")).getText().toUpperCase();
        softAssert.assertTrue(body.contains("HYD") || body.contains("HYDERABAD"), "From city missing");
        softAssert.assertTrue(body.contains("PNQ") || body.contains("PUNE"),      "To city missing");
        System.out.println("TC-07 | Validated: HYD → PNQ | " + LocalDate.now());
        softAssert.assertAll();
    }

    // TC-08: Print total flight count and names to console
    @Test(priority = 8)
    public void tc08_DisplayFlights() {
        // Wait for at least one result row to appear
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.right-searchbarbtm-in")));

        // Each flight card has one airline name 
        List<WebElement> nameElements = driver.findElements(
                By.cssSelector("div.right-searchbarbtm-in b"));

        // Each flight card has flight number 
        List<WebElement> numberElements = driver.findElements(
                By.cssSelector("div.right-searchbarbtm-in span"));

        System.out.println("══════════════════════════════════════════");
        System.out.println("  Total Flights Available: " + nameElements.size());
        System.out.println("══════════════════════════════════════════");

        for (int i = 0; i < nameElements.size(); i++) {
            String name   = nameElements.get(i).getText().trim();
            String number = (i < numberElements.size()) ? numberElements.get(i).getText().trim() : "";
            System.out.println("  " + (i + 1) + ". " + name + "  [" + number + "]");
        }

        softAssert.assertTrue(nameElements.size() > 0, "No flights found on results page");
        softAssert.assertAll();
    }

  //   TC-09: Save screenshot with timestamp to /screenshots folder
    @Test(priority = 9)
    public void tc09_Screenshot() throws Exception {
        String ts  = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File   src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Path   dir = Paths.get(System.getProperty("user.dir"), "screenshots");
        Files.createDirectories(dir);
        Files.copy(src.toPath(), dir.resolve("IRCTC_" + ts + ".png"), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("TC-09 | Screenshot saved: IRCTC_" + ts + ".png");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
        System.out.println("Browser closed");
    }

    // Click first visible suggestion matching the given text
    private void selectSuggestion(String match) {
        List<WebElement> list = driver.findElements(By.xpath(
                "//*[@role='option' or contains(@class,'ng-star-inserted') or contains(@class,'item')]"));
        for (WebElement s : list) {
            if (s.isDisplayed() && s.getText().toUpperCase().contains(match)) { s.click(); return; }
        }
    }

    // Click via JavaScript
    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    // Simple sleep utility
    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}