
import java.awt.*;
import java.awt.geom.*;

public class MageRenderer implements CharacterRenderer {
    // ==========================================
    // 1. 角色數值設定 (Character Stats)
    // ==========================================
    public static final int MAX_HEALTH = CharacterStats.Mage.MAX_HEALTH;
    public static final int ATTACK_POWER = CharacterStats.Mage.ATTACK_POWER;
    public static final int MOVE_SPEED = CharacterStats.Mage.MOVE_SPEED;

    // ==========================================
    // 2. 繪製角色 (Draw Character)
    // ==========================================
    @Override
    public void draw(Graphics2D g2d, GameClient.PlayerDisplay player, GameClient.AttackAnimation attackAnim) {
        // 法師 - 清潔能源法師 (Clean Energy Mage)
        // 法杖 (風力發電機造型)
        g2d.setColor(new Color(0xEEEEEE)); // 白色
        g2d.fillRect(15, -20, 4, 40); // 杖身

        // 頂端風車
        g2d.setColor(new Color(0x29B6F6)); // 淺藍色
        g2d.fillOval(12, -25, 10, 10); // 中心

        // 旋轉葉片
        long time = System.currentTimeMillis();
        double angle = (time % 1000) / 1000.0 * 360;
        AffineTransform old = g2d.getTransform();
        g2d.translate(17, -20);
        g2d.rotate(Math.toRadians(angle));
        g2d.setColor(new Color(0x81D4FA));
        for (int i = 0; i < 3; i++) {
            g2d.fillOval(-3, -15, 6, 15);
            g2d.rotate(Math.toRadians(120));
        }
        g2d.setTransform(old);

        // 法師帽 (帶有太陽能板紋路)
        g2d.setColor(new Color(0xFFC107)); // 琥珀色
        Path2D hat = new Path2D.Double();
        hat.moveTo(-5, -20);
        hat.lineTo(25, -20);
        hat.lineTo(10, -40); // 帽尖
        hat.closePath();
        g2d.fill(hat);

        // 太陽能板網格
        g2d.setColor(new Color(0x333333));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(5, -20, 10, -40);
        g2d.drawLine(15, -20, 10, -40);

        // 攻擊特效 (光球)
        if (attackAnim != null && !attackAnim.isExpired()) {
            float progress = attackAnim.getProgress();
            double distance = progress * 50;

            g2d.setColor(new Color(0xFFEB3B)); // 黃色光球
            g2d.fillOval((int) (20 + distance), -5, 12, 12);

            // 拖尾
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g2d.fillOval((int) (15 + distance), -5, 10, 10);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }

    // ==========================================
    // 3. 繪製技能特效 (Draw Skill Effects)
    // ==========================================
    @Override
    public void drawSkillEffect(Graphics2D g2d, GameClient.SkillEffect effect) {
        if (effect.type.equals("beam") || effect.type.equals("dash")) { // Q: Solar Beam (太陽能光束)
            // SDG 7: Clean Energy - "Solar Beam" - 600長度，15度扇形
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int beamLength = 600;

            // 光束漸變（從玩家向外擴展）
            int currentLength = (int) (beamLength * Math.min(1.0f, progress * 3));

            // 保存當前變換
            AffineTransform oldTransform = g2d.getTransform();

            // 移動到玩家位置並旋轉到正確角度
            g2d.translate(effect.x, effect.y);
            g2d.rotate(Math.toRadians(effect.angle));

            // 主光束 - 金黃色漸變矩形
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
            GradientPaint beamGradient = new GradientPaint(
                    0, 0, new Color(255, 255, 200, (int) (200 * alpha)),
                    currentLength, 0, new Color(255, 200, 0, (int) (50 * alpha)));
            g2d.setPaint(beamGradient);

            // 扇形光束區域
            int beamWidth = (int) (currentLength * Math.tan(Math.toRadians(15)));
            int[] xPoints = { 0, currentLength, currentLength, 0 };
            int[] yPoints = { -10, -beamWidth, beamWidth, 10 };
            g2d.fillPolygon(xPoints, yPoints, 4);

            // 核心光束（更亮的中心）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            g2d.setColor(new Color(255, 255, 220));
            g2d.fillRect(0, -5, currentLength, 10);

            // 外圈白色高光邊緣
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawPolygon(xPoints, yPoints, 4);

            // 能量粒子沿光束飛行
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            for (int i = 0; i < 10; i++) {
                double particlePos = ((progress * 4 + i * 0.1) % 1.0);
                int px = (int) (particlePos * currentLength);
                int py = (int) (Math.sin(i * 2 + progress * 30) * (beamWidth * particlePos * 0.5));
                g2d.setColor(new Color(255, 255, 100));
                g2d.fillOval(px - 4, py - 4, 8, 8);
                // 粒子光暈
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));
                g2d.fillOval(px - 8, py - 8, 16, 16);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            }

            // 光束末端擴散效果
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.4f));
            g2d.setColor(new Color(255, 200, 50));
            int endSize = (int) (beamWidth * 1.5);
            g2d.fillOval(currentLength - endSize / 2, -endSize / 2, endSize, endSize);

            g2d.setTransform(oldTransform);

            // 起點爆發效果（在原始坐標系）
            if (progress < 0.3f) {
                float burstAlpha = (0.3f - progress) / 0.3f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, burstAlpha * 0.9f));
                g2d.setColor(Color.WHITE);
                int burstSize = (int) (80 * (1 - progress));
                g2d.fillOval((int) effect.x - burstSize / 2, (int) effect.y - burstSize / 2, burstSize, burstSize);

                // 放射狀光線
                g2d.setStroke(new BasicStroke(3));
                for (int i = 0; i < 8; i++) {
                    double rayAngle = Math.toRadians(i * 45 + progress * 90);
                    int rayLen = (int) (burstSize * 0.8);
                    g2d.drawLine((int) effect.x, (int) effect.y,
                            (int) (effect.x + Math.cos(rayAngle) * rayLen),
                            (int) (effect.y + Math.sin(rayAngle) * rayLen));
                }
            }

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        } else if (effect.type.equals("e_skill")) { // E: Renewable Burst (AOE)
            // SDG 7: Clean Energy - "Renewable Burst" - 350範圍
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int radius = 350;

            // 擴展的能量圈
            int expandRadius = (int) (radius * Math.min(1.0f, progress * 2.0f));

            // 內部填充 - 紫綠色漸變
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));
            GradientPaint aoeGradient = new GradientPaint(
                    (float) effect.x, (float) effect.y - expandRadius,
                    new Color(156, 39, 176, (int) (150 * alpha)), // 紫色
                    (float) effect.x, (float) effect.y + expandRadius,
                    new Color(0, 230, 118, (int) (100 * alpha)) // 綠色
            );
            g2d.setPaint(aoeGradient);
            g2d.fillOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 外圈紫色能量邊界
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            g2d.setColor(new Color(186, 85, 211)); // 中紫色
            g2d.setStroke(new BasicStroke(4));
            g2d.drawOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 內圈能量環
            int innerRadius = (int) (expandRadius * 0.6f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
            g2d.setColor(new Color(0, 255, 127));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval((int) effect.x - innerRadius, (int) effect.y - innerRadius,
                    innerRadius * 2, innerRadius * 2);

            // 旋轉的魔法符文
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.7f));
            g2d.setColor(new Color(255, 255, 100));
            g2d.setStroke(new BasicStroke(2));
            for (int i = 0; i < 6; i++) {
                double angle = Math.toRadians(i * 60 + progress * 180);
                int runeR = (int) (expandRadius * 0.8);
                int rx = (int) (effect.x + Math.cos(angle) * runeR);
                int ry = (int) (effect.y + Math.sin(angle) * runeR);
                // 小三角形符文
                g2d.drawPolygon(
                        new int[] { rx, rx - 8, rx + 8 },
                        new int[] { ry - 10, ry + 6, ry + 6 }, 3);
            }

            // 閃電效果（從中心向外）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(Color.YELLOW);
            g2d.setStroke(new BasicStroke(3));
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(i * 45 + progress * 90);
                int[] xPoints = new int[5];
                int[] yPoints = new int[5];
                for (int j = 0; j < 5; j++) {
                    double r = expandRadius * (j + 1) / 5.0;
                    double offset = (j % 2 == 0) ? 0 : (Math.random() * 20 - 10);
                    xPoints[j] = (int) (effect.x + Math.cos(angle) * r + Math.cos(angle + Math.PI / 2) * offset);
                    yPoints[j] = (int) (effect.y + Math.sin(angle) * r + Math.sin(angle + Math.PI / 2) * offset);
                }
                g2d.drawPolyline(xPoints, yPoints, 5);
            }

            // 中心爆發
            if (progress < 0.3f) {
                float burstAlpha = (0.3f - progress) / 0.3f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, burstAlpha));
                g2d.setColor(new Color(200, 100, 255));
                int burstSize = (int) (80 * (1 - progress * 2));
                g2d.fillOval((int) effect.x - burstSize / 2, (int) effect.y - burstSize / 2, burstSize, burstSize);
            }

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        } else if (effect.type.equals("ultimate")) {
            // SDG 7: Clean Energy - "清潔能源風暴" - 350範圍
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int radius = 350;

            // 擴展的風暴圈
            int expandRadius = (int) (radius * Math.min(1.0f, progress * 1.5f));

            // 外圈能量填充 - 深紫色漸變
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.4f));
            GradientPaint stormGradient = new GradientPaint(
                    (float) effect.x - expandRadius, (float) effect.y,
                    new Color(75, 0, 130, (int) (200 * alpha)), // 靛藍
                    (float) effect.x + expandRadius, (float) effect.y,
                    new Color(238, 130, 238, (int) (150 * alpha)) // 紫羅蘭
            );
            g2d.setPaint(stormGradient);
            g2d.fillOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 多層旋轉漩渦
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            for (int layer = 0; layer < 4; layer++) {
                int layerRadius = expandRadius - layer * 30;
                if (layerRadius < 20)
                    continue;

                float hue = 0.75f + layer * 0.05f; // 紫色範圍
                g2d.setColor(Color.getHSBColor(hue, 0.8f, 1.0f));
                g2d.setStroke(new BasicStroke(4 - layer));
                g2d.drawArc((int) effect.x - layerRadius, (int) effect.y - layerRadius,
                        layerRadius * 2, layerRadius * 2,
                        (int) (progress * 360 * (layer % 2 == 0 ? 1 : -1) + layer * 30), 240);
            }

            // 能量射線（從中心旋轉向外）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setStroke(new BasicStroke(3));
            for (int i = 0; i < 12; i++) {
                double angle = Math.toRadians(i * 30 + progress * 180);
                g2d.setColor(new Color(200 + (int) (55 * Math.sin(i)), 100, 255));
                int x1 = (int) (effect.x + Math.cos(angle) * 30);
                int y1 = (int) (effect.y + Math.sin(angle) * 30);
                int x2 = (int) (effect.x + Math.cos(angle) * expandRadius);
                int y2 = (int) (effect.y + Math.sin(angle) * expandRadius);
                g2d.drawLine(x1, y1, x2, y2);
            }

            // 魔法粒子環繞
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            for (int i = 0; i < 20; i++) {
                double angle = Math.toRadians(i * 18 + progress * 360);
                double particleR = expandRadius * (0.5 + 0.4 * Math.sin(progress * Math.PI * 4 + i));
                int px = (int) (effect.x + Math.cos(angle) * particleR);
                int py = (int) (effect.y + Math.sin(angle) * particleR);

                g2d.setColor(new Color(255, 200, 255));
                g2d.fillOval(px - 6, py - 6, 12, 12);

                // 粒子拖尾
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));
                double trailAngle = angle - Math.toRadians(20);
                int tx = (int) (effect.x + Math.cos(trailAngle) * particleR);
                int ty = (int) (effect.y + Math.sin(trailAngle) * particleR);
                g2d.setColor(new Color(180, 100, 255));
                g2d.fillOval(tx - 4, ty - 4, 8, 8);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            }

            // 中心大爆發
            if (progress < 0.4f) {
                float burstAlpha = (0.4f - progress) / 0.4f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, burstAlpha * 0.8f));

                // 白色核心
                g2d.setColor(Color.WHITE);
                int coreSize = (int) (100 * (1 - progress));
                g2d.fillOval((int) effect.x - coreSize / 2, (int) effect.y - coreSize / 2, coreSize, coreSize);

                // 紫色光環
                g2d.setColor(new Color(200, 100, 255));
                g2d.setStroke(new BasicStroke(5));
                int ringSize = (int) (150 * (1 - progress * 0.5));
                g2d.drawOval((int) effect.x - ringSize / 2, (int) effect.y - ringSize / 2, ringSize, ringSize);
            }

            // 外圈邊界
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(255, 100, 255));
            g2d.setStroke(new BasicStroke(5));
            g2d.drawOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }
}
