package hu.softteszt.moly.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public HomePage login(String loginNameOrEmail, String password) {
        By loginField = firstVisible(
                By.id("user_session_email"),
                By.name("user_session[email]"),
                By.cssSelector("input[type='email']"),
                By.xpath("//form[@id='new_user_session']//input[@type='text']"),
                By.cssSelector("form#new_user_session input[type='text']"),
                By.cssSelector("form input[type='email']"),
                By.cssSelector("form input[type='text']")
        ).map(this::stableInputLocator)
                .orElse(By.cssSelector("form input[type='email'], form input[type='text']"));

        By passwordField = firstVisible(
                By.id("user_session_password"),
                By.name("user_session[password]"),
                By.xpath("//form[@id='new_user_session']//input[@type='password']"),
                By.cssSelector("form#new_user_session input[type='password']"),
                By.cssSelector("form input[type='password']")
        ).map(this::stableInputLocator)
                .orElse(By.cssSelector("form input[type='password']"));

        type(loginField, loginNameOrEmail);
        type(passwordField, password);
        firstClickable(
                By.cssSelector("form#new_user_session input[type='submit'][name='commit']"),
                By.xpath("//input[@type='submit' and (contains(@value, 'Belep') or contains(@value, 'Bejelentkezes') or contains(@value, 'Belépés') or contains(@value, 'Bejelentkezés'))]"),
                By.name("commit")
        ).click();
        waitForPageReady();
        return new HomePage(driver);
    }

    private By stableInputLocator(org.openqa.selenium.WebElement element) {
        String id = element.getAttribute("id");
        if (id != null && !id.isBlank()) {
            return By.id(id);
        }
        String name = element.getAttribute("name");
        if (name != null && !name.isBlank()) {
            return By.name(name);
        }
        String type = element.getAttribute("type");
        return By.cssSelector("input[type='" + type + "']");
    }
}
