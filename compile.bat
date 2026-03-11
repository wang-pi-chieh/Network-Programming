@echo off
chcp 65001 >nul


REM ==========================

REM  Windows Java Compile Script

REM ==========================

cd /d "%~dp0"

echo 🔨 開始編譯...


REM 創建目標目錄
if not exist target\classes (
    mkdir target\classes
)
if not exist target\classes\assets\object (
    mkdir target\classes\assets\object
)


REM 複製資源
if exist src\object\* (
    copy src\object\* target\classes\assets\object\ >nul 2>&1
)
if exist src\main\resources (
    xcopy /s /y src\main\resources\* target\classes\ >nul 2>&1
)


REM 編譯服務器
echo 📦 編譯服務器...
javac -d target\classes -cp ".;target\classes" src\*.java

IF %ERRORLEVEL% EQU 0 (
    echo ✅ 編譯成功！
) ELSE (
    echo ❌ 編譯失敗，請檢查錯誤信息
    exit /b 1
)
