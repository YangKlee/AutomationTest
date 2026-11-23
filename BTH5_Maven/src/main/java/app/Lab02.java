package app;

import java.util.ArrayList;
import java.util.List;

import org.testng.TestNG;
import org.testng.annotations.Test;

/**
 * Lab 2: Run Multiple Test Suites in Selenium với TestNG
 * 
 * Nội dung bài thực hành:
 * 1. Tạo project trong Eclipse (BTH5_Maven)
 * 2. Tạo 2 package trong project:
 *    - com.suite1
 *    - com.suite2
 * 3. Tạo các class trong từng package:
 *    - com.suite1.Flipkart (https://www.flipkart.com): tìm kiếm, lựa chọn, thêm, xóa sản phẩm vào/từ giỏ hàng
 *    - com.suite2.Snapdeal (https://www.snapdeal.com): tìm kiếm, lựa chọn, thêm, xóa sản phẩm vào/từ giỏ hàng
 * 4. Tạo file Testng.xml ở thư mục gốc project cấu hình:
 *    - suitnames: "Ecommerce Multi-Suite"
 *    - testnames: "Flipkart Test Suite" & "Snapdeal Test Suite"
 *    - classnames: "com.suite1.Flipkart" & "com.suite2.Snapdeal"
 * 
 * Class Lab02 này đóng vai trò runner cho phép chạy Testng.xml trực tiếp từ mã nguồn Java.
 */
public class Lab02 {

    /**
     * Hàm dùng chung để thực thi file Testng.xml
     */
    public static void runSuites() {
        System.out.println("=============================================================");
        System.out.println("   BẮT ĐẦU CHẠY MULTIPLE TEST SUITES (FLIPKART & SNAPDEAL)   ");
        System.out.println("=============================================================");

        // Khởi tạo đối tượng TestNG runner
        TestNG testng = new TestNG();

        // Nạp danh sách file cấu hình suite
        List<String> suites = new ArrayList<>();
        suites.add("Testng.xml");
        testng.setTestSuites(suites);

        // Kích hoạt thực thi toàn bộ test suite
        testng.run();

        System.out.println("=============================================================");
        System.out.println("             HOÀN TẤT CHẠY CÁC TEST SUITE                    ");
        System.out.println("=============================================================");
    }

    /**
     * Cho phép chạy dưới dạng TestNG Test (Run As > TestNG Test)
     */
    @Test
    public void executeAllSuites() {
        runSuites();
    }

    /**
     * Cho phép chạy dưới dạng Java Application thông thường (Run As > Java Application)
     */
    public static void main(String[] args) {
        runSuites();
    }
}
