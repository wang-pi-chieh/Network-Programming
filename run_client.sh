#!/bin/bash
# 運行遊戲客戶端

cd "$(dirname "$0")"

# 先編譯
echo "🔨 編譯客戶端..."
javac -d target/classes -cp ".:target/classes" src/GameClient.java

if [ $? -eq 0 ]; then
    echo "✅ 編譯成功，啟動客戶端..."
    java -cp "target/classes" GameClient
else
    echo "❌ 編譯失敗，無法啟動客戶端"
    exit 1
fi

