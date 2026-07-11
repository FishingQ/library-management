@echo off
chcp 65001 >nul
title 图书管理系统 - 客户端
echo.
echo ╔══════════════════════════════════════════════╗
echo ║          📚 图书管理系统 — 客户端               ║
echo ╚══════════════════════════════════════════════╝
echo.
echo 正在编译客户端...
javac -encoding UTF-8 -proc:none -cp "src\lib\mysql-connector-j-8.0.33.jar;lib\*" -d out\production\TestJava src\common\*.java src\client\*.java src\UI\*.java
if %ERRORLEVEL% NEQ 0 (
    echo ❌ 编译失败，请检查错误信息！
    pause
    exit /b 1
)
echo ✅ 编译完成，正在启动客户端...
echo.
java -Dfile.encoding=UTF-8 -cp "out\production\TestJava;src\lib\mysql-connector-j-8.0.33.jar;lib\*" UI.LoginFrame
pause
