@echo off
REM Compile everything into out\ and run the test suite.
javac -d out src\pumping\*.java test\pumping\*.java
if errorlevel 1 exit /b 1
java -cp out pumping.PumpingTests
