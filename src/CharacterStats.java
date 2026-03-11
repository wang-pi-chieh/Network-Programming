
public class CharacterStats {

    // ==========================================
    // Warrior (戰士)
    // ==========================================
    public static class Warrior {
        public static final int MAX_HEALTH = 300;
        public static final int ATTACK_POWER = 40;
        public static final int MOVE_SPEED = 45;

        // Skills
        public static final double DASH_DISTANCE = 400; // Q
        public static final long SHIELD_DURATION = 5000; // E
        public static final int SHIELD_DAMAGE_REDUCTION_PERCENT = 50; // E
        public static final double SHIELD_REFLECT_PERCENT = 0.3; // E
        public static final int ULTIMATE_DAMAGE = 40; // R (2 * ATTACK_POWER)
    }

    // ==========================================
    // Archer (弓箭手)
    // ==========================================
    public static class Archer {
        public static final int MAX_HEALTH = 160;
        public static final int ATTACK_POWER = 30;
        public static final int MOVE_SPEED = 60;

        // Skills
        public static final double ROLL_DISTANCE = 800; // Q
        public static final long ROOT_DURATION = 3000; // E
        public static final int ULTIMATE_DAMAGE = 60; // R (1 * ATTACK_POWER)
    }

    // ==========================================
    // Mage (法師)
    // ==========================================
    public static class Mage {
        public static final int MAX_HEALTH = 140;
        public static final int ATTACK_POWER = 10;
        public static final int MOVE_SPEED = 50;

        // Skills
        public static final int SOLAR_BEAM_DAMAGE = 40; // Q
        public static final int BURST_DAMAGE = 40; // E
        public static final int ULTIMATE_DAMAGE = 75; // R (2.5 * ATTACK_POWER)
    }

    // ==========================================
    // Engineer (工程師)
    // ==========================================
    public static class Engineer {
        public static final int MAX_HEALTH = 200;
        public static final int ATTACK_POWER = 25;
        public static final int MOVE_SPEED = 55;

        // Skills
        public static final int MAX_TURRETS = 3; // Q
        public static final int TURRET_HEALTH = 120; // Q
        public static final int TURRET_DAMAGE = 5; // Q (Self damage per shot)
        public static final int TURRET_SHOT_DAMAGE = 15; // Q
        public static final int SOLAR_GUN_DAMAGE = 30; // E
        public static final long TURRET_BOOST_DURATION = 3000; // R
        public static final int TURRET_BOOSTED_DAMAGE = 30; // R
    }
}
