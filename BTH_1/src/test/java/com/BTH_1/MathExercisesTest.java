package com.BTH_1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("BTH 1 - Unit Tests for MathExercises (Exercises 1-7)")
class MathExercisesTest {

    private static int nbTC = 0;

    @BeforeAll
    static void beforeAll() {
        nbTC = 0;
        System.out.println("Before All - MathExercisesTest");
    }

    @BeforeEach
    void beforeEach() {
        System.out.println("Before MathExercises TC: " + ++nbTC);
    }

    @AfterEach
    void afterEach() {
        System.out.println("After MathExercises TC: " + nbTC);
    }

    @AfterAll
    static void afterAll() {
        System.out.println("Total MathExercises TCs: " + nbTC);
        System.out.println("After All - MathExercisesTest");
    }

    @ParameterizedTest(name = "isPrime({0}) == {1}")
    @DisplayName("Helper: isPrime")
    @CsvSource({
        "-7, false",
        "0, false",
        "1, false",
        "2, true",
        "3, true",
        "4, false",
        "9, false",
        "17, true",
        "97, true",
        "100, false",
        "2147483647, true"
    })
    void testIsPrime(int n, boolean expected) {
        assertEquals(expected, MathExercises.isPrime(n));
    }

    @ParameterizedTest(name = "listPrimesLessThan({0}) == {1}")
    @DisplayName("Bai 1: Primes less than n")
    @MethodSource("primesLessThanProvider")
    void testListPrimesLessThan(int n, List<Integer> expected) {
        assertEquals(expected, MathExercises.listPrimesLessThan(n));
    }

    static Stream<Arguments> primesLessThanProvider() {
        return Stream.of(
                Arguments.of(-5, List.of()),
                Arguments.of(0, List.of()),
                Arguments.of(1, List.of()),
                Arguments.of(2, List.of()),
                Arguments.of(3, List.of(2)),
                Arguments.of(10, List.of(2, 3, 5, 7)),
                Arguments.of(11, List.of(2, 3, 5, 7)),
                Arguments.of(20, List.of(2, 3, 5, 7, 11, 13, 17, 19))
        );
    }

    @ParameterizedTest(name = "listFirstNPrimes({0}) == {1}")
    @DisplayName("Bai 2: First n primes")
    @MethodSource("firstNPrimesProvider")
    void testListFirstNPrimes(int n, List<Integer> expected) {
        assertEquals(expected, MathExercises.listFirstNPrimes(n));
    }

    static Stream<Arguments> firstNPrimesProvider() {
        return Stream.of(
                Arguments.of(0, List.of()),
                Arguments.of(1, List.of(2)),
                Arguments.of(3, List.of(2, 3, 5)),
                Arguments.of(5, List.of(2, 3, 5, 7, 11)),
                Arguments.of(10, List.of(2, 3, 5, 7, 11, 13, 17, 19, 23, 29))
        );
    }

    @Test
    @DisplayName("Bai 2: Negative n throws IllegalArgumentException")
    void testListFirstNPrimesNegativeThrows() {
        assertThrows(IllegalArgumentException.class, () -> MathExercises.listFirstNPrimes(-1));
    }

    @Test
    @DisplayName("Bai 3: All 5-digit prime numbers")
    void testListFiveDigitPrimes() {
        List<Integer> primes = MathExercises.listFiveDigitPrimes();

        assertFalse(primes.isEmpty());
        assertEquals(8363, primes.size());
        assertEquals(10007, primes.get(0));
        assertEquals(99991, primes.get(primes.size() - 1));

        int prev = 0;
        for (int num : primes) {
            assertTrue(num >= 10000 && num <= 99999, "Out of 5-digit range: " + num);
            assertTrue(MathExercises.isPrime(num), "Not prime: " + num);
            assertTrue(num > prev, "Not strictly ascending at: " + num);
            prev = num;
        }
    }

    @ParameterizedTest(name = "primeFactorization({0}) == {1}")
    @DisplayName("Bai 4: Prime factorization")
    @MethodSource("primeFactorizationProvider")
    void testPrimeFactorization(int n, List<Integer> expected) {
        List<Integer> actual = MathExercises.primeFactorization(n);
        assertEquals(expected, actual);

        if (n >= 2) {
            long product = 1L;
            for (int factor : actual) {
                assertTrue(MathExercises.isPrime(factor), "Non-prime factor: " + factor);
                product *= factor;
            }
            assertEquals(n, product);
        }
    }

    static Stream<Arguments> primeFactorizationProvider() {
        return Stream.of(
                Arguments.of(-10, List.of()),
                Arguments.of(0, List.of()),
                Arguments.of(1, List.of()),
                Arguments.of(2, List.of(2)),
                Arguments.of(12, List.of(2, 2, 3)),
                Arguments.of(13, List.of(13)),
                Arguments.of(18, List.of(2, 3, 3)),
                Arguments.of(25, List.of(5, 5)),
                Arguments.of(60, List.of(2, 2, 3, 5)),
                Arguments.of(360, List.of(2, 2, 2, 3, 3, 5)),
                Arguments.of(2147483647, List.of(2147483647))
        );
    }

    @ParameterizedTest(name = "formatPrimeFactorization({0}) == \"{1}\"")
    @DisplayName("Bai 4: Format prime factorization")
    @CsvSource({
        "1, ''",
        "12, '2 x 2 x 3'",
        "13, '13'",
        "60, '2 x 2 x 3 x 5'"
    })
    void testFormatPrimeFactorization(int n, String expected) {
        assertEquals(expected, MathExercises.formatPrimeFactorization(n));
    }

    @ParameterizedTest(name = "sumOfDigits({0}) == {1}")
    @DisplayName("Bai 5: Sum of digits from CSV")
    @CsvFileSource(resources = "/UnitTest/sum_digits_testcases.csv", numLinesToSkip = 1)
    void testSumOfDigitsFromCsv(int n, int expectedSum) {
        assertEquals(expectedSum, MathExercises.sumOfDigits(n));
    }

    @ParameterizedTest(name = "isPalindrome({0}) == {1}")
    @DisplayName("Bai 6: Palindrome check")
    @CsvSource({
        "-121, false",
        "0, true",
        "7, true",
        "121, true",
        "123321, true",
        "100001, true",
        "111111, true",
        "123456, false",
        "123421, false"
    })
    void testIsPalindrome(int n, boolean expected) {
        assertEquals(expected, MathExercises.isPalindrome(n));
    }

    @Test
    @DisplayName("Bai 6: All 6-digit palindromic numbers")
    void testListSixDigitPalindromes() {
        List<Integer> palindromes = MathExercises.listSixDigitPalindromes();

        assertFalse(palindromes.isEmpty());
        assertEquals(900, palindromes.size());
        assertEquals(100001, palindromes.get(0));
        assertEquals(999999, palindromes.get(palindromes.size() - 1));
        assertTrue(palindromes.contains(123321));

        int prev = 0;
        for (int num : palindromes) {
            assertTrue(num >= 100000 && num <= 999999, "Out of 6-digit range: " + num);
            assertTrue(MathExercises.isPalindrome(num), "Not palindrome: " + num);
            assertTrue(num > prev, "Not strictly ascending at: " + num);
            prev = num;
        }
    }

    @ParameterizedTest(name = "listPrimeFibonacciLessThan({0}) == {1}")
    @DisplayName("Bai 7: Prime Fibonacci numbers less than n")
    @MethodSource("primeFibonacciProvider")
    void testListPrimeFibonacciLessThan(int n, List<Integer> expected) {
        assertEquals(expected, MathExercises.listPrimeFibonacciLessThan(n));
    }

    static Stream<Arguments> primeFibonacciProvider() {
        return Stream.of(
                Arguments.of(-5, List.of()),
                Arguments.of(0, List.of()),
                Arguments.of(1, List.of()),
                Arguments.of(2, List.of()),
                Arguments.of(3, List.of(2)),
                Arguments.of(10, List.of(2, 3, 5)),
                Arguments.of(13, List.of(2, 3, 5)),
                Arguments.of(20, List.of(2, 3, 5, 13)),
                Arguments.of(100, List.of(2, 3, 5, 13, 89)),
                Arguments.of(2000, List.of(2, 3, 5, 13, 89, 233, 1597))
        );
    }

    @Test
    @DisplayName("Bai 7: Read valid natural number and list prime Fibonacci")
    void testReadAndListPrimeFibonacciValid() {
        try (Scanner scanner = new Scanner("20\n")) {
            assertEquals(List.of(2, 3, 5, 13), MathExercises.readAndListPrimeFibonacci(scanner));
        }
    }

    @Test
    @DisplayName("Bai 7: Read boundary natural number 0")
    void testReadAndListPrimeFibonacciZero() {
        try (Scanner scanner = new Scanner("0\n")) {
            assertEquals(0, MathExercises.readNaturalNumber(scanner));
        }
        try (Scanner scanner = new Scanner("0\n")) {
            assertEquals(List.of(), MathExercises.readAndListPrimeFibonacci(scanner));
        }
    }

    @Test
    @DisplayName("Bai 7: Skip invalid tokens before valid natural number")
    void testReadNaturalNumberSkipsInvalidInputs() {
        try (Scanner scanner = new Scanner("-5\nabc\n15\n")) {
            assertEquals(15, MathExercises.readNaturalNumber(scanner));
        }
        try (Scanner scanner = new Scanner("-5\nabc\n15\n")) {
            assertEquals(List.of(2, 3, 5, 13), MathExercises.readAndListPrimeFibonacci(scanner));
        }
    }

    @Test
    @DisplayName("Bai 7: Invalid/exhausted input throws IllegalArgumentException")
    void testReadNaturalNumberInvalidThrows() {
        try (Scanner scanner = new Scanner("-1\nabc\n")) {
            assertThrows(IllegalArgumentException.class,
                    () -> MathExercises.readNaturalNumber(scanner));
        }
        assertThrows(IllegalArgumentException.class,
                () -> MathExercises.readNaturalNumber(null));
    }
}
