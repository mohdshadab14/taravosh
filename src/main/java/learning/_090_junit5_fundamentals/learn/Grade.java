package learning._090_junit5_fundamentals.learn;

/** Enum used for @EnumSource demos. */
public enum Grade {
    A(90), B(80), C(70), D(60), F(0);

    private final int minScore;

    Grade(int minScore) { this.minScore = minScore; }

    public int getMinScore() { return minScore; }

    public static Grade fromScore(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be 0-100 but was " + score);
        }
        for (Grade g : values()) {
            if (score >= g.minScore) return g;
        }
        return F;
    }
}
