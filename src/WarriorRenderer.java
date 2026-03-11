
import java.awt.*;
import java.awt.geom.*;

public class WarriorRenderer implements CharacterRenderer {
    // ==========================================
    // 1. 角色數值設定 (Character Stats)
    // ==========================================
    public static final int MAX_HEALTH = CharacterStats.Warrior.MAX_HEALTH;
    public static final int ATTACK_POWER = CharacterStats.Warrior.ATTACK_POWER;
    public static final int MOVE_SPEED = CharacterStats.Warrior.MOVE_SPEED;

    // ==========================================
    // 2. 繪製角色 (Draw Character)
    // ==========================================
    @Override
    public void draw(Graphics2D g2d, GameClient.PlayerDisplay player, GameClient.AttackAnimation attackAnim) {
        // 頭盔
        g2d.setColor(new Color(0xFFAA00)); // 金色
        g2d.fillRoundRect(-10, -24, 20, 6, 5, 5);
        g2d.setColor(new Color(0xCC8800));
        g2d.drawRoundRect(-10, -24, 20, 6, 5, 5);

        // 計算攻擊動畫角度
        float attackProgress = 0;
        double weaponAngle = 0;
        if (attackAnim != null && !attackAnim.isExpired()) {
            attackProgress = attackAnim.getProgress();
            // 揮舞動畫：從 0 度到 120 度再回到 0 度
            if (attackProgress < 0.5f) {
                weaponAngle = attackProgress * 2 * 120; // 0 到 120 度
            } else {
                weaponAngle = (1.0f - attackProgress) * 2 * 120; // 120 到 0 度
            }
        }

        // 戰士 - 和平衛士 (Peacekeeper)
        // 盾牌 (和平之盾)
        g2d.rotate(Math.toRadians(weaponAngle));

        // 盾牌主體
        g2d.setColor(new Color(0x1565C0)); // 深藍色
        g2d.fillRoundRect(15, -15, 20, 30, 5, 5);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(15, -15, 20, 30, 5, 5);

        // 和平鴿圖案 (簡化)
        g2d.setColor(Color.WHITE);
        Path2D dove = new Path2D.Double();
        dove.moveTo(25, 0);
        dove.curveTo(25, -5, 30, -10, 35, -5); // 翅膀
        dove.curveTo(35, 5, 25, 10, 25, 0); // 身體
        g2d.fill(dove);

        // 劍 (正義之劍) - 只有攻擊時明顯
        if (attackAnim != null && !attackAnim.isExpired()) {
            g2d.setColor(new Color(0xB0BEC5)); // 銀色
            g2d.fillRect(35, -2, 25, 4);
            g2d.setColor(new Color(0x455A64)); // 劍柄
            g2d.fillRect(30, -2, 5, 4);
        }

        g2d.rotate(Math.toRadians(-weaponAngle));

        // 攻擊特效
        if (attackAnim != null && !attackAnim.isExpired()) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            g2d.setColor(new Color(255, 50, 50));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawArc(-20, -20, 70, 70, -30, -((int) weaponAngle + 30));
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }

    // ==========================================
    // 3. 繪製技能特效 (Draw Skill Effects)
    // ==========================================
    @Override
    public void drawSkillEffect(Graphics2D g2d, GameClient.SkillEffect effect) {
        if (effect.type.equals("dash")) {
            // SDG 15: Life on Land - "Forest Rush" (森林突進)
            // 綠色殘影與落葉效果
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(34, 139, 34)); // Forest Green
            g2d.setStroke(new BasicStroke(3));

            // 畫出藤蔓般的線條
            for (int i = 0; i < 5; i++) {
                int yOffset = (i - 2) * 10;
                g2d.drawArc((int) effect.x - 40, (int) effect.y + yOffset, 60, 20, 0, 180);
            }

            // 飄落的葉子
            g2d.setColor(new Color(50, 205, 50)); // Lime Green
            for (int i = 0; i < 3; i++) {
                g2d.fillOval((int) effect.x - 30 + i * 20, (int) effect.y - 10 + (int) (progress * 20), 6, 10);
            }
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        } else if (effect.type.equals("e_skill")) { // 這裡對應 E 技能 (Peace Shield)
            // SDG 16: Peace, Justice - "Peace Shield" (和平護盾)
            // 藍色光盾
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // 護盾光環
            g2d.setColor(new Color(0, 191, 255, 100)); // 半透明藍
            g2d.fillOval((int) effect.x - 30, (int) effect.y - 30, 60, 60);
            g2d.setColor(new Color(0, 191, 255));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval((int) effect.x - 30, (int) effect.y - 30, 60, 60);

            // 和平符號 (簡化)
            g2d.drawLine((int) effect.x, (int) effect.y - 20, (int) effect.x, (int) effect.y + 20);
            g2d.drawLine((int) effect.x, (int) effect.y, (int) effect.x - 15, (int) effect.y + 15);
            g2d.drawLine((int) effect.x, (int) effect.y, (int) effect.x + 15, (int) effect.y + 15);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        } else if (effect.type.equals("ultimate")) {
            // SDG 16: Peace & Justice - "正義裁決" (Justice Verdict)
            // 範圍爆炸圓圈特效
            float progress = effect.getProgress();
            float alpha = 1.0f - progress;
            int radius = 250; // 與伺服器端範圍一致

            // 擴展的衝擊波圓圈
            int expandRadius = (int) (radius * Math.min(1.0f, progress * 2));

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));

            // 內部填充 - 金色正義光芒
            GradientPaint gradient = new GradientPaint(
                    (float) effect.x, (float) effect.y - expandRadius,
                    new Color(255, 215, 0, (int) (150 * alpha)), // 金色
                    (float) effect.x, (float) effect.y + expandRadius,
                    new Color(255, 69, 0, (int) (100 * alpha)) // 橙紅色
            );
            g2d.setPaint(gradient);
            g2d.fillOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 外圈邊緣 - 白色衝擊波
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(4 + (1 - progress) * 6));
            g2d.drawOval((int) effect.x - expandRadius, (int) effect.y - expandRadius,
                    expandRadius * 2, expandRadius * 2);

            // 第二層衝擊波
            int innerRadius = (int) (expandRadius * 0.7f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
            g2d.setColor(new Color(255, 200, 50));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval((int) effect.x - innerRadius, (int) effect.y - innerRadius,
                    innerRadius * 2, innerRadius * 2);

            // 爆炸放射線
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(new Color(255, 150, 0));
            g2d.setStroke(new BasicStroke(2));
            for (int i = 0; i < 12; i++) {
                double angle = Math.toRadians(i * 30 + progress * 60);
                int startR = (int) (expandRadius * 0.3f);
                int endR = expandRadius;
                int x1 = (int) (effect.x + Math.cos(angle) * startR);
                int y1 = (int) (effect.y + Math.sin(angle) * startR);
                int x2 = (int) (effect.x + Math.cos(angle) * endR);
                int y2 = (int) (effect.y + Math.sin(angle) * endR);
                g2d.drawLine(x1, y1, x2, y2);
            }

            // 中心爆炸閃光
            if (progress < 0.3f) {
                float flashAlpha = (0.3f - progress) / 0.3f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
                g2d.setColor(Color.WHITE);
                int flashSize = (int) (80 * (1 - progress));
                g2d.fillOval((int) effect.x - flashSize / 2, (int) effect.y - flashSize / 2,
                        flashSize, flashSize);
            }

            // 正義符號（劍形）
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.7f));
            g2d.setColor(new Color(255, 255, 200));
            g2d.setStroke(new BasicStroke(3));
            // 劍身
            g2d.drawLine((int) effect.x, (int) effect.y - 40, (int) effect.x, (int) effect.y + 40);
            // 劍柄
            g2d.drawLine((int) effect.x - 20, (int) effect.y + 10, (int) effect.x + 20, (int) effect.y + 10);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }
}
