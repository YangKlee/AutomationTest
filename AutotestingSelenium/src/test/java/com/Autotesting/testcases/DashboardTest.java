package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.DashboardPage;
import com.Autotesting.pages.MyInfoPage;
import com.Autotesting.pages.SignInPage;

public class DashboardTest extends BaseSetup {

    private SignInPage signInPage;
    private DashboardPage dashboardPage;
    private MyInfoPage myInfoPage;

    @BeforeClass
    public void setupTest() {
        signInPage = new SignInPage(driver);
    }

    /**
     * BTH3 Lab02: Đăng nhập -> Vào Dashboard -> Truy cập My Info và lấy thông tin User
     */
    @Test(priority = 1)
    public void testNavigateToDashboard() {
        signInPage.openPage();
        dashboardPage = signInPage.signIn("Admin", "admin123");
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Dashboard không hiển thị sau khi đăng nhập!");
        System.out.println("Đã vào Dashboard. Tiêu đề: " + dashboardPage.getDashboardHeaderTitle());
    }

    @Test(priority = 2, dependsOnMethods = {"testNavigateToDashboard"})
    public void testNavigateToMyInfoAndGetUserDetails() {
        myInfoPage = dashboardPage.navigateToMyInfo();
        Assert.assertTrue(myInfoPage.isLoaded(), "Trang My Info chưa tải xong!");

        String firstName = myInfoPage.getFirstName();
        String middleName = myInfoPage.getMiddleName();
        String lastName = myInfoPage.getLastName();

        System.out.println("----- BTH3 Lab02 User Details -----");
        System.out.println("First Name:  " + firstName);
        System.out.println("Middle Name: " + middleName);
        System.out.println("Last Name:   " + lastName);
        System.out.println("Full Name:   " + myInfoPage.getFullName());
        System.out.println("-----------------------------------");

        Assert.assertFalse(firstName.isEmpty(), "First Name không được để trống!");
        Assert.assertFalse(lastName.isEmpty(), "Last Name không được để trống!");
    }
}
