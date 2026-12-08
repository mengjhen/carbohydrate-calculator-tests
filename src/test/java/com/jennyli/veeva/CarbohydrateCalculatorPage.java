package com.jennyli.veeva;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

final class CarbohydrateCalculatorPage {
    private static final String URL =
            "https://www.calculator.net/carbohydrate-calculator.html";
    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(10);

    private static final By AGE = By.id("cage");
    private static final By MALE = By.id("csex1");
    private static final By METRIC_HEIGHT = By.id("cheightmeter");
    private static final By METRIC_WEIGHT = By.id("ckg");
    private static final By US_HEIGHT = By.id("cheightfeet");
    private static final By US_HEIGHT_INCHES = By.id("cheightinch");
    private static final By US_WEIGHT = By.id("cpound");
    private static final By ACTIVITY = By.id("cactivity");
    private static final By SETTINGS = By.xpath("//a[contains(normalize-space(.), 'Settings')]");
    private static final By MIFFLIN_FORMULA = By.id("cformula1");
    private static final By BODY_FAT = By.name("cfatpct");
    private static final By US_UNITS = By.linkText("US Units");
    private static final By METRIC_UNITS = By.linkText("Metric Units");
    private static final By OTHER_UNITS = By.linkText("Other Units");
    private static final By CONVERTER_FRAME = By.cssSelector("#ucframe iframe");

    private final WebDriver driver;
    private final WebDriverWait wait;

    CarbohydrateCalculatorPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
    }

    void open() {
        driver.get(URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(AGE));
    }

    String age() { return driver.findElement(AGE).getAttribute("value"); }
    boolean isMaleSelected() { return driver.findElement(MALE).isSelected(); }
    boolean isMetricHeightVisible() { return driver.findElement(METRIC_HEIGHT).isDisplayed(); }
    boolean isMetricWeightVisible() { return driver.findElement(METRIC_WEIGHT).isDisplayed(); }
    String metricHeight() { return driver.findElement(METRIC_HEIGHT).getAttribute("value"); }
    String metricWeight() { return driver.findElement(METRIC_WEIGHT).getAttribute("value"); }

    String selectedActivity() {
        return new Select(driver.findElement(ACTIVITY)).getFirstSelectedOption().getText();
    }

    boolean isSettingsCollapsed() {
        return driver.findElement(By.linkText("+ Settings")).isDisplayed();
    }

    void openSettings() {
        wait.until(ExpectedConditions.elementToBeClickable(SETTINGS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(BODY_FAT));
        wait.until(ExpectedConditions.presenceOfElementLocated(MIFFLIN_FORMULA));
    }

    void closeSettings() {
        wait.until(ExpectedConditions.elementToBeClickable(SETTINGS)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(BODY_FAT));
    }

    boolean isMifflinFormulaSelected() { return driver.findElement(MIFFLIN_FORMULA).isSelected(); }
    String bodyFat() { return driver.findElement(BODY_FAT).getAttribute("value"); }

    void selectUsUnits() {
        wait.until(ExpectedConditions.elementToBeClickable(US_UNITS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(US_HEIGHT));
    }

    boolean areUsFieldsVisible() {
        return driver.findElement(US_HEIGHT_INCHES).isDisplayed()
                && driver.findElement(US_WEIGHT).isDisplayed();
    }

    void selectMetricUnits() {
        wait.until(ExpectedConditions.elementToBeClickable(METRIC_UNITS)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(METRIC_HEIGHT));
    }

    void selectOtherUnits() {
        wait.until(ExpectedConditions.elementToBeClickable(OTHER_UNITS)).click();
    }

    boolean converterIsVisible() {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(CONVERTER_FRAME));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.tagName("body"), "Use this converter"));
        boolean visible = driver.findElement(By.tagName("body")).getText()
                .contains("Use this converter");
        driver.switchTo().defaultContent();
        return visible;
    }
}
