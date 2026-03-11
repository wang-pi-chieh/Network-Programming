
import java.awt.*;

public class GameMap {
    // 世界大小常數
    public static final int WIDTH = 4000;
    public static final int HEIGHT = 4000;

    public void draw(Graphics2D g2d, double viewOffsetX, double viewOffsetY, int screenWidth, int screenHeight) {
        // 繪製地圖背景
        g2d.setColor(new Color(0x2d5016));
        g2d.fillRect(0, 0, screenWidth, screenHeight);

        // 繪製草地細節 (Procedural Grass)
        g2d.setColor(new Color(0x355e1b));

        // 優化渲染：只繪製視野內的草地
        int startX = (int) (viewOffsetX / 50) * 50;
        int startY = (int) (viewOffsetY / 50) * 50;

        for (int x = startX; x < startX + screenWidth + 100; x += 50) {
            for (int y = startY; y < startY + screenHeight + 100; y += 50) {
                // 基於位置的偽隨機數，確保草地位置固定
                int seed = x * 12345 + y * 67890;
                if ((seed % 3) == 0) {
                    int gx = x - (int) viewOffsetX + (Math.abs(seed) % 40);
                    int gy = y - (int) viewOffsetY + ((Math.abs(seed) / 10) % 40);
                    g2d.drawLine(gx, gy, gx + 3, gy - 5);
                    g2d.drawLine(gx + 2, gy, gx + 5, gy - 4);
                }
            }
        }

        // 繪製世界邊界
        g2d.setColor(new Color(0, 0, 0, 100)); // 半透明黑色邊界
        g2d.setStroke(new BasicStroke(10));
        g2d.drawRect((int) -viewOffsetX, (int) -viewOffsetY, WIDTH, HEIGHT);
    }
}
