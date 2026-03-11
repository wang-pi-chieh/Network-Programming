
import java.awt.*;

public class ArcherRenderer implements CharacterRenderer {
    // ==========================================
    // 1. 角色數值設定 (Character Stats)
    // ==========================================
    public static final int MAX_HEALTH = CharacterStats.Archer.MAX_HEALTH;
    public static final int ATTACK_POWER = CharacterStats.Archer.ATTACK_POWER;
    public static final int MOVE_SPEED = CharacterStats.Archer.MOVE_SPEED;

    // ==========================================
    // 2. 繪製角色 (Draw Character)
    // ==========================================
    @Override
    public void draw(Graphics2D g2d, GameClient.PlayerDisplay player, GameClient.AttackAnimation attackAnim) {
        // 弓手 - 森林守護者 (Forest Guardian)
        // 弓身 (藤蔓纏繞)
        g2d.setColor(new Color(0x558B2F)); // 深綠色
        g2d.setStroke(new BasicStroke(3));
        g2d.drawArc(10, -15, 20, 30, 90, 180);

        // 葉子裝飾
        g2d.setColor(new Color(0x7CB342)); // 嫩綠色
        g2d.fillOval(8, -18, 6, 6);
        g2d.fillOval(8, 12, 6, 6);

        g2d.setColor(new Color(0xEEEEEE)); // 弦
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(20, -15, 20, 15);

        // 種子箭
        g2d.setColor(new Color(0x33691E)); // 深橄欖綠
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(15, 0, 35, 0);
        g2d.setColor(Color.GREEN); // 箭頭 (發光種子)
        g2d.fillOval(32, -2, 4, 4);

        // 兜帽 (森林迷彩)
        g2d.setColor(new Color(0x2E7D32)); // 森林綠
        g2d.fillArc(-11, -24, 22, 22, 0, 180);
    }

    // ==========================================
    // 3. 繪製技能特效 (Draw Skill Effects)
    // ==========================================
    @Override
    public void drawSkillEffect(Graphics2D g2d, GameClient.SkillEffect effect) {
        if (effect.type.equals("dash")) {
            // SDG 13: Climate Action - "Wind Walker" (御風而行)
            // 藍白色氣流，象徵清潔空氣
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(200, 240, 255)); // Sky Blue
            g2d.setStroke(new BasicStroke(2));

            // 螺旋氣流
            for (int i = 0; i < 3; i++) {
                g2d.drawArc((int) effect.x - 20 - i * 5, (int) effect.y - 20 - i * 5, 40 + i * 10, 40 + i * 10,
                        (int) (progress * 360), 120);
            }
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        } else if (effect.type.equals("e_skill")) { // 這裡對應 E 技能 (Root)
            // SDG 15: Life on Land - "根鬚纏繞" (Root Trap)
            // 範圍內敵人定身 2 秒
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int radius = 400; // 與伺服器端範圍一致

            // 範圍圓圈 - 擴展效果
            int expandRadius = (int) (radius * Math.min(1.0f, progress * 2.5f));

            // 地面藤蔓範圍（半透明綠色填充）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.25f));
            g2d.setColor(new Color(34, 139, 34)); // Forest Green
            g2d.fillOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 外圈邊緣 - 藤蔓纏繞效果
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            g2d.setColor(new Color(0x33691E)); // Dark Olive Green
            g2d.setStroke(new BasicStroke(4));
            g2d.drawOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 第二層圓圈
            int innerRadius = (int) (expandRadius * 0.7f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
            g2d.setColor(new Color(0x558B2F));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval((int) effect.x - innerRadius, (int) effect.y - innerRadius,
                    innerRadius * 2, innerRadius * 2);

            // 從中心向外延伸的藤蔓線條
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(new Color(0x2E7D32));
            g2d.setStroke(new BasicStroke(3));
            for (int i = 0; i < 12; i++) {
                double angle = Math.toRadians(i * 30 + progress * 45);
                int startR = 30;
                int endR = expandRadius;
                // 波浪形藤蔓
                for (int j = 0; j < 5; j++) {
                    double r1 = startR + (endR - startR) * j / 5.0;
                    double r2 = startR + (endR - startR) * (j + 1) / 5.0;
                    double wave = Math.sin(j * Math.PI + progress * Math.PI * 4) * 15;
                    int x1 = (int) (effect.x + Math.cos(angle) * r1 + Math.cos(angle + Math.PI / 2) * wave);
                    int y1 = (int) (effect.y + Math.sin(angle) * r1 + Math.sin(angle + Math.PI / 2) * wave);
                    int x2 = (int) (effect.x + Math.cos(angle) * r2 - Math.cos(angle + Math.PI / 2) * wave);
                    int y2 = (int) (effect.y + Math.sin(angle) * r2 - Math.sin(angle + Math.PI / 2) * wave);
                    g2d.drawLine(x1, y1, x2, y2);
                }
            }

            // 散布的葉子
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.7f));
            g2d.setColor(new Color(0x7CB342)); // Lime Green
            for (int i = 0; i < 16; i++) {
                double leafAngle = Math.toRadians(i * 22.5 + progress * 60);
                int leafDist = (int) (expandRadius * (0.3 + Math.random() * 0.6));
                int leafX = (int) (effect.x + Math.cos(leafAngle) * leafDist);
                int leafY = (int) (effect.y + Math.sin(leafAngle) * leafDist);
                // 旋轉的葉子
                g2d.fillOval(leafX - 5, leafY - 8, 10, 16);
            }

            // 中心爆發效果
            if (progress < 0.3f) {
                float burstAlpha = (0.3f - progress) / 0.3f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, burstAlpha * 0.6f));
                g2d.setColor(new Color(144, 238, 144)); // Light Green
                int burstSize = (int) (80 * (1 - progress * 2));
                g2d.fillOval((int) effect.x - burstSize / 2, (int) effect.y - burstSize / 2, burstSize, burstSize);
            }

            // 定身文字提示
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(255, 255, 200));
            g2d.setFont(new Font("Dialog", Font.BOLD, 14));
            String rootText = "ROOT!";
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(rootText);
            g2d.drawString(rootText, (int) effect.x - textWidth / 2, (int) effect.y - expandRadius - 10);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        } else if (effect.type.equals("ultimate")) {
            // SDG 15: Life on Land - "種子箭雨" (Seed Arrow Storm)
            // 朝四面八方射箭
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int radius = 400; // 與伺服器端範圍一致

            // 箭矢飛行距離（隨時間擴展）
            int arrowDistance = (int) (radius * Math.min(1.0f, progress * 1.5f));

            // 範圍圓圈
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.2f));
            g2d.setColor(new Color(0, 200, 100));
            g2d.fillOval((int) effect.x - radius, (int) effect.y - radius, radius * 2, radius * 2);

            // 外圈邊緣
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(new Color(50, 205, 50)); // Lime Green
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval((int) effect.x - radius, (int) effect.y - radius, radius * 2, radius * 2);

            // 朝 16 個方向射出箭矢
            int numArrows = 16;
            for (int i = 0; i < numArrows; i++) {
                double angle = Math.toRadians(i * (360.0 / numArrows) + progress * 30); // 輕微旋轉效果

                // 箭矢起點和終點
                int startX = (int) (effect.x + Math.cos(angle) * 20);
                int startY = (int) (effect.y + Math.sin(angle) * 20);
                int endX = (int) (effect.x + Math.cos(angle) * arrowDistance);
                int endY = (int) (effect.y + Math.sin(angle) * arrowDistance);

                // 箭桿
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
                g2d.setColor(new Color(139, 90, 43)); // 棕色箭桿
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(startX, startY, endX, endY);

                // 箭頭（三角形）
                g2d.setColor(new Color(192, 192, 192)); // 銀色箭頭
                int arrowHeadSize = 8;
                double arrowAngle = angle;
                int tipX = endX;
                int tipY = endY;
                int leftX = (int) (tipX - Math.cos(arrowAngle - Math.PI / 6) * arrowHeadSize);
                int leftY = (int) (tipY - Math.sin(arrowAngle - Math.PI / 6) * arrowHeadSize);
                int rightX = (int) (tipX - Math.cos(arrowAngle + Math.PI / 6) * arrowHeadSize);
                int rightY = (int) (tipY - Math.sin(arrowAngle + Math.PI / 6) * arrowHeadSize);
                g2d.fillPolygon(new int[] { tipX, leftX, rightX }, new int[] { tipY, leftY, rightY }, 3);

                // 箭尾羽毛
                g2d.setColor(new Color(0, 255, 127)); // 綠色羽毛
                int featherX = startX;
                int featherY = startY;
                g2d.fillOval(featherX - 3, featherY - 3, 6, 6);
            }

            // 中心爆發光效
            if (progress < 0.4f) {
                float burstAlpha = (0.4f - progress) / 0.4f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, burstAlpha * 0.7f));
                g2d.setColor(new Color(144, 238, 144)); // Light Green
                int burstSize = (int) (60 * (1 - progress));
                g2d.fillOval((int) effect.x - burstSize / 2, (int) effect.y - burstSize / 2, burstSize, burstSize);

                // 中心發光圈
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval((int) effect.x - burstSize / 2, (int) effect.y - burstSize / 2, burstSize, burstSize);
            }

            // 飄落的葉子效果
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(new Color(34, 139, 34)); // Forest Green
            for (int i = 0; i < 8; i++) {
                double leafAngle = Math.toRadians(i * 45 + progress * 180);
                int leafDist = (int) (arrowDistance * 0.5 + Math.sin(progress * Math.PI * 2 + i) * 30);
                int leafX = (int) (effect.x + Math.cos(leafAngle) * leafDist);
                int leafY = (int) (effect.y + Math.sin(leafAngle) * leafDist);
                g2d.fillOval(leafX - 4, leafY - 6, 8, 12);
            }

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }
}
