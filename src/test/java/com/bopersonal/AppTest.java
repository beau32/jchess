package com.bopersonal;

public class AppTest {
    public void testApp() {
        assert 1 == 1 : "Basic assertion";
    }

    public static void main(String[] args) {
        AppTest test = new AppTest();
        try {
            test.testApp();
            System.out.println("✓ testApp passed");
            System.out.println("\nAll AppTest tests passed!");
        } catch (AssertionError e) {
            System.err.println("Test failed: " + e.getMessage());
        }
    }
}
