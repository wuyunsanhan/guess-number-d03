@echo off
cd /d "%~dp0"
if not exist target\classes mkdir target\classes
set "src=src\main\java\guess"
javac -encoding UTF-8 -cp "lib/*" -d target\classes %src%\*.java %src%\model\*.java %src%\repository\*.java %src%\ui\*.java || exit /b 1
jar cfm Guess.jar manifest.txt -C target\classes . || exit /b 1
javac -encoding UTF-8 -cp "lib/*;target/classes" -d target src/test/java/guess/GuessTest.java || exit /b 1
java -cp "target;target/classes;lib/*" org.junit.platform.console.ConsoleLauncher execute -c guess.GuessTest --disable-ansi-colors --details=flat

