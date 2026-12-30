package guess;

import guess.ui.GuessApp;
import javafx.application.Application;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.logging.*;

public class Main {
    public static final Logger LOG = Logger.getLogger("guess");
    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("data"));
        try (FileChannel channel = FileChannel.open(Path.of("data/game.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = channel.tryLock()) {
            if (lock == null) {
                System.err.println("请先关闭同目录下的猜数游戏");
                System.exit(1);
            }
            FileHandler log = new FileHandler("data/game.log", true);
            log.setEncoding("UTF-8");
            log.setFormatter(new SimpleFormatter());
            LOG.addHandler(log);
            LOG.info("启动猜数游戏");
            Application.launch(GuessApp.class, args);
            log.close();
        }
    }
}
