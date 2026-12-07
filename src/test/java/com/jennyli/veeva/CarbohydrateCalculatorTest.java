package com.jennyli.veeva;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(TestRunReport.class)
class CarbohydrateCalculatorTest {
    private static final String URL =
            "https://www.calculator.net/carbohydrate-calculator.html";

    private static final By AGE = By.id("cage");
    private static final By MALE = By.id("csex1");
    private static final By METRIC_HEIGHT = By.id("cheightmeter");
    private static final By METRIC_WEIGHT = By.id("ckg");
    private static final By US_HEIGHT = By.id("cheightfeet");
    private static final By US_HEIGHT_INCHES = By.id("cheightinch");
    private static final By US_WEIGHT = By.id("cpound");
    private static final By ACTIVITY = By.id("cactivity");
    private static final By SETTINGS = By.xpath("//a[contains(normalize-space(.), 'Settings')]");
    // The calculator uses a visually styled radio button with opacity: 0,
    // so wait for its presence, not visibility.
    private static final By MIFFLIN_FORMULA = By.id("cformula1");
    private static final By BODY_FAT = By.name("cfatpct");
    private static final By US_UNITS = By.linkText("US Units");
    private static final By METRIC_UNITS = By.linkText("Metric Units");
    private static final By OTHER_UNITS = By.linkText("Other Units");
    private static final By CONVERTER_FRAME = By.cssSelector("#ucframe iframe");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void openCalculator() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(AGE));
    }

    @AfterEach
    void captureScreenshotAndClose(TestInfo testInfo) throws IOException {
        if (driver == null) {
            return;
        }

        try {
            Path directory = Files.createDirectories(Path.of("target", "screenshots"));
            String filename = testInfo.getTestMethod().orElseThrow().getName() + ".png";
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(directory.resolve(filename), screenshot);
        } finally {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-01 - Verify default metric values and collapsed Settings")
    void tc01DefaultValuesAreDisplayed() {
        assertEquals("25", driver.findElement(AGE).getAttribute("value"));
        assertTrue(driver.findElement(MALE).isSelected());
        assertTrue(driver.findElement(METRIC_HEIGHT).isDisplayed());
        assertEquals("180", driver.findElement(METRIC_HEIGHT).getAttribute("value"));
        assertEquals("60", driver.findElement(METRIC_WEIGHT).getAttribute("value"));
        assertEquals("Light: exercise 1-3 times/week",
                new Select(driver.findElement(ACTIVITY)).getFirstSelectedOption().getText());
        assertTrue(driver.findElement(By.linkText("+ Settings")).isDisplayed());
    }

    @Test
    @DisplayName("TC-02 - Verify Settings values are retained after reopening")
    void tc02SettingsCanCollapseAndReopenWithoutLosingValues() {
        wait.until(ExpectedConditions.elementToBeClickable(SETTINGS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(BODY_FAT));
        wait.until(ExpectedConditions.presenceOfElementLocated(MIFFLIN_FORMULA));

        assertTrue(driver.findElement(MIFFLIN_FORMULA).isSelected());
        assertEquals("20", driver.findElement(BODY_FAT).getAttribute("value"));

        wait.until(ExpectedConditions.elementToBeClickable(SETTINGS)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(BODY_FAT));

        wait.until(ExpectedConditions.elementToBeClickable(SETTINGS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(BODY_FAT));
        wait.until(ExpectedConditions.presenceOfElementLocated(MIFFLIN_FORMULA));

        assertTrue(driver.findElement(MIFFLIN_FORMULA).isSelected());
        assertEquals("20", driver.findElement(BODY_FAT).getAttribute("value"));
    }

    @Test
    @DisplayName("TC-03 - Verify US, Metric, and Other Units")
    void tc03UnitOptionsShowTheExpectedFields() {
        wait.until(ExpectedConditions.elementToBeClickable(US_UNITS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(US_HEIGHT));
        assertTrue(driver.findElement(US_HEIGHT_INCHES).isDisplayed());
        assertTrue(driver.findElement(US_WEIGHT).isDisplayed());

        wait.until(ExpectedConditions.elementToBeClickable(METRIC_UNITS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(METRIC_HEIGHT));
        assertTrue(driver.findElement(METRIC_WEIGHT).isDisplayed());

        wait.until(ExpectedConditions.elementToBeClickable(OTHER_UNITS)).click();
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(CONVERTER_FRAME));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.tagName("body"), "Use this converter"));
        assertTrue(driver.findElement(By.tagName("body")).getText().contains("Use this converter"));
        driver.switchTo().defaultContent();

        assertTrue(driver.findElement(METRIC_HEIGHT).isDisplayed(),
                "The calculator should remain in Metric Units.");
        assertTrue(driver.findElement(METRIC_WEIGHT).isDisplayed());
    }
}
