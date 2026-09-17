package Test;
import  calucator

public class calucatorTest {
    @Test
    void testAdd() {
        calucator calculator = new Calculator();

        int result = calculator.add(2, 3);

        assertEquals(5, result);
    }
}
