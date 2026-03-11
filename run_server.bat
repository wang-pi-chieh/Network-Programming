@echo off
chcp 65001 >nul


REM ==========================

REM  Run Game Server (Windows)

REM ==========================

cd /d "%~dp0"

echo 🔨 編譯服務器...


REM Windows classpath 用 ;
javac -d target\classes -cp ".;target\classes" src\GameServer.java

IF %ERRORLEVEL% EQU 0 (
    echo ✅ 編譯成功，啟動服務器...
    java -cp "target\classes" GameServer
) ELSE (
    echo ❌ 編譯失敗，無法啟動服務器
    exit /b 1
)