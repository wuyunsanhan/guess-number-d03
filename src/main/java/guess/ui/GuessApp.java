package guess.ui;

import guess.model.*;
import guess.repository.Board;
import javafx.application.Application;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import static guess.Main.LOG;

public class GuessApp extends Application {
    private final Board board = new Board(Path.of("data/scores.json"));
    private final Random random = new Random();
    private final TextField name = new TextField(), input = new TextField();
    private final Label hint = label("准备好了吗？", 29, "#fffaf0");
    private final Label stats = label("0 次     ·     0.0 秒", 16, "#c5ddd1");
    private final Label history = label("每次猜测都会留下提示", 14, "#e0d8ca");
    private final Label notice = label("按次数优先，同次数用时短者在前", 13, "#665f57");
    private final ListView<String> ranks = new ListView<>();
    private final Button start = new Button("开始游戏"), submit = new Button("猜一下");
    private Game game;
    private long begin;
    private String player;
    private Timeline clock;

    private static Label label(String text, int size, String color) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size:" + size + ";-fx-text-fill:" + color + ";");
        return label;
    }
    private HBox row(Node... children) {
        HBox line = new HBox(12, children);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }
    @Override public void start(Stage stage) {
        Label logo = label("拾数   /   猜数游戏", 25, "#354e49");
        logo.setStyle(logo.getStyle() + "-fx-font-weight:bold;");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        name.setPromptText("输入昵称，默认玩家");
        name.setPrefWidth(188);
        start.setOnAction(e -> newGame());
        name.setOnAction(e -> newGame());
        HBox top = row(logo, space, name, start);

        input.setPromptText("输入整数");
        input.setPrefWidth(170);
        input.setDisable(true);
        submit.setDisable(true);
        submit.setStyle("-fx-background-color:#e9c6aa;-fx-text-fill:#483a32;");
        input.setOnAction(e -> play());
        submit.setOnAction(e -> play());
        HBox controls = row(input, submit);
        controls.setAlignment(Pos.CENTER);
        Label range = label("1  —  " + Game.MAX, 56, "#d4e6d7");
        range.setStyle(range.getStyle()+"-fx-font-weight:bold;");
        VBox panel = new VBox(19, label("猜猜藏起来的整数", 16, "#e0d8ca"),
                range, hint, controls, history, stats);
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color:#394f4d;-fx-background-radius:24;");
        panel.setPrefWidth(460);
        HBox.setHgrow(panel, Priority.ALWAYS);
        Button clear = new Button("清空记录");
        clear.setStyle("-fx-background-color:#efdfd6;-fx-text-fill:#844e3e;-fx-font-size:13;");
        clear.setOnAction(e -> clearScores());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        ranks.setPlaceholder(label("猜中后，第一条成绩会出现在这里",14,"#726b61"));
        VBox side = new VBox(12, row(label("排行榜",21,"#394f4d"), gap, clear), notice, ranks);
        side.setPrefWidth(345);
        VBox.setVgrow(ranks, Priority.ALWAYS);
        HBox middle = new HBox(22, panel, side);
        VBox.setVgrow(middle, Priority.ALWAYS);
        VBox root = new VBox(22, top, middle,
                label("回车提交   ·   无效输入不计次   ·   重玩会放弃未完成的一局",14,"#706c63"));
        root.setPadding(new Insets(30));
        String css = """
            .root { -fx-background-color:#f5f1e9; -fx-font-family:"Microsoft YaHei"; -fx-font-size:15px; }
            .button { -fx-background-color:#496960; -fx-text-fill:white; -fx-background-radius:12; -fx-padding:11 19; -fx-cursor:hand; }
            .button:hover { -fx-opacity:0.86; }
            .button:disabled { -fx-opacity:0.65; }
            .text-field { -fx-background-color:#fffdf8; -fx-background-radius:12; -fx-padding:11 15; -fx-text-fill:#374d47; -fx-prompt-text-fill:#8a867e; }
            .text-field:focused { -fx-effect:dropshadow(gaussian,#acc8b9,5,0.3,0,0); }
            .list-view { -fx-background-color:#fffcf6; -fx-background-radius:18; -fx-padding:10; }
            .list-cell { -fx-background-color:transparent; -fx-text-fill:#374d47; -fx-padding:10; -fx-font-size:14px; }
            .list-cell:filled:odd { -fx-background-color:#e8eee7; -fx-background-radius:10; }
            """;
        root.getStylesheets().add("data:text/css;base64," +
                Base64.getEncoder().encodeToString(css.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        stage.setTitle("拾数 · D03 猜数游戏");
        stage.setScene(new Scene(root, 920, 595));
        stage.setMinWidth(880);
        stage.setMinHeight(580);
        stage.show();
        refresh();
        clock = new Timeline(new KeyFrame(Duration.millis(100), e -> updateTime()));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private void newGame() {
        player = name.getText().strip();
        if (player.isEmpty()) player = "玩家";
        if (player.length() > 12) { hint.setText("昵称最多 12 个字符"); return; }
        begin = System.nanoTime();
        game = new Game(random, begin);
        hint.setText("试试第一个数字");
        history.setText("范围包含两端");
        input.clear();
        input.setDisable(false);
        submit.setDisable(false);
        start.setText("重新开始");
        input.requestFocus();
        updateTime();
        LOG.info("开始新一局");
    }

    private void updateTime() {
        if (game == null) return;
        long ms = game.won() ? game.millis() : (System.nanoTime() - begin) / 1_000_000;
        stats.setText(String.format("%d 次     ·     %.1f 秒", game.attempts(), ms / 1000.0));
    }

    private void play() {
        if (game == null || game.won()) return;
        String text = input.getText().strip();
        int old = game.attempts();
        String result = game.guess(text, System.nanoTime());
        hint.setText(result);
        if (game.attempts() == old) LOG.warning("无效猜测 " + result);
        else history.setText("上一次猜测   " + Integer.parseInt(text));
        input.clear();
        input.requestFocus();
        updateTime();
        if (!game.won()) return;

        input.setDisable(true);
        submit.setDisable(true);
        Score score = new Score(player, game.attempts(), game.millis(), LocalDate.now().toString());
        history.setText(score.comment() + "   ·   答案 " + Integer.parseInt(text));
        LOG.info("猜中，次数 " + score.attempts());
        try {
            board.add(score);
            refresh();
        } catch (Exception ex) { error("保存失败", ex); }
    }

    private void refresh() {
        try {
            List<Score> scores = board.read();
            ranks.getItems().clear();
            int i = 1;
            for (Score s : scores) {
                ranks.getItems().add(String.format("%02d    %s    ·    %d 次    %.3f 秒%n         %s",
                        i++, s.name(), s.attempts(), s.millis() / 1000.0, s.date()));
            }
            notice.setText("按次数优先，同次数用时短者在前");
        } catch (Exception ex) { error("读取失败", ex); }
    }

    private void clearScores() {
        Alert ask = new Alert(Alert.AlertType.CONFIRMATION,
                "确认清空所有成绩？此操作无法撤销。", ButtonType.CANCEL, ButtonType.OK);
        if (ask.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            board.clear();
            refresh();
            LOG.info("已确认清空排行榜");
        } catch (Exception ex) { error("清空失败", ex); }
    }

    private void error(String message, Exception ex) {
        notice.setText(message + "，请检查 data/game.log");
        LOG.log(Level.WARNING, message, ex);
    }
}
