package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.DashboardPage;
import com.Autotesting.pages.SignInPage;

public class SignInTest extends BaseSetup {

    private SignInPage signInPage;
    private DashboardPage dashboardPage;

    @BeforeClass
    public void setupTest() {
        signInPage = new SignInPage(driver);
    }

    /**
     * BTH4 Lab04: Verify homepage title of OrangeHRM
     */
    @Test(priority = 1)
    public void testVerifyPageTitle() {
        signInPage.openPage();
        String expectedTitle = "OrangeHRM";
        boolean isTitleMatch = signInPage.verifySignInPageTitle(expectedTitle);
        Assert.assertTrue(isTitleMatch, "Tiêu đề trang OrangeHRM không đúng!");
    }

    /**
     * Test đăng nhập thất bại với mật khẩu sai
     */
    @Test(priority = 2)
    public void testSignInWithInvalidPassword() {
        signInPage.openPage();
        signInPage.signIn("Admin", "wrongpassword");
        String errorMessage = signInPage.getErrorMessage();
        System.out.println("Thông báo lỗi nhận được: " + errorMessage);
        Assert.assertTrue(errorMessage.contains("Invalid credentials"), "Thông báo lỗi đăng nhập không đúng!");
    }

    /**
     * BTH3 Lab01: Test đăng nhập thành công vào hệ thống OrangeHRM
     */
    @Test(priority = 3)
    public void testSignInSuccess() {
        signInPage.openPage();
        dashboardPage = signInPage.signIn("Admin", "admin123");
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Đăng nhập thất bại hoặc Dashboard không hiển thị!");
        System.out.println("Đăng nhập OrangeHRM thành công! Header: " + dashboardPage.getDashboardHeaderTitle());
    }
}
