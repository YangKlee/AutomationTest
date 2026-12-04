package com.BTH_1.shape;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("BTH 1 - Unit Tests for Shape, Triangle, and Circle (Exercise 8)")
class ShapeTest {

    private static int nbTC = 0;
    private static Triangle t;
    private static Circle c;

    @BeforeAll
    public static void beforeClass() {
        nbTC = 0;
        System.out.println("Before All");
        t = new Triangle("Triangle");
        c = new Circle("Circle");
    }

    @BeforeEach
    public void before() {
        System.out.println("Before TC: " + ++nbTC);
    }

    @Test
    @DisplayName("Basic Triangle and Circle area test")
    void test() {
        t.setBase(10);
        t.setHeight(5);
        c.setRadius(5);
        System.out.println("The area of " + t.getName() + " : " + t.getArea());
        System.out.println("The area of " + c.getName() + " : " + c.getArea());

        assertEquals((float) 25.0, t.getArea());
        assertEquals((float) 78.5398178100586, c.getArea());
    }

    @RepeatedTest(2)
    @DisplayName("Repeated Triangle and Circle area test")
    void repeatedTest() {
        t.setBase(2);
        t.setHeight(1);
        c.setRadius(5);
        System.out.println("The area of " + t.getName() + " : " + t.getArea());
        System.out.println("The area of " + c.getName() + " : " + c.getArea());
        assertEquals((float) 1.0, t.getArea());
        assertEquals((float) 78.5398178100586, c.getArea());
    }

    @ParameterizedTest
    @DisplayName("Triangle area with @CsvSource")
    @CsvSource({
        "2, 10, 10",
        "100, 2, 100"
    })
    void testWithCSVSource(float base, float height, float area) {
        t.setBase(base);
        t.setHeight(height);
        System.out.println(t.getArea());
        assertEquals(area, t.getArea());
    }

    @ParameterizedTest
    @DisplayName("Triangle area with @CsvFileSource")
    @CsvFileSource(resources = "/UnitTest/Vidu_testcases.csv", numLinesToSkip = 1)
    void testWithCSVFile(float base, float height, float area) {
        t.setBase(base);
        t.setHeight(height);
        System.out.println(t.getArea());
        assertEquals(area, t.getArea());
    }

    @ParameterizedTest
    @DisplayName("Triangle area with @MethodSource")
    @MethodSource("baseHeightAreaProvider")
    void testWithMethodSource(float base, float height, float area) {
        t.setBase(base);
        t.setHeight(height);
        System.out.println(t.getArea());
        assertEquals(area, t.getArea());
    }

    static Stream<Arguments> baseHeightAreaProvider() {
        return Stream.of(
                Arguments.arguments(10000, 2, 10000),
                Arguments.arguments(9999999, 2, 9999999)
        );
    }

    @ParameterizedTest
    @DisplayName("Circle area with @CsvFileSource")
    @CsvFileSource(resources = "/UnitTest/circle_testcases.csv", numLinesToSkip = 1)
    void testCircleWithCSVFile(float radius, float expectedArea) {
        c.setRadius(radius);
        assertEquals(expectedArea, c.getArea(), 1e-4f);
    }

    @Test
    @DisplayName("OOP constructors, getters/setters, and polymorphism")
    void testOopConstructorsGettersSettersAndPolymorphism() {
        Triangle fullTriangle = new Triangle("Tam giac", 6.0f, 4.0f);
        assertEquals("Tam giac", fullTriangle.getName());
        assertEquals(6.0f, fullTriangle.getBase());
        assertEquals(4.0f, fullTriangle.getHeight());
        fullTriangle.setName("Tam giac vuong");
        assertEquals("Tam giac vuong", fullTriangle.getName());

        Circle fullCircle = new Circle("Hinh tron", 3.0f);
        assertEquals("Hinh tron", fullCircle.getName());
        assertEquals(3.0f, fullCircle.getRadius());
        fullCircle.setName("Duong tron");
        assertEquals("Duong tron", fullCircle.getName());

        Shape s1 = new Triangle("PolyTriangle", 8.0f, 5.0f);
        Shape s2 = new Circle("PolyCircle", 2.0f);
        assertEquals(20.0f, s1.getArea(), 1e-5f);
        assertEquals((float) Math.PI * 4.0f, s2.getArea(), 1e-5f);
    }

    @AfterAll
    public static void afterClass() {
        System.out.println("Total of TCs: " + nbTC);
        System.out.println("After All");
    }

    @AfterEach
    public void after() {
        System.out.println("After TC: " + nbTC);
    }
}
