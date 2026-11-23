package com.Autotesting.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.Autotesting.base.BaseSetup;
import com.Autotesting.pages.DashboardPage;
import com.Autotesting.pages.SignInPage;

/**
 * BTH3 - Lab 1: Kiểm thử chức năng Đăng nhập OrangeHRM
 * Sử dụng mô hình Page Object Model (POM)
 */
public class BTH3_LAB1 extends BaseSetup {

    private SignInPage signInPage;
    private DashboardPage dashboardPage;

    @BeforeClass
    public void setupTest() {
        signInPage = new SignInPage(driver);
    }

    @Test(priority = 1)
    public void testLoginOrangeHRM() {
        System.out.println("----- BTH3_LAB1: Đăng nhập OrangeHRM -----");
        signInPage.openPage();

        dashboardPage = signInPage.signIn("Admin", "admin123");
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Đăng nhập thất bại hoặc Dashboard không hiển thị!");

        System.out.println("Đăng nhập thành công! Header Dashboard: " + dashboardPage.getDashboardHeaderTitle());
    }
}
