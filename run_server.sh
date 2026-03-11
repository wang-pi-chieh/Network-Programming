#!/bin/bash
# 運行遊戲服務器

cd "$(dirname "$0")"

# 先編譯
echo "🔨 編譯服務器..."
javac -d target/classes -cp ".:target/classes" src/GameServer.java

if [ $? -eq 0 ]; then
    echo "✅ 編譯成功，啟動服務器..."
    java -cp "target/classes" GameServer
else
    echo "❌ 編譯失敗，無法啟動服務器"
    exit 1
fi

