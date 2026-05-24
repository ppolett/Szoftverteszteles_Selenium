package hu.softteszt.moly.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class BookPage extends BasePage {
    public BookPage(WebDriver driver) {
        super(driver);
    }

    public boolean isBookPage() {
        return driver.getCurrentUrl().contains("/konyvek/")
                || firstVisible(By.className("book"), By.xpath("//h1")).isPresent();
    }
}
