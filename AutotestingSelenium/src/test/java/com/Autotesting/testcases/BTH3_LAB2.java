package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.DashboardPage;
import com.Autotesting.pages.MyInfoPage;
import com.Autotesting.pages.SignInPage;

/**
 * BTH3 - Lab 2: Đăng nhập OrangeHRM, vào My Info và lấy thông tin chi tiết cá nhân
 * Sử dụng mô hình Page Object Model (POM)
 */
public class BTH3_LAB2 extends BaseSetup {

    private SignInPage signInPage;
    private DashboardPage dashboardPage;
    private MyInfoPage myInfoPage;

    @BeforeClass
    public void setupTest() {
        signInPage = new SignInPage(driver);
    }

    @Test(priority = 1)
    public void testLoginAndGetMyInfoDetails() {
        System.out.println("----- BTH3_LAB2: OrangeHRM My Info Details -----");
        signInPage.openPage();

        // 1. Đăng nhập vào OrangeHRM
        dashboardPage = signInPage.signIn("Admin", "admin123");
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Dashboard không tải được!");

        // 2. Điều hướng vào trang My Info
        myInfoPage = dashboardPage.navigateToMyInfo();
        Assert.assertTrue(myInfoPage.isLoaded(), "Trang My Info chưa tải xong!");

        // 3. Lấy thông tin cá nhân
        String firstName = myInfoPage.getFirstName();
        String middleName = myInfoPage.getMiddleName();
        String lastName = myInfoPage.getLastName();

        System.out.println("First Name:  " + firstName);
        System.out.println("Middle Name: " + middleName);
        System.out.println("Last Name:   " + lastName);
        System.out.println("Full Name:   " + myInfoPage.getFullName());

        Assert.assertFalse(firstName.isEmpty(), "First Name không được để trống!");
        Assert.assertFalse(lastName.isEmpty(), "Last Name không được để trống!");
    }
}
