package Junitdemo;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import twitter.Calculator;

class CalculatorTesting {

    @Test
    void testAdd() {
        Calculator calc = new Calculator();
        int result = calc.add(5, 3);
        assertEquals(8, result); // ✅ should pass
    }

    @Test
    void testSubtract() {
        Calculator calc = new Calculator();
        int result = calc.subtract(10, 4);
        assertEquals(6, result); // ✅ should pass
    }
}
