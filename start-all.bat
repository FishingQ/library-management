@echo off
chcp 65001 >nul
title 图书管理系统 - 一键启动
echo.
echo ╔══════════════════════════════════════════════╗
echo ║       📚 图书管理系统 — 一键启动             ║
echo ╚══════════════════════════════════════════════╝
echo.

set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out\production\TestJava"
set "LIB_DIR=%PROJECT_DIR%lib"
set "SRC_LIB=%PROJECT_DIR%src\lib"

:: 检查 Java 环境
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ❌ 未找到 Java！请先安装 JDK 并配置 JAVA_HOME
    pause
    exit /b 1
)

echo [1/3] 编译全部源码...
javac -encoding UTF-8 -proc:none ^
    -cp "%SRC_LIB%\mysql-connector-j-8.0.33.jar;%LIB_DIR%\*" ^
    -d "%OUT_DIR%" ^
    src\common\*.java ^
    src\dbConnect\*.java ^
    src\server\*.java ^
    src\client\*.java ^
    src\UI\*.java ^
    src\launcher\*.java

if %ERRORLEVEL% NEQ 0 (
    echo ❌ 编译失败，请检查错误信息！
    pause
    exit /b 1
)
echo ✅ 编译完成

echo.
echo [2/3] 启动服务端（新窗口）...
start "图书管理-服务端" java -cp "%OUT_DIR%;%SRC_LIB%\mysql-connector-j-8.0.33.jar;%LIB_DIR%\*" server.LibraryServer

echo [3/3] 等待服务端就绪...
:: 等待 2 秒
timeout /t 2 /nobreak >nul

echo 启动客户端...
start "图书管理-客户端" java -Dfile.encoding=UTF-8 -cp "%OUT_DIR%;%SRC_LIB%\mysql-connector-j-8.0.33.jar;%LIB_DIR%\*" launcher.Launcher

echo.
echo ╔══════════════════════════════════════════════╗
echo ║  ✅ 启动完成！                                 ║
echo ║  服务端窗口 + 启动器窗口已打开                     ║
echo ║  在启动器面板中点击"打开客户端"即可使用              ║
echo ╚══════════════════════════════════════════════╝
echo.
pause
