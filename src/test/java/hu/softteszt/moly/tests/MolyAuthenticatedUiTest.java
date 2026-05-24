package hu.softteszt.moly.tests;

import hu.softteszt.moly.pages.BookPage;
import hu.softteszt.moly.pages.HomePage;
import hu.softteszt.moly.pages.SearchResultsPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class MolyAuthenticatedUiTest {
    private static final String DEFAULT_NEPTUN_CODE = "QIKXH2";
    private static final String DEFAULT_MOLY_LOGIN = "polliposta";
    private static final String DEFAULT_MOLY_PASSWORD = "valami";

    private WebDriver driver;
    private String loginNameOrEmail;
    private String password;
    private String neptunCode;

    @BeforeClass
    public void setUp() {
        loginNameOrEmail = readSetting("molyLogin", "MOLY_LOGIN", DEFAULT_MOLY_LOGIN);
        if (loginNameOrEmail.isBlank()) {
            loginNameOrEmail = readSetting("molyEmail", "MOLY_EMAIL", DEFAULT_MOLY_LOGIN);
        }
        password = readSetting("molyPassword", "MOLY_PASSWORD", DEFAULT_MOLY_PASSWORD);
        neptunCode = readSetting("neptunCode", "NEPTUN_CODE", DEFAULT_NEPTUN_CODE);

        if (loginNameOrEmail.isBlank() || password.isBlank()) {
            throw new SkipException("MOLY_LOGIN/MOLY_PASSWORD vagy -DmolyLogin/-DmolyPassword nincs megadva.");
        }

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(readSetting("headless", "HEADLESS", "false"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        //options.addArguments("--incognito");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
        driver.manage().deleteAllCookies();
    }

    @BeforeMethod(alwaysRun = true)
    public void handleCookieControlledElementsBeforeEachTest() {
        if (driver != null) {
            new HomePage(driver).handleCookieControlledGateIfVisible();
        }
    }

    @Test(description = "Login és bejelentkezett állapot ellenőrzése")
    public void loginShouldSucceed() {
        HomePage homePage = new HomePage(driver)
                .open()
                .openLogin()
                .login(loginNameOrEmail, password);

        Assert.assertTrue(homePage.isLoggedIn(loginNameOrEmail), "Sikertelen Moly bejelentkezés.");
    }

    @Test(dependsOnMethods = "loginShouldSucceed",
            description = "Login után keresés, találati oldal es könyvoldal ellenőrzése")
    public void loggedInUserCanSearchAndOpenBook() {
        String searchTerm = "Harry Potter";

        SearchResultsPage resultsPage = new HomePage(driver).searchFor(searchTerm);
        Assert.assertTrue(resultsPage.containsSearchTerm(searchTerm),
                "A keresési találati oldal nem tartalmazza a keresett könyvcímet.");

        BookPage bookPage = resultsPage.openFirstBookResult();
        Assert.assertTrue(bookPage.isBookPage(), "A találatra kattintás után nem könyvoldal nyílt meg.");
    }

    @Test(dependsOnMethods = "loggedInUserCanSearchAndOpenBook",
            description = "Kijelentkezés és vendég állapot ellenőrzése")
    public void userCanLogout() {
        HomePage homePage = new HomePage(driver);
        homePage.logout();

        Assert.assertTrue(homePage.hasLoginEntryPoint(),
                "Kijelentkezés után nem látható a belépési lehetőség.");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private String readSetting(String systemProperty, String environmentVariable, String defaultValue) {
        String fromProperty = System.getProperty(systemProperty, "");
        if (!fromProperty.isBlank()) {
            return fromProperty.trim();
        }
        String fromEnvironment = System.getenv().getOrDefault(environmentVariable, "");
        if (!fromEnvironment.isBlank()) {
            return fromEnvironment.trim();
        }
        return defaultValue;
    }
}
