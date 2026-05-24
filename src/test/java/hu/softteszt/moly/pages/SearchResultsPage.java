package hu.softteszt.moly.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SearchResultsPage extends BasePage {
    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public boolean containsSearchTerm(String term) {
        return driver.getTitle().toLowerCase().contains(term.toLowerCase()) || pageContains(term);
    }

    public BookPage openFirstBookResult() {
        firstClickable(
                By.cssSelector("a.book_selector[href*='/konyvek/']"),
                By.xpath("(//a[contains(@href, '/konyvek/')])[1]"),
                By.className("book_selector")
        ).click();
        waitForPageReady();
        return new BookPage(driver);
    }
}
