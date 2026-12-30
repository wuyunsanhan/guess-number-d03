package guess;

import guess.model.*;
import guess.repository.Board;
import java.nio.file.*;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class GuessTest {
    @TempDir Path dir;
    // 固定随机源，验证首尾两个可能取值
    Game fixed(int target) {
        return new Game(new Random() {
            public int nextInt(int bound) {
                assertEquals(Game.MAX, bound);
                return target - 1;
            }
        }, 0);
    }
    @Test void minimum() { assertEquals("猜中了", fixed(1).guess("1", 1)); }
    @Test void maximum() {
        assertEquals("猜中了", fixed(Game.MAX).guess("" + Game.MAX, 1));
    }
    @Test void highLow() {
        Game game = fixed(5);
        assertEquals("猜小了", game.guess("3", 0));
        assertEquals("猜大了", game.guess("8", 0));
        assertEquals(2, game.attempts());
    }
    @Test void invalid() {
        Game game = fixed(2);
        for (String value : new String[]{"", "abc", "3.5", "999999999999", "0", "-1", ""+(Game.MAX+1)})
            game.guess(value, 0);
        assertEquals(0, game.attempts());
    }
    @Test void stopAfterWin() {
        Game game = fixed(3);
        game.guess(" 3 ", 2500000000L);
        game.guess("3", 5000000000L);
        assertEquals(1, game.attempts());
        assertEquals(2500, game.millis());
    }
    Score row(int n, long ms) { return new Score("测试", n, ms, "2026-12-30"); }
    @Test void comments() {
        assertEquals("又快又准", row(5,30000).comment());
        assertEquals("稳扎稳打", row(5,30001).comment());
        assertEquals("坚持到底", row(8,5000).comment());
    }
    @Test void orderAndReload() throws Exception {
        Path path = dir.resolve("scores.json");
        Board board = new Board(path);
        board.add(row(5, 100));
        board.add(row(4, 900));
        board.add(row(4, 800));
        assertEquals(java.util.List.of(row(4,800), row(4,900), row(5,100)), new Board(path).read());
    }
    @Test void damaged() throws Exception {
        Path file = dir.resolve("scores.json");
        Files.writeString(file, "[");
        assertThrows(com.google.gson.JsonSyntaxException.class, () -> new Board(file).add(row(3,1)));
        assertEquals("[", Files.readString(file));
    }
    @Test void clear() throws Exception {
        Board board = new Board(dir.resolve("scores.json"));
        board.add(row(1,100));
        board.clear();
        assertTrue(board.read().isEmpty());
    }
    @Test void randomRange() {
        Random r = new Random(7);
        for(int i=0; i<300; i++) {
            Game game = new Game(r, 0);
            for(int n=1; n<=Game.MAX && !game.won(); n++) game.guess(""+n, 1);
            assertTrue(game.won());
        }
    }
}
