package hu.softteszt.moly.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {
    private static final String BASE_URL = "https://moly.hu/";

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(BASE_URL);
        waitForPageReady();
        handleCookieControlledGateIfVisible();
        return this;
    }

    public LoginPage openLogin() {
        driver.get(BASE_URL + "belepes");
        waitForPageReady();
        handleCookieControlledGateIfVisible();
        return new LoginPage(driver);
    }

    public SearchResultsPage searchFor(String term) {
        WebElement input = visible(By.id("search_field"));
        input.clear();
        input.sendKeys(term);
        input.sendKeys(Keys.ENTER);
        waitForPageReady();
        handleCookieControlledGateIfVisible();
        return new SearchResultsPage(driver);
    }

    public boolean isLoggedIn(String expectedUserNameOrEmail) {
        String expected = expectedUserNameOrEmail.contains("@")
                ? expectedUserNameOrEmail.substring(0, expectedUserNameOrEmail.indexOf('@'))
                : expectedUserNameOrEmail;

        return firstVisible(
                By.cssSelector("body.user_logged_in"),
                By.xpath("//a[contains(@href, '/tagok/') or contains(@href, '/users/')]"),
                By.cssSelector("a[href='/kilepes'], a[href*='kilepes']"),
                By.className("user_menu")
        ).isPresent() || pageContains(expected);
    }

    public void logout() {
        handleCookieControlledGateIfVisible();
        firstClickable(
                By.cssSelector("a[href='/kilepes'], a[href*='kilepes']"),
                By.xpath("//a[contains(normalize-space(.), 'Kilépés') or contains(normalize-space(.), 'Kijelentkezés')]"),
                By.className("logout")
        ).click();
        waitForPageReady();
    }

    public boolean hasLoginEntryPoint() {
        handleCookieControlledGateIfVisible();
        return firstVisible(
                By.cssSelector("a[href='/belepes'], a[href*='belep']"),
                By.xpath("//a[contains(normalize-space(.), 'Belépés') or contains(normalize-space(.), 'Bejelentkezés')]")
        ).isPresent();
    }

    public void handleCookieControlledGateIfVisible() {
        firstDisplayedNow(
                By.xpath("//div[contains(@class, 'qc-cmp2-summary-buttons')]//button[.//span[normalize-space()='ELFOGADOM']]"),
                By.cssSelector(".qc-cmp2-summary-buttons button[mode='primary']"),
                By.cssSelector("a#leftgate span.close"),
                By.cssSelector("a#rightgate span.close")
        ).ifPresent(closeButton -> {
            try {
                closeButton.click();
            } catch (RuntimeException ignored) {
                // The gate ad is optional and may move while its own script is animating it.
            }
        });
    }
}
