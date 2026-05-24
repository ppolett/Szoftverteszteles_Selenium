package hu.softteszt.moly.pages;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected Optional<WebElement> firstVisible(By... locators) {
        for (By locator : locators) {
            try {
                WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                return Optional.of(element);
            } catch (TimeoutException | NoSuchElementException ignored) {
                // Continue with the next known locator variant.
            }
        }
        return Optional.empty();
    }

    protected WebElement firstClickable(By... locators) {
        for (By locator : locators) {
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(locator));
            } catch (TimeoutException | NoSuchElementException ignored) {
                // Continue with the next known locator variant.
            }
        }
        throw new NoSuchElementException("No clickable element found for locators: " + Arrays.toString(locators));
    }

    protected List<WebElement> all(By locator) {
        return driver.findElements(locator);
    }

    protected Optional<WebElement> firstDisplayedNow(By... locators) {
        for (By locator : locators) {
            for (WebElement element : driver.findElements(locator)) {
                if (element.isDisplayed()) {
                    return Optional.of(element);
                }
            }
        }
        return Optional.empty();
    }

    protected void type(By locator, String text) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void click(By locator) {
        clickable(locator).click();
    }

    protected void waitForPageReady() {
        wait.until((ExpectedCondition<Boolean>) d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected boolean pageContains(String text) {
        return driver.getPageSource().toLowerCase().contains(text.toLowerCase());
    }
}
