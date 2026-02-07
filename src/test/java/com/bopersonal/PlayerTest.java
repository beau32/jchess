package com.bopersonal;

public class PlayerTest {
    private Player humanPlayer;
    private Player aiPlayer;

    public void setUp() {
        humanPlayer = new Player("Alice", false);
        aiPlayer = new Player("AI", true);
    }

    public void testPlayerCreation() {
        setUp();
        assert humanPlayer != null : "Player should be created";
    }

    public void testPlayerName() {
        setUp();
        assert humanPlayer.getName().equals("Alice") : "Player name should be correct";
    }

    public void testHumanPlayerIsNotAI() {
        setUp();
        assert !humanPlayer.isAI() : "Human player should not be AI";
    }

    public void testAIPlayerIsAI() {
        setUp();
        assert aiPlayer.isAI() : "AI player should be marked as AI";
    }

    public void testAIPlayerName() {
        setUp();
        assert aiPlayer.getName().equals("AI") : "AI player name should be correct";
    }

    public static void main(String[] args) {
        PlayerTest test = new PlayerTest();
        try {
            test.testPlayerCreation();
            System.out.println("✓ testPlayerCreation passed");
            test.testPlayerName();
            System.out.println("✓ testPlayerName passed");
            test.testHumanPlayerIsNotAI();
            System.out.println("✓ testHumanPlayerIsNotAI passed");
            test.testAIPlayerIsAI();
            System.out.println("✓ testAIPlayerIsAI passed");
            test.testAIPlayerName();
            System.out.println("✓ testAIPlayerName passed");
            System.out.println("\nAll PlayerTest tests passed!");
        } catch (AssertionError e) {
            System.err.println("Test failed: " + e.getMessage());
        }
    }
}
