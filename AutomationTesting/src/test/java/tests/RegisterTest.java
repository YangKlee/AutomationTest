package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.AccountStatusPage;
import pages.HomePage;
import pages.LoginPage;
import pages.RegisterPage;
import utils.LogUtils;
import utils.TestDataUtils;
import utils.UserData;

/**
 * Kiem thu chuc nang dang ky tai khoan nguoi dung (du lieu lay tu .xls va .csv).
 */
public class RegisterTest extends BaseTest {

    @DataProvider(name = "registerExcelData")
    public Object[][] registerExcelData() {
        return TestDataUtils.getRegisterUsersFromExcel("RegisterUsers");
    }

    @DataProvider(name = "registerCsvData")
    public Object[][] registerCsvData() {
        return TestDataUtils.getRegisterUsersFromCsv();
    }

    private HomePage registerAccountEndToEnd(UserData user) {
        HomePage homePage = new HomePage(getDriver()).open();
        Assert.assertTrue(homePage.isHomePageVisible(), "Trang chu phai hien thi thanh cong.");

        LoginPage loginPage = homePage.goToLoginPage();
        Assert.assertTrue(loginPage.isSignupSectionVisible(), "Muc 'New User Signup!' phai hien thi.");
        Assert.assertTrue(loginPage.getSignupHeading().equalsIgnoreCase("New User Signup!"),
                "Tieu de form dang ky phai la 'New User Signup!'.");

        RegisterPage registerPage = loginPage.startSignupExpectingRegisterPage(user.getName(), user.getEmail());
        Assert.assertTrue(registerPage.isAccountInfoHeadingVisible(),
                "Trang nhap thong tin tai khoan (ENTER ACCOUNT INFORMATION) phai hien thi.");
        Assert.assertEquals(registerPage.getPrefilledName(), user.getName(),
                "Ten tren form dang ky phai duoc dien san khop voi du lieu nhap.");
        Assert.assertEquals(registerPage.getPrefilledEmail(), user.getEmail(),
                "Email tren form dang ky phai duoc dien san khop voi du lieu nhap.");

        AccountStatusPage accountCreatedPage = registerPage.registerUser(user);
        Assert.assertTrue(accountCreatedPage.isAccountCreatedVisible(), "Thong bao 'ACCOUNT CREATED!' phai hien thi.");
        Assert.assertTrue(accountCreatedPage.getAccountCreatedText().equalsIgnoreCase("ACCOUNT CREATED!"),
                "Noi dung tieu de phai la 'ACCOUNT CREATED!'.");

        HomePage loggedInHome = accountCreatedPage.clickContinue();
        Assert.assertTrue(loggedInHome.isLoggedIn(), "Trang thai 'Logged in as' phai hien thi sau khi dang ky.");
        Assert.assertEquals(loggedInHome.getLoggedInUsername(), user.getName(),
                "Ten nguoi dung dang nhap phai khop voi ten da dang ky.");
        return loggedInHome;
    }

    private void deleteLoggedInAccountAndVerify(HomePage homePage) {
        AccountStatusPage deletedPage = homePage.deleteAccount();
        Assert.assertTrue(deletedPage.isAccountDeletedVisible(), "Thong bao 'ACCOUNT DELETED!' phai hien thi.");
        Assert.assertTrue(deletedPage.getAccountDeletedText().equalsIgnoreCase("ACCOUNT DELETED!"),
                "Noi dung tieu de phai la 'ACCOUNT DELETED!'.");
        deletedPage.clickContinue();
    }

    @Test(priority = 1, dataProvider = "registerExcelData",
            description = "Dang ky tai khoan moi tu du lieu .xls, dang xuat, dang nhap lai va xoa tai khoan")
    public void testRegisterAndDeleteUserFromExcel(UserData user) {
        LogUtils.info("Chay test Register tu Excel: " + user);
        HomePage homePage = registerAccountEndToEnd(user);

        LoginPage loginPage = homePage.logout();
        Assert.assertTrue(loginPage.isLoginSectionVisible(), "Sau khi Logout phai quay ve trang Login.");

        HomePage reLoggedInHome = loginPage.loginExpectingSuccess(user.getEmail(), user.getPassword());
        Assert.assertTrue(reLoggedInHome.isLoggedIn(), "Phai dang nhap lai thanh cong bang tai khoan vua dang ky.");
        Assert.assertEquals(reLoggedInHome.getLoggedInUsername(), user.getName());

        deleteLoggedInAccountAndVerify(reLoggedInHome);
    }

    @Test(priority = 2, dataProvider = "registerCsvData",
            description = "Dang ky tai khoan moi tu du lieu .csv va don dep tai khoan")
    public void testRegisterUserFromCsv(UserData user) {
        LogUtils.info("Chay test Register tu CSV: " + user);
        HomePage homePage = registerAccountEndToEnd(user);
        deleteLoggedInAccountAndVerify(homePage);
    }

    @Test(priority = 3,
            description = "Kiem tra thong bao loi khi dang ky voi email da ton tai (du lieu tu .xls)")
    public void testRegisterWithExistingEmailFromExcel() {
        Object[][] rows = TestDataUtils.getRegisterUsersFromExcel("DuplicateEmail");
        Assert.assertTrue(rows.length > 0, "Sheet DuplicateEmail trong register_users.xls phai co du lieu.");
        UserData dupUser = (UserData) rows[0][0];
        LogUtils.info("Chay test Register trung email tu Excel: " + dupUser);

        boolean created = false;
        try {
            HomePage homePage = registerAccountEndToEnd(dupUser);
            created = true;

            LoginPage loginPage = homePage.logout();
            Assert.assertTrue(loginPage.isSignupSectionVisible());

            loginPage.startSignup(dupUser.getName(), dupUser.getEmail());
            Assert.assertTrue(loginPage.isSignupErrorDisplayed(), "Thong bao loi trung email phai hien thi.");
            Assert.assertEquals(loginPage.getSignupErrorMessage(), "Email Address already exist!",
                    "Thong bao loi phai la 'Email Address already exist!'.");
        } finally {
            if (created) {
                try {
                    LoginPage cleanupLogin = new LoginPage(getDriver()).open();
                    HomePage cleanupHome = cleanupLogin.loginExpectingSuccess(dupUser.getEmail(), dupUser.getPassword());
                    if (cleanupHome.isLoggedIn()) {
                        deleteLoggedInAccountAndVerify(cleanupHome);
                    }
                } catch (Exception e) {
                    LogUtils.warn("Khong the xoa tai khoan tam trong finally: " + e.getMessage());
                }
            }
        }
    }
}
