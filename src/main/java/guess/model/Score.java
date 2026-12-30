package guess.model;

public record Score(String name, int attempts, long millis, String date) {
    public Score {
        if (name == null || name.isBlank() || attempts < 1 || millis < 0 || date == null)
            throw new IllegalArgumentException("成绩字段错误");
    }

    public String comment() {
        if (attempts <= 5 && millis <= 30000) return "又快又准";
        if (attempts <= 7) return "稳扎稳打";
        return "坚持到底";
    }
}
