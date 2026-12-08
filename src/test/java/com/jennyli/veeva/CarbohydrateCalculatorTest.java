package com.jennyli.veeva;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(TestRunReport.class)
class CarbohydrateCalculatorTest {
    private WebDriver driver;
    private CarbohydrateCalculatorPage calculator;

    @BeforeEach
    void openCalculator() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        calculator = new CarbohydrateCalculatorPage(driver);
        calculator.open();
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
        assertEquals("25", calculator.age());
        assertTrue(calculator.isMaleSelected());
        assertTrue(calculator.isMetricHeightVisible());
        assertEquals("180", calculator.metricHeight());
        assertEquals("60", calculator.metricWeight());
        assertEquals("Light: exercise 1-3 times/week", calculator.selectedActivity());
        assertTrue(calculator.isSettingsCollapsed());
    }

    @Test
    @DisplayName("TC-02 - Verify Settings values are retained after reopening")
    void tc02SettingsCanCollapseAndReopenWithoutLosingValues() {
        calculator.openSettings();
        assertTrue(calculator.isMifflinFormulaSelected());
        assertEquals("20", calculator.bodyFat());

        calculator.closeSettings();
        calculator.openSettings();
        assertTrue(calculator.isMifflinFormulaSelected());
        assertEquals("20", calculator.bodyFat());
    }

    @Test
    @DisplayName("TC-03 - Verify US, Metric, and Other Units")
    void tc03UnitOptionsShowTheExpectedFields() {
        calculator.selectUsUnits();
        assertTrue(calculator.areUsFieldsVisible());

        calculator.selectMetricUnits();
        assertTrue(calculator.isMetricWeightVisible());

        calculator.selectOtherUnits();
        assertTrue(calculator.converterIsVisible());

        assertTrue(calculator.isMetricHeightVisible(),
                "The calculator should remain in Metric Units.");
        assertTrue(calculator.isMetricWeightVisible());
    }
}
