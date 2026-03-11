# Lab07 範例應用分析

本文件說明我們如何將 `Lab07` (鍵盤事件與射擊基礎設計) 的概念應用於 `EcoWarriors` 專案中。

## 1. 雙緩衝繪圖 (Double Buffering)

**範例來源**: `Lab07` 中的 `paint` 方法使用了 `createImage` 和 `getGraphics` 來創建離屏緩衝區，防止畫面閃爍。

**專案應用**:
在 `GameClient.java` 的 `paint` 方法中，我們實現了相同的機制，並且進一步優化為**重用緩衝區**，以提高效能。

```java
// GameClient.java
if (bufferImage == null || bufferImage.getWidth(null) != getWidth() || bufferImage.getHeight(null) != getHeight()) {
    bufferImage = createImage(getWidth(), getHeight());
}
Graphics bg = bufferImage.getGraphics();
// ... 繪製所有內容到 bg ...
g.drawImage(bufferImage, 0, 0, this);
```

## 2. 投射物系統 (Projectile System)

**範例來源**: `Lab07` 展示了如何創建一個列表來管理多個子彈/投射物，並在每一幀更新它們的位置。

**專案應用**:
我們將此概念擴展為客戶端-伺服器架構：
- **伺服器端 (`GameServer.java`)**: 管理所有投射物的邏輯（移動、碰撞檢測）。
- **客戶端 (`GameClient.java`)**: 接收伺服器的投射物數據並進行渲染。
- **類別設計**: 參考範例建立了 `Projectile` (伺服器) 和 `ProjectileDisplay` (客戶端) 類別。

## 3. 殘影/拖尾特效 (Trail Effect)

**範例來源**: `Lab07` 使用歷史位置列表來繪製殘影，創造移動的速度感。

**專案應用**:
我們在 `GameClient.java` 中實現了 `playerTrails` 系統：
- 當玩家移動距離超過閾值時，記錄當前位置和角度。
- 在繪製時，遍歷歷史記錄並繪製半透明的角色圖形。
- 優化：我們添加了透明度漸變 (`AlphaComposite`)，讓殘影更自然地消失。

```java
// GameClient.java
// 繪製殘影
for (TrailPoint point : trail) {
    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
    // ... 繪製角色 ...
}
```

## 4. 鍵盤事件處理 (Keyboard Handling)

**範例來源**: `Lab07` 使用 `KeyListener` 來監聽 `keyPressed` 和 `keyReleased` 事件，並使用布林變數 (`keyUp`, `keyDown` 等) 來記錄按鍵狀態。

**專案應用**:
我們完全沿用了這個模式來處理 `WASD` 移動和技能按鍵 (`Q`, `E`, `R`)。
- `keyPressed`: 設置對應的布林標記為 `true`。
- `keyReleased`: 設置為 `false`。
- `run` 循環: 根據布林標記發送移動指令給伺服器。

## 總結

`Lab07` 提供了多人連線遊戲所需的基礎圖形和輸入處理框架。我們在此基礎上增加了：
1.  **網路同步**: 將邏輯移至伺服器。
2.  **相機跟隨**: 讓視角跟隨玩家移動。
3.  **多職業系統**: 不同的渲染器 (`CharacterRenderer`)。
4.  **技能特效**: 華麗的視覺效果。
