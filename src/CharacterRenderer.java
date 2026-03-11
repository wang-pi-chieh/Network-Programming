
import java.awt.Graphics2D;

public interface CharacterRenderer {
    void draw(Graphics2D g2d, GameClient.PlayerDisplay player, GameClient.AttackAnimation attackAnim);

    // 新增：繪製技能特效
    default void drawSkillEffect(Graphics2D g2d, GameClient.SkillEffect effect) {
        // 默認實現（如果子類沒有覆蓋）
    }
}
