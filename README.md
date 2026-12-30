# 拾数 · D03 猜数游戏

面向单人练习的离线 JavaFX 游戏。输入昵称（空白默认“玩家”），点击开始，输入 1 到 100 的整数后回车。根据提示缩小范围，猜中后显示评语并保存成绩。重开会放弃当前局。排行榜支持确认后清空。

## 构建和启动

Windows x64，JDK 21，Maven 3.9。首次解析依赖需要网络。在根目录执行 `mvn test` 和 `mvn javafx:run`。IDEA 打开 pom.xml，加载 Maven，运行 guess.Main。

课堂派源码包及 Git 不含 JAR。本地完整演示目录另配 lib、Guess.jar。用 `java -jar Guess.jar` 或 run.bat 启动。仅完整目录可用 build.bat 离线编译、打包和运行测试。

## 规则

- 点击开始时计时，猜中时冻结。有效整数每猜一次计一次，重复也计。空白、非整数、越界值不计次，计时继续。
- 5 次内且不超过 30 秒为“又快又准”，其余 7 次内为“稳扎稳打”，再多为“坚持到底”。榜单先比次数，再比毫秒，都相同时保留先后顺序。
- data/scores.json 保存昵称、次数、毫秒数和日期。请使用昵称。data/game.log 记录启动、无效猜测、命中和异常。同一目录只允许一个 Main 进程运行。
- 损坏演练只用副本。关闭后备份 scores.json，写入单个左方括号，重启查看日志中的 Board.read。关闭后还原备份，或将测试文件改为 [] 重启。读取失败时不会用新成绩覆盖原文件。
- 练习修改范围时，在项目副本把 Game.MAX 从 100 改到 50，重新构建，确认 51 不计次、50 计次。不同范围的练习请使用不同目录，避免混合排名。

## 核心代码索引

|位置|方法与责任|
|---|---|
|guess/Main.java|main，锁定目录、配置日志、启动 JavaFX|
|guess/model/Game.java|构造器生成答案，guess 校验、比较、计时|
|guess/model/Score.java|成绩记录与 comment 评语|
|guess/repository/Board.java|read 排序、add 追加、write 写文件、clear 清空|
|guess/ui/GuessApp.java|start 创建窗口、newGame 开局、play 提交、refresh 刷榜|
|src/test/java/guess/GuessTest.java|JUnit 5，固定随机源测端点，临时目录测持久化|

使用 OpenAI Codex 辅助设计、实现和自动化验证。依赖 JavaFX 21.0.6、Gson 2.11.0、JUnit Jupiter 5.11.4。
