package com.BTH_1;

import com.BTH_1.shape.Circle;
import com.BTH_1.shape.Shape;
import com.BTH_1.shape.Triangle;
import java.util.List;
import java.util.Scanner;

/**
 * Console demonstration runner for BTH 1 Part I (Exercises 1-8).
 */
public class App {

    public static void main(String[] args) {
        int n = 30;
        System.out.println("=== BTH 1 - Phan I ===");
        System.out.println("Bai 1 (So nguyen to < " + n + "): " + MathExercises.listPrimesLessThan(n));
        System.out.println("Bai 2 (10 so nguyen to dau tien): " + MathExercises.listFirstNPrimes(10));

        List<Integer> fiveDigitPrimes = MathExercises.listFiveDigitPrimes();
        System.out.println("Bai 3 (So nguyen to 5 chu so): count=" + fiveDigitPrimes.size()
                + ", first=" + fiveDigitPrimes.get(0)
                + ", last=" + fiveDigitPrimes.get(fiveDigitPrimes.size() - 1));

        int factorTarget = 60;
        System.out.println("Bai 4 (Phan tich thua so nguyen to cua " + factorTarget + "): "
                + MathExercises.formatPrimeFactorization(factorTarget));

        int digitTarget = 12345;
        System.out.println("Bai 5 (Tong chu so cua " + digitTarget + "): "
                + MathExercises.sumOfDigits(digitTarget));

        List<Integer> sixDigitPalindromes = MathExercises.listSixDigitPalindromes();
        System.out.println("Bai 6 (So thuan nghich 6 chu so): count=" + sixDigitPalindromes.size()
                + ", first=" + sixDigitPalindromes.get(0)
                + ", last=" + sixDigitPalindromes.get(sixDigitPalindromes.size() - 1));

        try (Scanner demoScanner = new Scanner("100\n")) {
            System.out.println("Bai 7 (Fibonacci nguyen to < 100): "
                    + MathExercises.readAndListPrimeFibonacci(demoScanner));
        }

        Shape triangle = new Triangle("Triangle", 10, 5);
        Shape circle = new Circle("Circle", 5);
        System.out.println("Bai 8 (" + triangle.getName() + " area): " + triangle.getArea());
        System.out.println("Bai 8 (" + circle.getName() + " area): " + circle.getArea());
    }
}
