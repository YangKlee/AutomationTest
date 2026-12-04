package com.BTH_1;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Utility methods for BTH 1 Part I (Exercises 1-7).
 */
public final class MathExercises {

    private MathExercises() {
    }

    /**
     * Checks whether the given integer is a prime number.
     *
     * @param n the integer to test
     * @return {@code true} if {@code n} is prime; {@code false} otherwise
     */
    public static boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        if (n == 2) {
            return true;
        }
        if (n % 2 == 0) {
            return false;
        }
        for (int i = 3; (long) i * i <= n; i += 2) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Exercise 1: Lists all prime numbers strictly less than {@code n}.
     *
     * @param n upper bound (exclusive)
     * @return ascending list of prime numbers less than {@code n}
     */
    public static List<Integer> listPrimesLessThan(int n) {
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i < n; i++) {
            if (isPrime(i)) {
                primes.add(i);
            }
        }
        return primes;
    }

    /**
     * Exercise 2: Lists the first {@code n} prime numbers.
     *
     * @param n number of primes to generate (must be non-negative)
     * @return ascending list of the first {@code n} prime numbers
     * @throws IllegalArgumentException if {@code n < 0}
     */
    public static List<Integer> listFirstNPrimes(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be non-negative");
        }
        List<Integer> primes = new ArrayList<>(n);
        int candidate = 2;
        while (primes.size() < n) {
            if (isPrime(candidate)) {
                primes.add(candidate);
            }
            candidate++;
        }
        return primes;
    }

    /**
     * Exercise 3: Lists all 5-digit prime numbers in [10000, 99999].
     *
     * @return ascending list of all 5-digit prime numbers
     */
    public static List<Integer> listFiveDigitPrimes() {
        List<Integer> primes = new ArrayList<>();
        for (int i = 10000; i <= 99999; i++) {
            if (isPrime(i)) {
                primes.add(i);
            }
        }
        return primes;
    }

    /**
     * Exercise 4: Factorizes an integer into its prime factors in non-decreasing order.
     *
     * @param n the integer to factorize
     * @return list of prime factors, or an empty list if {@code n < 2}
     */
    public static List<Integer> primeFactorization(int n) {
        List<Integer> factors = new ArrayList<>();
        if (n < 2) {
            return factors;
        }
        int remaining = n;
        for (int i = 2; (long) i * i <= remaining; i++) {
            while (remaining % i == 0) {
                factors.add(i);
                remaining /= i;
            }
        }
        if (remaining > 1) {
            factors.add(remaining);
        }
        return factors;
    }

    /**
     * Formats the prime factorization of {@code n} using {@code " x "} as separator.
     *
     * @param n the integer to factorize
     * @return formatted prime factorization string, or {@code ""} if {@code n < 2}
     */
    public static String formatPrimeFactorization(int n) {
        return primeFactorization(n).stream()
                .map(String::valueOf)
                .collect(Collectors.joining(" x "));
    }

    /**
     * Exercise 5: Computes the sum of the decimal digits of an integer {@code n}.
     *
     * @param n the integer whose digits will be summed
     * @return sum of digits of {@code |n|}
     */
    public static int sumOfDigits(int n) {
        long value = Math.abs((long) n);
        int sum = 0;
        while (value > 0) {
            sum += (int) (value % 10);
            value /= 10;
        }
        return sum;
    }

    /**
     * Exercise 6 helper: Checks whether a non-negative integer is a palindrome.
     *
     * @param n the integer to test
     * @return {@code true} if {@code n >= 0} and reads the same forwards and backwards
     */
    public static boolean isPalindrome(int n) {
        if (n < 0) {
            return false;
        }
        int remaining = n;
        long reversed = 0;
        while (remaining > 0) {
            reversed = reversed * 10 + (remaining % 10);
            remaining /= 10;
        }
        return n == reversed;
    }

    /**
     * Exercise 6: Lists all 6-digit palindromic numbers in [100000, 999999].
     *
     * @return ascending list of all 6-digit palindromic numbers
     */
    public static List<Integer> listSixDigitPalindromes() {
        List<Integer> palindromes = new ArrayList<>();
        for (int i = 100000; i <= 999999; i++) {
            if (isPalindrome(i)) {
                palindromes.add(i);
            }
        }
        return palindromes;
    }

    /**
     * Exercise 7 helper: Reads a valid non-negative integer from the supplied {@link Scanner}.
     *
     * @param scanner input source to read tokens from
     * @return the first parsed natural number ({@code >= 0})
     * @throws IllegalArgumentException if {@code scanner} is null or exhausted before a valid natural number is read
     */
    public static int readNaturalNumber(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner must not be null");
        }
        while (scanner.hasNext()) {
            String token = scanner.next().trim();
            try {
                int value = Integer.parseInt(token);
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Skip non-integer tokens until a valid natural number is encountered.
            }
        }
        throw new IllegalArgumentException("No valid natural number provided");
    }

    /**
     * Exercise 7: Lists all Fibonacci numbers strictly less than {@code n} that are also prime.
     *
     * @param n upper bound (exclusive)
     * @return ascending list of prime Fibonacci numbers less than {@code n}
     */
    public static List<Integer> listPrimeFibonacciLessThan(int n) {
        List<Integer> result = new ArrayList<>();
        if (n <= 2) {
            return result;
        }
        long a = 0;
        long b = 1;
        while (a < n) {
            if (isPrime((int) a)) {
                result.add((int) a);
            }
            long next = a + b;
            a = b;
            b = next;
        }
        return result;
    }

    /**
     * Exercise 7: Reads a natural number {@code n} from {@code scanner} and lists all prime
     * Fibonacci numbers strictly less than {@code n}.
     *
     * @param scanner input source containing a natural number
     * @return ascending list of prime Fibonacci numbers less than the input {@code n}
     * @throws IllegalArgumentException if {@code scanner} is null or provides no valid natural number
     */
    public static List<Integer> readAndListPrimeFibonacci(Scanner scanner) {
        int n = readNaturalNumber(scanner);
        return listPrimeFibonacciLessThan(n);
    }
}
