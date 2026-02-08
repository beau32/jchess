package com.bopersonal;

public enum Difficulty {
    EASY,
    MEDIUM,
    HARD,
    STOCKFISH_LEVEL_1,
    STOCKFISH_LEVEL_2,
    STOCKFISH_LEVEL_3,
    STOCKFISH_LEVEL_4,
    STOCKFISH_LEVEL_5,
    STOCKFISH_LEVEL_6,
    STOCKFISH_LEVEL_7,
    STOCKFISH_LEVEL_8

    ;

    @Override
    public String toString() {
        switch (this) {
            case EASY:
                return "Easy";
            case MEDIUM:
                return "Medium";
            case HARD:
                return "Hard";
            case STOCKFISH_LEVEL_1:
                return "Level 1 - Novice";
            case STOCKFISH_LEVEL_2:
                return "Level 2 - Beginner";
            case STOCKFISH_LEVEL_3:
                return "Level 3 - Intermediate";
            case STOCKFISH_LEVEL_4:
                return "Level 4 - Advanced";
            case STOCKFISH_LEVEL_5:
                return "Level 5 - Expert";
            case STOCKFISH_LEVEL_6:
                return "Level 6 - Master";
            case STOCKFISH_LEVEL_7:
                return "Level 7 - Grandmaster";
            case STOCKFISH_LEVEL_8:
                return "Level 8 - Superhuman";
            default:
                return name();
        }
    }
}

