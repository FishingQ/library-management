@echo off
chcp 65001 >nul
title 图书管理系统 - 服务端
echo.
echo ╔══════════════════════════════════════════════╗
echo ║          📚 图书管理系统 — 服务端            ║
echo ╚══════════════════════════════════════════════╝
echo.
echo 正在编译服务端...
javac -encoding UTF-8 -proc:none -cp "src\lib\mysql-connector-j-8.0.33.jar;lib\*" -d out\production\TestJava src\common\*.java src\dbConnect\*.java src\server\*.java
if %ERRORLEVEL% NEQ 0 (
    echo ❌ 编译失败，请检查错误信息！
    pause
    exit /b 1
)
echo ✅ 编译完成，正在启动服务端...
echo.
java -cp "out\production\TestJava;src\lib\mysql-connector-j-8.0.33.jar;lib\*" server.LibraryServer
pause
