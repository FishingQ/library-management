@echo off
chcp 65001 >nul
title 图书管理系统 - EXE构建
echo.
echo ╔══════════════════════════════════════════════╗
echo ║     📚 图书管理系统 — EXE 构建脚本           ║
echo ╚══════════════════════════════════════════════╝
echo.

set "PROJECT_DIR=%~dp0"
set "DIST_DIR=%PROJECT_DIR%dist"
set "EXE_DIR=%DIST_DIR%\exe"

:: 先打包 JAR
echo [1/2] 构建 JAR 包...
call "%PROJECT_DIR%build-jar.bat"
if %ERRORLEVEL% NEQ 0 (
    echo ❌ JAR 构建失败
    pause
    exit /b 1
)

echo.
echo [2/2] 使用 jpackage 创建 EXE...

:: 检查 jpackage 是否可用
where jpackage >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ⚠ 未找到 jpackage 工具！
    echo.
    echo jpackage 需要 JDK 14+，请确认：
    echo 1. 已安装 JDK 14 或更高版本
    echo 2. JAVA_HOME 环境变量已配置
    echo 3. %%JAVA_HOME%%\bin 在 PATH 中
    echo.
    echo ── 替代方案 ──
    echo 您可以使用以下方式运行程序：
    echo   1. 双击 start-all.bat 一键启动
    echo   2. java -jar dist\library-manager.jar
    echo.
    pause
    exit /b 1
)

:: 创建输出目录
if exist "%EXE_DIR%" rmdir /s /q "%EXE_DIR%"
mkdir "%EXE_DIR%"

:: 使用 jpackage 创建 EXE
jpackage ^
    --name "图书管理系统" ^
    --input "%DIST_DIR%" ^
    --main-jar "library-manager.jar" ^
    --main-class launcher.Launcher ^
    --type exe ^
    --dest "%EXE_DIR%" ^
    --vendor "Library" ^
    --app-version "8.0" ^
    --description "图书管理系统 V8.0" ^
    --win-console ^
    --win-shortcut ^
    --win-menu

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ⚠ jpackage 构建失败！
    echo 这可能是由于缺少 WiX Toolset 或其他依赖。
    echo.
    echo ── 替代方案 ──
    echo 直接使用 JAR 运行：
    echo   java -jar dist\library-manager.jar
    echo.
    echo 或使用启动脚本：
    echo   start-all.bat
    pause
    exit /b 1
)

echo.
echo ╔══════════════════════════════════════════════╗
echo ║  ✅ EXE 构建完成！                           ║
echo ║  输出目录: dist\exe\                          ║
echo ║  安装程序: 图书管理系统-8.0.exe               ║
echo ╚══════════════════════════════════════════════╝
echo.
pause
