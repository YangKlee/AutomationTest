package tests;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.AccountStatusPage;
import pages.HomePage;
import pages.LoginPage;
import pages.RegisterPage;
import utils.LogUtils;
import utils.LoginData;
import utils.TestDataUtils;
import utils.UserData;

/**
 * Kiem thu chuc nang Login va Logout (du lieu lay tu .csv va .xls).
 */
public class LoginTest extends BaseTest {

    private UserData seedUser;
    private String configuredBrowser = "";

    @Parameters({"browser"})
    @BeforeClass(alwaysRun = true)
    public void seedValidLoginUser(@Optional("") String browser) {
        this.configuredBrowser = browser;
        seedUser = TestDataUtils.getSeedLoginUser();
        LogUtils.info("Tao tai khoan seed cho LoginTest: " + seedUser.getEmail());

        WebDriver setupDriver = createStandaloneDriver(browser);
        try {
            LoginPage loginPage = new LoginPage(setupDriver).open();
            RegisterPage registerPage = loginPage.startSignupExpectingRegisterPage(
                    seedUser.getName(), seedUser.getEmail());
            AccountStatusPage createdPage = registerPage.registerUser(seedUser);
            Assert.assertTrue(createdPage.isAccountCreatedVisible(), "Tao tai khoan seed that bai.");

            HomePage loggedInHome = createdPage.clickContinue();
            Assert.assertTrue(loggedInHome.isLoggedIn());
            LoginPage backToLogin = loggedInHome.logout();
            Assert.assertTrue(backToLogin.isLoginSectionVisible(), "Dang xuat sau khi tao seed user that bai.");
        } finally {
            quitQuietly(setupDriver);
        }
    }

    @DataProvider(name = "loginCsvData")
    public Object[][] loginCsvData() {
        return TestDataUtils.getLoginDataFromCsv();
    }

    @DataProvider(name = "loginExcelData")
    public Object[][] loginExcelData() {
        return TestDataUtils.getLoginDataFromExcel("LoginUsers");
    }

    private void executeLoginLogoutScenario(LoginData data) {
        LogUtils.info("Thuc thi kich ban Login/Logout: " + data);
        LoginPage loginPage = new LoginPage(getDriver()).open();
        Assert.assertTrue(loginPage.isLoginSectionVisible(), "Form dang nhap phai hien thi.");
        Assert.assertTrue(loginPage.getLoginHeading().equalsIgnoreCase("Login to your account"),
                "Tieu de form dang nhap phai la 'Login to your account'.");

        loginPage.login(data.getEmail(), data.getPassword());

        if (data.isSuccessExpected()) {
            HomePage homePage = new HomePage(getDriver());
            Assert.assertTrue(homePage.isLoggedIn(),
                    "Header phai hien thi 'Logged in as <username>' sau khi dang nhap dung.");
            Assert.assertEquals(homePage.getLoggedInUsername(), data.getExpectedName(),
                    "Ten nguoi dung hien thi sau dang nhap khong dung.");

            LoginPage afterLogoutPage = homePage.logout();
            Assert.assertTrue(afterLogoutPage.getCurrentUrl().contains("/login"),
                    "Sau khi Logout phai dieu huong ve trang /login.");
            Assert.assertTrue(afterLogoutPage.isSignupLoginVisible(),
                    "Lien ket 'Signup / Login' phai xuat hien lai sau khi Logout.");
        } else {
            Assert.assertTrue(loginPage.isLoginErrorDisplayed(),
                    "Thong bao loi dang nhap phai hien thi khi sai thong tin.");
            Assert.assertEquals(loginPage.getLoginErrorMessage(), data.getExpectedErrorMessage(),
                    "Noi dung thong bao loi dang nhap khong khop.");
        }
    }

    @Test(priority = 1, dataProvider = "loginCsvData",
            description = "Kiem thu Login/Logout voi du lieu tu file .csv")
    public void testLoginAndLogoutFromCsv(LoginData data) {
        executeLoginLogoutScenario(data);
    }

    @Test(priority = 2, dataProvider = "loginExcelData",
            description = "Kiem thu Login/Logout voi du lieu tu file .xls")
    public void testLoginAndLogoutFromExcel(LoginData data) {
        executeLoginLogoutScenario(data);
    }

    @AfterClass(alwaysRun = true)
    public void cleanupSeedUser() {
        if (seedUser == null) {
            return;
        }
        LogUtils.info("Don dep tai khoan seed: " + seedUser.getEmail());
        WebDriver cleanupDriver = null;
        try {
            cleanupDriver = createStandaloneDriver(configuredBrowser);
            LoginPage loginPage = new LoginPage(cleanupDriver).open();
            HomePage homePage = loginPage.loginExpectingSuccess(seedUser.getEmail(), seedUser.getPassword());
            if (homePage.isLoggedIn()) {
                AccountStatusPage deletedPage = homePage.deleteAccount();
                if (deletedPage.isAccountDeletedVisible()) {
                    deletedPage.clickContinue();
                }
            }
        } catch (Exception e) {
            LogUtils.warn("Khong the don dep tai khoan seed: " + e.getMessage());
        } finally {
            quitQuietly(cleanupDriver);
        }
    }
}
