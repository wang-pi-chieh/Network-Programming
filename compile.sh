#!/bin/bash
# 編譯所有 Java 文件

cd "$(dirname "$0")"

echo "🔨 開始編譯..."

# 創建目標目錄
mkdir -p target/classes
mkdir -p target/classes/assets/object

# 複製資源
cp src/object/* target/classes/assets/object/ 2>/dev/null || :
if [ -d "src/main/resources" ]; then
    cp -r src/main/resources/* target/classes/ 2>/dev/null || :
fi

# 編譯服務器
echo "📦 編譯服務器..."
javac -d target/classes -cp ".:target/classes" src/*.java

if [ $? -eq 0 ]; then
    echo "✅ 編譯成功！"
else
    echo "❌ 編譯失敗，請檢查錯誤信息"
    exit 1
fi


