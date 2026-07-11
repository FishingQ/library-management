@echo off
chcp 65001 >nul
title 图书管理系统 - JAR打包
echo.
echo ╔══════════════════════════════════════════════╗
echo ║       📚 图书管理系统 — JAR 打包脚本          ║
echo ╚══════════════════════════════════════════════╝
echo.

set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out\production\TestJava"
set "LIB_DIR=%PROJECT_DIR%lib"
set "SRC_LIB=%PROJECT_DIR%src\lib"
set "DIST_DIR=%PROJECT_DIR%dist"

:: 清理旧文件
if exist "%DIST_DIR%" rmdir /s /q "%DIST_DIR%"
mkdir "%DIST_DIR%"

echo [1/3] 编译所有源码...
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
echo [2/3] 复制依赖JAR到输出目录...
copy "%SRC_LIB%\mysql-connector-j-8.0.33.jar" "%OUT_DIR%\" >nul
xcopy /E /I /Y "%LIB_DIR%" "%OUT_DIR%\lib\" >nul
echo ✅ 依赖已复制

echo.
echo [3/3] 创建 JAR 文件...

:: 创建 MANIFEST 文件
echo Manifest-Version: 1.0 > "%DIST_DIR%\MANIFEST.MF"
echo Main-Class: launcher.Launcher >> "%DIST_DIR%\MANIFEST.MF"
echo Class-Path: mysql-connector-j-8.0.33.jar lib/poi-5.2.5.jar lib/poi-ooxml-5.2.5.jar lib/poi-ooxml-lite-5.2.5.jar lib/commons-collections4-4.4.jar lib/commons-compress-1.25.0.jar lib/xmlbeans-5.2.0.jar lib/commons-io-2.16.1.jar lib/log4j-api-2.20.0.jar lib/log4j-core-2.20.0.jar >> "%DIST_DIR%\MANIFEST.MF"

:: 打包
cd /d "%OUT_DIR%"
jar cfm "%DIST_DIR%\library-manager.jar" "%DIST_DIR%\MANIFEST.MF" ^
    common\*.class ^
    dbConnect\*.class ^
    server\*.class ^
    client\*.class ^
    UI\*.class ^
    launcher\*.class ^
    mysql-connector-j-8.0.33.jar ^
    lib\

cd /d "%PROJECT_DIR%"
echo ✅ JAR 打包完成！

echo.
echo ╔══════════════════════════════════════════════╗
echo ║  ✅ 打包完成！                                ║
echo ║  输出目录: dist\                              ║
echo ║  library-manager.jar — 集成启动器             ║
echo ║  运行: java -jar dist\library-manager.jar     ║
echo ╚══════════════════════════════════════════════╝
echo.
pause
