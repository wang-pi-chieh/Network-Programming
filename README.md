# 🌍 SDGsio - EcoWarriors.io

.io 風格的無限混戰遊戲，結合 SDGs 教育元素。

## 🎮 遊戲特色

- ✅ **無時間限制** - 遊戲持續進行
- ✅ **隨時加入/離開** - 玩家可以隨時進出
- ✅ **即時排行榜** - 顯示當前前 10 名
- ✅ **持續重生** - 死亡後 3 秒立即重生
- ✅ **像素風格** - 經典像素藝術風格

## 🎯 遊戲玩法

### 職業選擇

| 職業 | 血量 | 攻擊 | 速度 | 特色 |
|------|------|------|------|------|
| **戰士** | 150 | 25 | 100 | 高血量，突進技能 |
| **弓手** | 80 | 20 | 120 | 高機動，遠程攻擊 |
| **工程師** | 100 | 15 | 90 | 放置炮塔，控場 |
| **刺客** | 70 | 30 | 140 | 高爆發，隱身 |

### 操作方式

- **WASD** 或 **方向鍵** - 移動
- **滑鼠移動** - 瞄準方向
- **左鍵** - 普通攻擊
- **Q** - 技能 1
- **E** - 技能 2
- **R** - 技能 3（大招）

### 計分系統

- 擊殺玩家 = +1 分
- 助攻 = +0.5 分
- 連殺獎勵：
  - 3 連殺 = +2 分
  - 5 連殺 = +5 分
  - 10 連殺 = +10 分

## 🚀 快速開始

### 環境要求

- Java 17+
- Maven 3.6+

### 運行步驟

1. **編譯項目**
```bash
mvn clean install
```

2. **運行應用**
```bash
mvn spring-boot:run
```

3. **打開瀏覽器**
```
http://localhost:8080
```

4. **開始遊戲**
   - 輸入暱稱
   - 選擇職業
   - 點擊「開始遊戲」

## 🏗️ 技術架構

### 後端
- **Spring Boot 3.1.5** - 應用框架
- **WebSocket (STOMP)** - 即時通訊
- **Java 17** - 開發語言

### 前端
- **Phaser 3** - 遊戲引擎
- **SockJS + STOMP** - WebSocket 客戶端
- **HTML5 + CSS3 + JavaScript** - 前端技術

### 核心系統

1. **GameWorld** - 遊戲世界管理
2. **Player** - 玩家系統
3. **GameLoop** - 遊戲循環（每秒 20 次更新）
4. **Leaderboard** - 排行榜系統

## 📁 項目結構

```
網路程式設計/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── ecowarriors/
        │           ├── SdgsioApplication.java
        │           ├── config/
        │           │   ├── WebSocketConfig.java
        │           │   ├── SchedulingConfig.java
        │           │   └── WebConfig.java
        │           ├── controller/
        │           │   └── GameController.java
        │           ├── model/
        │           │   ├── Player.java
        │           │   ├── GameObject.java
        │           │   ├── PlayerInput.java
        │           │   └── GameState.java
        │           └── service/
        │               ├── GameWorld.java
        │               └── GameLoop.java
        └── resources/
            ├── application.properties
            └── static/
                ├── index.html
                └── game.js
```

## 🎨 像素風格設計

遊戲採用像素藝術風格：
- 32x32 像素角色
- 簡單的顏色塊代表不同職業
- 經典的 8-bit 風格 UI

## 🌱 SDGs 教育元素

遊戲中融入 SDGs 主題：
- 職業技能名稱與環保相關（如「森林再生」「太陽能塔」）
- 擊殺訊息使用環保術語
- 地圖主題反映環境保護概念

## 🔧 開發說明

### 修改遊戲參數

編輯 `src/main/resources/application.properties`:
```properties
game.world.width=4000
game.world.height=4000
game.tick-rate=20
game.respawn-time=3000
```

### 添加新職業

1. 在 `Player.java` 的 `initializeClass()` 方法中添加新職業屬性
2. 在 `GameWorld.java` 的 `handleSkillQ/E/R()` 中添加技能邏輯
3. 在前端 `game.js` 的 `createPlayer()` 中添加視覺表現

## 📝 待實現功能

- [ ] 小地圖系統
- [ ] 更多補給箱類型
- [ ] 特殊事件系統（污染風暴、能量爆發等）
- [ ] 成就系統
- [ ] 音效和背景音樂
- [ ] 更豐富的像素藝術資源

## 📄 授權

本項目僅供學習使用。

## 👥 貢獻

歡迎提交 Issue 和 Pull Request！

---

**享受遊戲，保護地球！🌍**
