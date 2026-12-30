package guess.repository;

import com.google.gson.Gson;
import guess.model.Score;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class Board {
    private final Path file;
    private final Gson gson = new Gson();

    public Board(Path file) { this.file = file; }

    public List<Score> read() throws IOException {
        if (!Files.exists(file)) return new ArrayList<>();
        Score[] rows = gson.fromJson(Files.readString(file), Score[].class);
        if (rows == null) throw new IOException("排行榜内容为空");
        List<Score> list = new ArrayList<>(List.of(rows));
        list.sort(Comparator.comparingInt(Score::attempts)
                .thenComparingLong(Score::millis));
        return list;
    }

    public void add(Score score) throws IOException {
        List<Score> list = read();
        list.add(score);
        write(list);
    }

    public void clear() throws IOException { write(List.of()); }

    private void write(List<Score> list) throws IOException {
        // 先写同目录临时文件，成功后才替换旧数据
        Path temp = file.resolveSibling("scores.tmp");
        Files.writeString(temp, gson.toJson(list));
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
