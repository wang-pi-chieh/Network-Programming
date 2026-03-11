
import java.awt.*;
import java.awt.geom.AffineTransform;

public class EngineerRenderer implements CharacterRenderer {

    public static final int MAX_HEALTH = CharacterStats.Engineer.MAX_HEALTH;
    public static final int ATTACK_POWER = CharacterStats.Engineer.ATTACK_POWER;
    public static final int MOVE_SPEED = CharacterStats.Engineer.MOVE_SPEED;

    @Override
    public void draw(Graphics2D g2d, GameClient.PlayerDisplay player, GameClient.AttackAnimation attackAnim) {

        // ========= 工程師配件：背包 + 護目鏡 =========
        g2d.setColor(new Color(0x795548));
        g2d.fillRect(-12, -12, 24, 24);
        g2d.setColor(new Color(0x8D6E63));
        g2d.drawRect(-12, -12, 24, 24);

        g2d.setColor(new Color(0x4CAF50));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawArc(-6, -6, 12, 12, 0, 270);
        g2d.fillPolygon(new int[] { 0, 6, 0 }, new int[] { -8, -2, 4 }, 3);

        g2d.setColor(new Color(0x212121));
        g2d.fillRect(-9, -19, 18, 4);
        g2d.setColor(new Color(0x00BCD4));
        g2d.fillOval(-7, -20, 6, 6);
        g2d.fillOval(1, -20, 6, 6);

        // ========= 計算揮擊動畫 =========
        float attackProgress = 0;
        double swingAngle = 0;

        if (attackAnim != null && !attackAnim.isExpired()) {
            attackProgress = attackAnim.getProgress();

            if (attackProgress < 0.5f)
                swingAngle = attackProgress * 2 * 70; // 0 → 70°
            else
                swingAngle = (1.0f - attackProgress) * 2 * 70; // 70° → 0°
        }

        // ========= 繪製武器（會左右揮動） =========
        AffineTransform old = g2d.getTransform();

        g2d.translate(12, 0); // 移到手部
        g2d.rotate(Math.toRadians(swingAngle));

        // 武器本體
        g2d.setColor(new Color(180, 180, 180));
        g2d.fillRect(0, -4, 22, 8);

        g2d.setColor(new Color(0xFF5722));
        g2d.fillOval(18, -6, 10, 12);

        g2d.setColor(Color.YELLOW);
        g2d.fillOval(21, -3, 4, 6);

        // ========= 跟著武器尖端的光弧 =========
        if (attackAnim != null && !attackAnim.isExpired()) {

            float alpha = 0.6f * (1.0f - attackProgress);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            g2d.setColor(new Color(255, 140, 0));
            g2d.setStroke(new BasicStroke(3));

            int weaponTipX = 22; // 武器尖端位置
            int arcSize = 60;

            g2d.drawArc(
                    weaponTipX - arcSize / 2,
                    -arcSize / 2,
                    arcSize,
                    arcSize,
                    -20,
                    (int) swingAngle + 50);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

        g2d.setTransform(old);
    }

    // ========= 技能特效（保留你的原始版本） =========
    @Override
    public void drawSkillEffect(Graphics2D g2d, GameClient.SkillEffect effect) {

        if (effect.type.equals("dash")) {

            float progress = effect.getProgress();
            float alpha = 1.0f - progress;

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(33, 150, 243));
            g2d.drawRect((int) effect.x - 15, (int) effect.y - 15, 30, 30);

            g2d.setColor(Color.YELLOW);
            for (int i = 0; i < 5; i++) {
                g2d.drawLine((int) effect.x, (int) effect.y,
                        (int) effect.x + (int) (Math.random() * 20 - 10),
                        (int) effect.y + (int) (Math.random() * 20 - 10));
            }

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        } else if (effect.type.equals("e_skill")) {
            // SDG 9: Industry & Innovation - "太陽能炮" (Solar Cannon)
            // 範圍光束傷害 + 擊退
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int radius = 300; // 與伺服器端範圍一致

            // 擴展的能量圈
            int expandRadius = (int) (radius * Math.min(1.0f, progress * 2.0f));

            // 外圈能量波（橙黃色）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));
            GradientPaint gradient = new GradientPaint(
                    (float) effect.x, (float) effect.y - expandRadius,
                    new Color(255, 200, 0, (int) (150 * alpha)),
                    (float) effect.x, (float) effect.y + expandRadius,
                    new Color(255, 100, 0, (int) (100 * alpha)));
            g2d.setPaint(gradient);
            g2d.fillOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 外圈邊緣 - 橙色能量邊界
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            g2d.setColor(new Color(255, 140, 0));
            g2d.setStroke(new BasicStroke(4));
            g2d.drawOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 內圈能量環
            int innerRadius = (int) (expandRadius * 0.6f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
            g2d.setColor(new Color(255, 200, 50));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval((int) effect.x - innerRadius, (int) effect.y - innerRadius,
                    innerRadius * 2, innerRadius * 2);

            // 放射狀光束
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.7f));
            g2d.setStroke(new BasicStroke(3));
            for (int i = 0; i < 16; i++) {
                double angle = Math.toRadians(i * 22.5 + progress * 90);

                // 漸變光束顏色
                float hue = 0.08f + (i % 4) * 0.02f; // 橙黃色範圍
                g2d.setColor(Color.getHSBColor(hue, 1.0f, 1.0f));

                int startR = 20;
                int endR = expandRadius;
                int x1 = (int) (effect.x + Math.cos(angle) * startR);
                int y1 = (int) (effect.y + Math.sin(angle) * startR);
                int x2 = (int) (effect.x + Math.cos(angle) * endR);
                int y2 = (int) (effect.y + Math.sin(angle) * endR);
                g2d.drawLine(x1, y1, x2, y2);
            }

            // 能量粒子效果
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            for (int i = 0; i < 12; i++) {
                double particleAngle = Math.toRadians(i * 30 + progress * 180);
                int particleDist = (int) (expandRadius * (0.4 + 0.4 * Math.sin(progress * Math.PI * 3 + i)));
                int px = (int) (effect.x + Math.cos(particleAngle) * particleDist);
                int py = (int) (effect.y + Math.sin(particleAngle) * particleDist);

                g2d.setColor(new Color(255, 255, 100));
                g2d.fillOval(px - 4, py - 4, 8, 8);

                // 粒子光暈
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));
                g2d.setColor(new Color(255, 200, 0));
                g2d.fillOval(px - 8, py - 8, 16, 16);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            }

            // 中心爆發閃光
            if (progress < 0.3f) {
                float burstAlpha = (0.3f - progress) / 0.3f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, burstAlpha * 0.8f));
                g2d.setColor(Color.WHITE);
                int burstSize = (int) (100 * (1 - progress * 2));
                g2d.fillOval((int) effect.x - burstSize / 2, (int) effect.y - burstSize / 2, burstSize, burstSize);

                // 閃光射線
                g2d.setStroke(new BasicStroke(4));
                for (int i = 0; i < 8; i++) {
                    double rayAngle = Math.toRadians(i * 45);
                    int rayLen = (int) (burstSize * 1.5);
                    g2d.drawLine((int) effect.x, (int) effect.y,
                            (int) (effect.x + Math.cos(rayAngle) * rayLen),
                            (int) (effect.y + Math.sin(rayAngle) * rayLen));
                }
            }

            // 太陽能符號（中心）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(new Color(255, 200, 0));
            g2d.fillOval((int) effect.x - 15, (int) effect.y - 15, 30, 30);
            g2d.setColor(new Color(255, 150, 0));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval((int) effect.x - 15, (int) effect.y - 15, 30, 30);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        } else if (effect.type.equals("ultimate")) {

            float progress = effect.getProgress();
            float alpha = 1.0f - progress;

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(0, 255, 255));
            g2d.setStroke(new BasicStroke(2));

            int size = 100;
            int cx = (int) effect.x;
            int cy = (int) effect.y;

            g2d.drawRect(cx - size, cy - size, size * 2, size * 2);
            g2d.drawLine(cx - size, cy, cx + size, cy);
            g2d.drawLine(cx, cy - size, cx, cy + size);

            g2d.setColor(Color.WHITE);
            g2d.fillOval(cx - 10, cy - 10, 20, 20);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
    }
}
