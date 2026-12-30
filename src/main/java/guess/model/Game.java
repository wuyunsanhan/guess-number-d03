package guess.model;

import java.util.Random;

/** 一局游戏。时间由调用者提供，便于用固定时刻测试。 */
public class Game {
    public static final int MAX = 100;
    private final int target;
    private final long start;
    private int attempts;
    private long used;
    private boolean won;

    public Game(Random random, long now) {
        target = random.nextInt(MAX) + 1;
        start = now;
    }

    public String guess(String text, long now) {
        if (won) return "本局已结束";
        int number;
        try {
            number = Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            return "请输入整数";
        }
        if (number < 1 || number > MAX) return "超出范围";
        attempts++;
        if (number < target) return "猜小了";
        if (number > target) return "猜大了";
        won = true;
        used = (now - start) / 1_000_000;
        return "猜中了";
    }

    public boolean won() { return won; }
    public int attempts() { return attempts; }
    public long millis() { return used; }
}
