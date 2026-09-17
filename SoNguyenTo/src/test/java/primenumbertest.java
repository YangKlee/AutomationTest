import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class primenumbertest {
    private primenumber p;
    @BeforeEach
    void setUp() {
        p = new primenumber();
    }

    @ParameterizedTest
    @MethodSource("nguyenToNhoHonNTestCases")
    void test_SoNguyenToNhoHonN(int n, List<Integer> expected)
    {
        List<Integer> actual = p.soNguyenToNhoHonN(n);

        assertEquals(expected, actual);
    }
    @ParameterizedTest
    @MethodSource("primeTestCases")
    void testNSoNguyenToDauTien(int n, List<Integer> expected) {
        List<Integer> actual = p.nSoNguyenToDauTien(n);

        assertEquals(expected, actual);
    }

    @Test
    void testSoNguyenTo5ChuSo() {
        List<Integer> actual = p.soNguyenTo5ChuSo();

        assertFalse(actual.isEmpty());

        for (Integer number : actual) {
            assertTrue(number >= 10000 && number <= 99999);
            assertTrue(p.isPrime(number));
        }
    }
    static Stream<Arguments> nguyenToNhoHonNTestCases() {
        return Stream.of(
                Arguments.of(2, List.of()),
                Arguments.of(3, List.of(2)),
                Arguments.of(5, List.of(2, 3))
        );
    }
    static Stream<Arguments> primeTestCases() {
        return Stream.of(
                Arguments.of(0, List.of()),
                Arguments.of(1, List.of(2)),
                Arguments.of(3, List.of(2, 3, 5)),
                Arguments.of(5, List.of(2, 3, 5, 7, 11))
        );
    }
    @ParameterizedTest
    @MethodSource("factorCases")
    void testPhanTichThuaSoNguyenTo(int n, List<Integer> expected) {
        List<Integer> actual = p.phanTichThuaSoNguyenTo(n);

        assertEquals(expected, actual);
    }

    static Stream<Arguments> factorCases() {
        return Stream.of(
                Arguments.of(12, List.of(2, 2, 3)),
                Arguments.of(18, List.of(2, 3, 3)),
                Arguments.of(25, List.of(5, 5)),
                Arguments.of(13, List.of(13)),
                Arguments.of(60, List.of(2, 2, 3, 5))
        );
    }
    @ParameterizedTest
    @MethodSource("sumDigitCases")
    void testTongChuSo(int n, int expected) {
        int actual = p.tongChuSo(n);

        assertEquals(expected, actual);
    }

    static Stream<Arguments> sumDigitCases() {
        return Stream.of(
                Arguments.of(1234, 10),
                Arguments.of(567, 18),
                Arguments.of(-123, 6),
                Arguments.of(0, 0)
        );
    }
    @ParameterizedTest
    @MethodSource("palindromeCases")
    void testIsPalindrome(int n, boolean expected) {
        boolean actual = p.isPalindrome(n);

        assertEquals(expected, actual);
    }

    static Stream<Arguments> palindromeCases() {
        return Stream.of(
                Arguments.of(123321, true),
                Arguments.of(100001, true),
                Arguments.of(111111, true),
                Arguments.of(123456, false),
                Arguments.of(123421, false)
        );
    }
    @Test
    void testSoThuanNghich6ChuSo() {
        List<Integer> actual = p.soThuanNghich6ChuSo();

        assertFalse(actual.isEmpty());

        for (Integer number : actual) {
            assertTrue(number >= 100000 && number <= 999999);
            assertTrue(p.isPalindrome(number));
        }
    }
    @ParameterizedTest
    @MethodSource("fibonacciPrimeCases")
    void testFibonacciNguyenToNhoHonN(int n, List<Integer> expected) {
        List<Integer> actual = p.fibonacciNguyenToNhoHonN(n);

        assertEquals(expected, actual);
    }

    static Stream<Arguments> fibonacciPrimeCases() {
        return Stream.of(
                Arguments.of(2, List.of()),
                Arguments.of(3, List.of(2)),
                Arguments.of(10, List.of(2, 3, 5)),
                Arguments.of(20, List.of(2, 3, 5, 13))
        );
    }

}
