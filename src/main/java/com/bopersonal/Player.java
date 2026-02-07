package com.bopersonal;

public class Player {
    private String name;
    private boolean isAI;

    public Player(String name, boolean isAI) {
        this.name = name;
        this.isAI = isAI;
    }

    public String getName() {
        return name;
    }

    public boolean isAI() {
        return isAI;
    }
}