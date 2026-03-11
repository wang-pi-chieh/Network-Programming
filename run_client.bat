@echo off
chcp 65001 >nul


REM ==========================

REM  Run Game Client (Windows)

REM ==========================

cd /d "%~dp0"

echo 🔨 編譯客戶端...


REM Windows classpath 用 ;
javac -d target\classes -cp ".;target\classes" src\GameClient.java

IF %ERRORLEVEL% EQU 0 (
    echo ✅ 編譯成功，啟動客戶端...
    java -cp "target\classes" GameClient
) ELSE (
    echo ❌ 編譯失敗，無法啟動客戶端
    exit /b 1
)
