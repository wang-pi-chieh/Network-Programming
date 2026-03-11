# Java AWT 版本遊戲說明

這是使用 Java AWT 桌面應用程序的版本，類似於你提供的井字遊戲範例。

## 📁 文件結構

```
src/main/java/com/ecowarriors/game/
├── GameServer.java  - 遊戲服務器
└── GameClient.java  - 遊戲客戶端
```

## 🚀 運行方式

### 1. 啟動服務器

```bash
# 方法 1: 使用腳本
./run_server.sh

# 方法 2: 手動編譯運行
javac -d target/classes src/main/java/com/ecowarriors/game/GameServer.java
java -cp target/classes com.ecowarriors.game.GameServer
```

服務器會在端口 **1236** 啟動。

### 2. 啟動客戶端

打開**多個終端窗口**，每個窗口運行一個客戶端：

```bash
# 方法 1: 使用腳本
./run_client.sh

# 方法 2: 手動編譯運行
javac -d target/classes src/main/java/com/ecowarriors/game/GameClient.java
java -cp target/classes com.ecowarriors.game.GameClient
```

## 🎮 遊戲操作

- **W/A/S/D** - 移動角色
- **滑鼠移動** - 控制角色面向方向
- **左鍵** - 攻擊
- **視窗關閉** - 離開遊戲

## 🎯 遊戲特色

- ✅ **無限混戰** - 無時間限制，持續進行
- ✅ **隨時加入** - 多個玩家可以同時連接
- ✅ **即時同步** - 所有玩家狀態即時更新
- ✅ **排行榜** - 右上角顯示分數排名
- ✅ **4 個職業** - 戰士、弓手、工程師、刺客

## 🎨 職業顏色

- **戰士** - 綠色
- **弓手** - 青色
- **工程師** - 黃色
- **刺客** - 紫色

## 📊 遊戲機制

- 擊殺玩家獲得 1 分
- 連殺會增加連殺數
- 死亡後可以繼續遊戲（簡化版本，沒有重生時間）
- 攻擊範圍：100 像素

## 🔧 技術細節

- **通信協議**: Java Socket (TCP)
- **數據格式**: DataInputStream/DataOutputStream
- **更新頻率**: 每秒 20 次（50ms）
- **地圖大小**: 4000x4000 像素
- **視窗大小**: 1200x800 像素

## 🐛 故障排除

### 連接失敗
- 確保服務器已啟動
- 檢查端口 1236 是否被占用
- 確認服務器地址為 localhost

### 看不到其他玩家
- 確保多個客戶端都已連接
- 檢查服務器控制台是否有連接日誌

### 無法移動
- 確保視窗有焦點（點擊視窗）
- 檢查鍵盤輸入是否正常

## 📝 與網頁版本的區別

| 特性 | Java AWT 版本 | 網頁版本 |
|------|--------------|----------|
| 界面 | 桌面應用 | 瀏覽器 |
| 通信 | Java Socket | WebSocket |
| 圖形 | AWT Graphics | Phaser 3 |
| 部署 | 需要 Java 環境 | 只需瀏覽器 |

## 💡 擴展建議

1. **添加重生機制** - 死亡後 3 秒重生
2. **技能系統** - 實現 Q/E/R 技能
3. **補給箱** - 地圖上隨機生成補給
4. **更精緻的圖形** - 使用圖片資源代替簡單方塊
5. **音效** - 添加攻擊和擊殺音效

---

**享受遊戲！** 🎮


