
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

// 新增：補包
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.net.URL;

public class GameServer {
    // ==========================================
    // 1. 服務器常數與狀態 (Server Constants & State)
    // ==========================================
    private static final int PORT = 1236;
    private static final int BUFFER_SIZE = 16384; // 增加緩衝區大小以容納更多數據

    // Packet Types
    public static final int PACKET_LOGIN = 1;
    public static final int PACKET_ID_ASSIGN = 2;
    public static final int PACKET_INPUT = 3;
    public static final int PACKET_GAME_STATE = 4;

    private DatagramSocket serverSocket;
    // Key: "IP:Port", Value: ClientInfo
    private Map<String, ClientInfo> clients = new ConcurrentHashMap<>();
    private Map<Integer, PlayerData> players = new ConcurrentHashMap<>();
    private List<Projectile> projectiles = new CopyOnWriteArrayList<>();
    private List<Turret> turrets = new CopyOnWriteArrayList<>();

    // ==========================================
    // 補包相關欄位 (Health Pack Fields)
    // ==========================================
    static class HealthPack {
        int id;
        double x, y;
        int healAmount;
        int imageIndex; // 0~16，對應 17 張圖片
    }

    private final List<HealthPack> healthPacks = new ArrayList<>();
    private int nextHealthPackId = 1;
    private static final int INITIAL_HEALTHPACK_COUNT = 17;
    private static final double HEALTHPACK_RADIUS = 25.0;
    private final Random hpRandom = new Random();

    private int nextPlayerId = 1;
    private int nextProjectileId = 1;
    private int nextTurretId = 1;

    // ==========================================
    // 2. 主程式入口 (Main Entry Point)
    // ==========================================
    public static void main(String[] args) {
        new GameServer().start();
    }

    // ==========================================
    // 3. 服務器生命週期 (Server Lifecycle)
    // ==========================================
    public void start() {
        try {
            serverSocket = new DatagramSocket(PORT);
            System.out.println("遊戲服務器啟動在端口 " + PORT + " (UDP)");

            // 遊戲循環線程
            new Thread(this::gameLoop).start();

            // 生成初始補包
            spawnInitialHealthPacks();

            // 接收封包線程
            byte[] receiveBuffer = new byte[BUFFER_SIZE];
            while (true) {
                DatagramPacket packet = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                serverSocket.receive(packet);
                processPacket(packet);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void processPacket(DatagramPacket packet) {
        try {
            ByteArrayInputStream byteIn = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
            DataInputStream in = new DataInputStream(byteIn);

            int packetType = in.readInt();
            String clientKey = packet.getAddress().getHostAddress() + ":" + packet.getPort();

            switch (packetType) {
                case PACKET_LOGIN:
                    handleLogin(packet, in, clientKey);
                    break;
                case PACKET_INPUT:
                    handleInput(packet, in, clientKey);
                    break;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleLogin(DatagramPacket packet, DataInputStream in, String clientKey) throws IOException {
        String nickname = in.readUTF();
        String characterClass = in.readUTF();

        int playerId = nextPlayerId++;

        // 創建玩家數據
        PlayerData player = new PlayerData();
        player.id = playerId;
        player.nickname = nickname;
        player.characterClass = characterClass;
        player.x = Math.random() * GameMap.WIDTH;
        player.y = Math.random() * GameMap.HEIGHT;
        player.angle = 0;
        initPlayerStats(player);
        player.isAlive = true;
        player.score = 0;
        player.killStreak = 0;

        players.put(playerId, player);

        ClientInfo clientInfo = new ClientInfo(packet.getAddress(), packet.getPort(), playerId);
        clients.put(clientKey, clientInfo);

        System.out.println("玩家 " + playerId + " (" + nickname + ") 加入遊戲 [" + clientKey + "]");

        // 發送 ID 分配封包
        ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(byteOut);
        out.writeInt(PACKET_ID_ASSIGN);
        out.writeInt(playerId);
        sendPacket(byteOut.toByteArray(), packet.getAddress(), packet.getPort());
    }

    private void handleInput(DatagramPacket packet, DataInputStream in, String clientKey) throws IOException {
        ClientInfo client = clients.get(clientKey);
        if (client == null)
            return;

        client.lastSeen = System.currentTimeMillis();
        int playerId = in.readInt(); // 驗證 ID
        if (playerId != client.playerId)
            return;

        double moveX = in.readDouble();
        double moveY = in.readDouble();
        double mouseAngle = in.readDouble();
        boolean attack = in.readBoolean();
        boolean skillQ = in.readBoolean();
        boolean skillE = in.readBoolean();
        boolean skillR = in.readBoolean();

        PlayerData p = players.get(playerId);
        if (p != null && p.isAlive) {
            updatePlayerAction(p, moveX, moveY, mouseAngle, attack, skillQ, skillE, skillR);
        }
    }

    private void initPlayerStats(PlayerData player) {
        switch (player.characterClass) {
            case "warrior":
                player.maxHealth = CharacterStats.Warrior.MAX_HEALTH;
                player.currentHealth = CharacterStats.Warrior.MAX_HEALTH;
                player.attackPower = CharacterStats.Warrior.ATTACK_POWER;
                player.moveSpeed = CharacterStats.Warrior.MOVE_SPEED;
                break;
            case "archer":
                player.maxHealth = CharacterStats.Archer.MAX_HEALTH;
                player.currentHealth = CharacterStats.Archer.MAX_HEALTH;
                player.attackPower = CharacterStats.Archer.ATTACK_POWER;
                player.moveSpeed = CharacterStats.Archer.MOVE_SPEED;
                break;
            case "engineer":
                player.maxHealth = CharacterStats.Engineer.MAX_HEALTH;
                player.currentHealth = CharacterStats.Engineer.MAX_HEALTH;
                player.attackPower = CharacterStats.Engineer.ATTACK_POWER;
                player.moveSpeed = CharacterStats.Engineer.MOVE_SPEED;
                break;
            case "mage":
                player.maxHealth = CharacterStats.Mage.MAX_HEALTH;
                player.currentHealth = CharacterStats.Mage.MAX_HEALTH;
                player.attackPower = CharacterStats.Mage.ATTACK_POWER;
                player.moveSpeed = CharacterStats.Mage.MOVE_SPEED;
                break;
        }
    }

    private void updatePlayerAction(PlayerData p, double moveX, double moveY, double mouseAngle,
            boolean attack, boolean skillQ, boolean skillE, boolean skillR) {
        long currentTime = System.currentTimeMillis();

        // 檢查暈眩
        if (p.isStunned) {
            if (currentTime > p.stunEndTime) {
                p.isStunned = false;
            } else {
                return;
            }
        }

        // 檢查定身（只禁止移動，不要 return 整個 function）
        boolean rootedNow = false;
        if (p.isRooted) {
            if (currentTime > p.rootEndTime) {
                p.isRooted = false;
            } else {
                rootedNow = true; // ✔ 只標記
            }
        }

        // 檢查護盾
        if (p.isShielded) {
            if (currentTime > p.shieldEndTime) {
                p.isShielded = false;
            }
        }

        // 處理技能
        if (skillQ && currentTime >= p.skillQCooldown) {
            handleSkillQ(p);
            p.skillQCooldown = currentTime + 5000;
        }

        if (skillE && currentTime >= p.skillECooldown) {
            handleSkillE(p);
            p.skillECooldown = currentTime + 8000;
        }

        if (skillR && currentTime >= p.skillRCooldown) {
            handleSkillR(p);
            p.skillRCooldown = currentTime + 15000;
        }

        // 移動
        if (!rootedNow) {
            double speed = p.moveSpeed * 0.3;
            p.x += moveX * speed;
            p.y += moveY * speed;
        }
        p.angle = mouseAngle;

        // 邊界檢查
        p.x = Math.max(0, Math.min(GameMap.WIDTH, p.x));
        p.y = Math.max(0, Math.min(GameMap.HEIGHT, p.y));

        // 攻擊
        if (attack && currentTime - p.lastAttackTime > 500) {
            p.isAttacking = true;
            p.lastAttackTime = currentTime;
            checkAttack(p);
            new Thread(() -> {
                try {
                    Thread.sleep(300);
                    p.isAttacking = false;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            p.isAttacking = false;
        }
    }

    private void gameLoop() {
        while (true) {
            try {
                Thread.sleep(16);
                updateProjectiles();
                updateTurrets();
                checkClientTimeouts();
                checkHealthPackPickup();
                broadcastGameState();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void checkClientTimeouts() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, ClientInfo>> it = clients.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ClientInfo> entry = it.next();
            if (now - entry.getValue().lastSeen > 5000) { // 5秒超時
                System.out.println("玩家 " + entry.getValue().playerId + " 超時斷線");
                players.remove(entry.getValue().playerId);
                it.remove();
            }
        }
    }

    private void broadcastGameState() {
        try {
            ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(byteOut);

            out.writeInt(PACKET_GAME_STATE);

            synchronized (players) {
                out.writeInt(players.size());
                for (PlayerData player : players.values()) {
                    out.writeInt(player.id);
                    out.writeInt((int) player.x);
                    out.writeInt((int) player.y);
                    out.writeInt((int) player.angle);
                    out.writeInt(player.currentHealth);
                    out.writeInt(player.maxHealth);
                    out.writeInt(player.score);
                    out.writeInt(player.killStreak);
                    out.writeBoolean(player.isAlive);
                    out.writeBoolean(player.isAttacking);
                    out.writeUTF(player.nickname);
                    out.writeUTF(player.characterClass);
                    out.writeLong(player.skillQCooldown);
                    out.writeLong(player.skillECooldown);
                    out.writeLong(player.skillRCooldown);
                }
            }

            out.writeInt(projectiles.size());
            for (Projectile p : projectiles) {
                out.writeInt(p.id);
                out.writeUTF(p.type);
                out.writeDouble(p.x);
                out.writeDouble(p.y);
                out.writeDouble(p.angle);
            }

            out.writeInt(turrets.size());
            for (Turret t : turrets) {
                out.writeInt(t.id);
                out.writeDouble(t.x);
                out.writeDouble(t.y);
                out.writeDouble(t.angle);
                out.writeInt(t.ownerId);

                // ★ 新增血量傳送 ★
                out.writeInt(t.currentHealth);
                out.writeInt(t.maxHealth);

                // ★ 新增強化狀態傳送 ★
                out.writeBoolean(t.isBoosted);
            }

            // 4. 補包（新加）
            out.writeInt(healthPacks.size());
            for (HealthPack hp : healthPacks) {
                out.writeInt(hp.id);
                out.writeDouble(hp.x);
                out.writeDouble(hp.y);
                out.writeInt(hp.imageIndex);
            }

            byte[] data = byteOut.toByteArray();
            for (ClientInfo client : clients.values()) {
                sendPacket(data, client.address, client.port);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendPacket(byte[] data, InetAddress address, int port) {
        try {
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            serverSocket.send(packet);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // 6. 戰鬥與攻擊邏輯 (Combat & Attack Logic)
    // ==========================================
    private void checkAttack(PlayerData attacker) {
        synchronized (players) {
            if (attacker.characterClass.equals("archer") || attacker.characterClass.equals("mage")) {
                Projectile p = new Projectile();
                p.id = nextProjectileId++;
                p.ownerId = attacker.id;
                p.x = attacker.x;
                p.y = attacker.y;
                p.angle = attacker.angle;
                p.speed = 15;
                p.damage = attacker.attackPower;
                p.distanceTraveled = 0;

                if (attacker.characterClass.equals("archer")) {
                    p.type = "arrow";
                    p.maxDistance = 600;
                } else {
                    p.type = "magic_ball";
                    p.maxDistance = 500;
                }

                projectiles.add(p);
                return;
            }

            for (PlayerData target : players.values()) {
                if (target.id != attacker.id && target.isAlive) {
                    double distance = Math.sqrt(
                            Math.pow(attacker.x - target.x, 2) +
                                    Math.pow(attacker.y - target.y, 2));

                    if (distance < 100) {
                        int damage = attacker.attackPower;
                        // 戰士普通攻擊削弱 (已在數值調整中完成，此處為邏輯)

                        // 檢查護盾 (Peace Shield)
                        if (target.isShielded) {
                            damage /= 2; // 減傷 50%
                            // 反彈傷害
                            attacker.currentHealth -= (attacker.attackPower * 0.3);
                        }

                        target.currentHealth -= damage;
                        if (target.currentHealth <= 0) {
                            handleKill(attacker, target);
                        }
                    }
                }
            }

            // ====== 新增：近戰也能攻擊砲台 ======
            for (Turret turret : turrets) {
                // 跳過自己的砲台（不能攻擊自己建立的砲台）
                if (turret.ownerId == attacker.id) {
                    continue;
                }

                double dst = Math.sqrt(Math.pow(attacker.x - turret.x, 2) +
                        Math.pow(attacker.y - turret.y, 2));

                if (dst < 100) { // 建議與玩家攻擊距離一致
                    turret.currentHealth -= attacker.attackPower;

                    if (turret.currentHealth <= 0) {
                        turrets.remove(turret);
                    }
                }
            }
        }
    }

    private void handleKill(PlayerData attacker, PlayerData target) {
        target.isAlive = false;
        target.currentHealth = 0;
        attacker.score++;
        attacker.killStreak++;

        new Thread(() -> {
            try {
                Thread.sleep(3000);
                target.isAlive = true;
                target.currentHealth = target.maxHealth;
                target.x = Math.random() * GameMap.WIDTH;
                target.y = Math.random() * GameMap.HEIGHT;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
        System.out.println(attacker.nickname + " 擊殺了 " + target.nickname);
    }

    // ==========================================
    // 7. 技能處理邏輯 (Skill Handling Logic)
    // ==========================================
    private void handleSkillQ(PlayerData player) {
        synchronized (players) {
            switch (player.characterClass) {
                case "warrior":
                    // Q: 衝刺 (Dash)
                    double dashDistance = CharacterStats.Warrior.DASH_DISTANCE;
                    double dx = Math.cos(Math.toRadians(player.angle)) * dashDistance;
                    double dy = Math.sin(Math.toRadians(player.angle)) * dashDistance;
                    player.x = Math.max(0, Math.min(GameMap.WIDTH, player.x + dx));
                    player.y = Math.max(0, Math.min(GameMap.HEIGHT, player.y + dy));
                    break;
                case "archer":
                    // Q: 翻滾 (Long Roll) - 兩倍距離
                    double rollDist = CharacterStats.Archer.ROLL_DISTANCE;
                    double rdx = Math.cos(Math.toRadians(player.angle)) * rollDist;
                    double rdy = Math.sin(Math.toRadians(player.angle)) * rollDist;
                    player.x = Math.max(0, Math.min(GameMap.WIDTH, player.x + rdx));
                    player.y = Math.max(0, Math.min(GameMap.HEIGHT, player.y + rdy));
                    break;
                case "engineer":
                    // 限制同一個玩家最多 3 台砲台，若超過則移除最舊的
                    int myTurretCount = 0;
                    Turret oldestTurret = null;
                    for (Turret t : turrets) {
                        if (t.ownerId == player.id) {
                            if (oldestTurret == null)
                                oldestTurret = t;
                            myTurretCount++;
                        }
                    }

                    if (myTurretCount >= CharacterStats.Engineer.MAX_TURRETS && oldestTurret != null) {
                        turrets.remove(oldestTurret);
                    }
                    Turret t = new Turret();
                    t.id = nextTurretId++;
                    t.ownerId = player.id;
                    t.x = player.x;
                    t.y = player.y;
                    t.angle = player.angle;
                    t.lastAttackTime = System.currentTimeMillis();
                    t.currentHealth = CharacterStats.Engineer.TURRET_HEALTH;
                    t.maxHealth = CharacterStats.Engineer.TURRET_HEALTH;

                    turrets.add(t);
                    break;
                case "mage":
                    // Q: 太陽能光束 (Solar Beam)
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            // 簡單的線段碰撞檢測 (或是前方矩形)
                            double angleRad = Math.toRadians(player.angle);
                            double beamLen = 600;
                            // 這裡簡化為距離檢測 + 角度檢測
                            double dist = Math
                                    .sqrt(Math.pow(player.x - target.x, 2) + Math.pow(player.y - target.y, 2));
                            if (dist < beamLen) {
                                double angleToTarget = Math
                                        .toDegrees(Math.atan2(target.y - player.y, target.x - player.x));
                                double diff = Math.abs(angleToTarget - player.angle);
                                if (diff > 180)
                                    diff = 360 - diff;
                                if (diff < 15) { // 30度扇形/光束
                                    target.currentHealth -= CharacterStats.Mage.SOLAR_BEAM_DAMAGE;
                                    if (target.currentHealth <= 0)
                                        handleKill(player, target);
                                }
                            }
                        }
                    }
                    break;
            }
        }
    }

    private void handleSkillE(PlayerData player) {
        synchronized (players) {
            switch (player.characterClass) {
                case "warrior":
                    // E: 和平護盾 (Peace Shield)
                    player.isShielded = true;
                    player.shieldEndTime = System.currentTimeMillis() + CharacterStats.Warrior.SHIELD_DURATION; // 3秒護盾
                    break;
                case "archer":
                    // E: 定身 (Root)
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            double distance = Math.sqrt(
                                    Math.pow(player.x - target.x, 2) +
                                            Math.pow(player.y - target.y, 2));
                            if (distance < 400) {
                                target.isRooted = true;
                                target.rootEndTime = System.currentTimeMillis() + CharacterStats.Archer.ROOT_DURATION; // 2秒定身
                            }
                        }
                    }
                    break;
                case "engineer":
                    // E: 太陽能炮台/槍 (Solar Gun) - 這裡實作為範圍傷害+擊退
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            double distance = Math.sqrt(
                                    Math.pow(player.x - target.x, 2) +
                                            Math.pow(player.y - target.y, 2));
                            if (distance < 300) {
                                target.currentHealth -= CharacterStats.Engineer.SOLAR_GUN_DAMAGE;
                                // 擊退
                                double angle = Math.atan2(target.y - player.y, target.x - player.x);
                                target.x += Math.cos(angle) * 100;
                                target.y += Math.sin(angle) * 100;
                                if (target.currentHealth <= 0)
                                    handleKill(player, target);
                            }
                        }
                    }
                    break;
                case "mage":
                    // E: 可再生能源爆發 (Renewable Burst) - AOE
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            double distance = Math.sqrt(
                                    Math.pow(player.x - target.x, 2) +
                                            Math.pow(player.y - target.y, 2));
                            if (distance < 350) {
                                target.currentHealth -= CharacterStats.Mage.BURST_DAMAGE;
                                if (target.currentHealth <= 0)
                                    handleKill(player, target);
                            }
                        }
                    }
                    break;
            }
        }
    }

    private void handleSkillR(PlayerData player) {
        synchronized (players) {
            switch (player.characterClass) {
                case "warrior":
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            double distance = Math.sqrt(
                                    Math.pow(player.x - target.x, 2) +
                                            Math.pow(player.y - target.y, 2));
                            if (distance < 250) {
                                target.currentHealth -= CharacterStats.Warrior.ULTIMATE_DAMAGE;
                                if (target.currentHealth <= 0)
                                    handleKill(player, target);
                            }
                        }
                    }
                    break;
                case "archer":
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            double distance = Math.sqrt(
                                    Math.pow(player.x - target.x, 2) +
                                            Math.pow(player.y - target.y, 2));
                            if (distance < 400) {
                                target.currentHealth -= CharacterStats.Archer.ULTIMATE_DAMAGE;
                                if (target.currentHealth <= 0)
                                    handleKill(player, target);
                            }
                        }
                    }
                    break;
                case "engineer":
                    // R: 電網過載 - 強化所有自己的砲台 3 秒
                    long boostEnd = System.currentTimeMillis() + CharacterStats.Engineer.TURRET_BOOST_DURATION; // 3秒強化
                    for (Turret t : turrets) {
                        if (t.ownerId == player.id) {
                            t.isBoosted = true;
                            t.boostEndTime = boostEnd;
                        }
                    }
                    break;
                case "mage":
                    for (PlayerData target : players.values()) {
                        if (target.id != player.id && target.isAlive) {
                            double distance = Math.sqrt(
                                    Math.pow(player.x - target.x, 2) +
                                            Math.pow(player.y - target.y, 2));
                            if (distance < 350) {
                                target.currentHealth -= CharacterStats.Mage.ULTIMATE_DAMAGE;
                                if (target.currentHealth <= 0)
                                    handleKill(player, target);
                            }
                        }
                    }
                    break;
            }
        }
    }

    // ==========================================
    // 8. 數據結構 (Data Structures)
    // ==========================================
    static class ClientInfo {
        InetAddress address;
        int port;
        int playerId;
        long lastSeen;

        public ClientInfo(InetAddress address, int port, int playerId) {
            this.address = address;
            this.port = port;
            this.playerId = playerId;
            this.lastSeen = System.currentTimeMillis();
        }
    }

    static class PlayerData {
        int id;
        String nickname;
        String characterClass;
        double x, y;
        double angle;
        int maxHealth;
        int currentHealth;
        int attackPower;
        double moveSpeed;
        int score;
        int killStreak;
        boolean isAlive;
        long skillQCooldown = 0;
        long skillECooldown = 0;
        long skillRCooldown = 0;
        boolean isAttacking = false;
        long lastAttackTime = 0;
        boolean isStunned = false;
        long stunEndTime = 0;
        boolean isShielded = false;
        long shieldEndTime = 0;
        boolean isRooted = false;
        long rootEndTime = 0;
    }

    // ==========================================
    // 9. 投射物更新 (Projectile Update)
    // ==========================================
    private void updateProjectiles() {
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();

            double dx = Math.cos(Math.toRadians(p.angle)) * p.speed;
            double dy = Math.sin(Math.toRadians(p.angle)) * p.speed;
            p.x += dx;
            p.y += dy;
            p.distanceTraveled += p.speed;

            if (p.distanceTraveled > p.maxDistance ||
                    p.x < 0 || p.x > GameMap.WIDTH || p.y < 0 || p.y > GameMap.HEIGHT) {
                projectiles.remove(p);
                continue;
            }

            // ====== 原本：投射物打玩家 ======
            boolean hit = false;
            for (PlayerData target : players.values()) {
                if (target.id != p.ownerId && target.isAlive) {
                    double distance = Math.sqrt(
                            Math.pow(p.x - target.x, 2) +
                                    Math.pow(p.y - target.y, 2));

                    if (distance < 30) {
                        target.currentHealth -= p.damage;
                        hit = true;

                        if (target.currentHealth <= 0) {
                            PlayerData attacker = players.get(p.ownerId);
                            if (attacker != null) {
                                handleKill(attacker, target);
                            }
                        }
                        break;
                    }
                }
            }

            // ====== ★ 新增：投射物攻擊砲塔 ======
            for (Turret turret : turrets) {
                // 跳過同一個擁有者的砲台（避免砲台攻擊自己的砲台）
                if (turret.ownerId == p.ownerId) {
                    continue;
                }

                double distance = Math.sqrt(
                        Math.pow(p.x - turret.x, 2) +
                                Math.pow(p.y - turret.y, 2));

                if (distance < 30) {
                    turret.currentHealth -= p.damage;
                    hit = true;

                    if (turret.currentHealth <= 0) {
                        turrets.remove(turret);
                    }
                    break;
                }
            }

            // ====== 有撞到目標（玩家或砲台） → 刪除投射物 ======
            if (hit) {
                projectiles.remove(p);
            }
        }
    }

    private void updateTurrets() {
        turrets.removeIf(t -> t.currentHealth <= 0);
        long now = System.currentTimeMillis();
        for (Turret t : turrets) {
            // 檢查強化狀態是否過期
            if (t.isBoosted && now > t.boostEndTime) {
                t.isBoosted = false;
            }

            // 強化時攻擊間隔縮短為 0.5 秒，否則 1 秒
            long attackInterval = t.isBoosted ? 500 : 1000;

            if (now - t.lastAttackTime > attackInterval) {
                // 尋找最近敵人
                PlayerData target = null;
                double minDst = t.isBoosted ? 500 : 400; // 強化時射程增加

                for (PlayerData p : players.values()) {
                    if (p.id != t.ownerId && p.isAlive) {
                        double dst = Math.sqrt(Math.pow(t.x - p.x, 2) + Math.pow(t.y - p.y, 2));
                        if (dst < minDst) {
                            minDst = dst;
                            target = p;
                        }
                    }
                }

                if (target != null) {
                    t.lastAttackTime = now;
                    t.angle = Math.toDegrees(Math.atan2(target.y - t.y, target.x - t.x));

                    // 砲台每次攻擊消耗血量（強化時不消耗）
                    if (!t.isBoosted) {
                        t.currentHealth -= CharacterStats.Engineer.TURRET_DAMAGE;
                    }

                    // 如果砲台血量耗盡，不發射並移除
                    if (t.currentHealth <= 0) {
                        continue;
                    }

                    Projectile p = new Projectile();
                    p.id = nextProjectileId++;
                    p.ownerId = t.ownerId;
                    p.x = t.x;
                    p.y = t.y;
                    p.angle = t.angle;
                    p.speed = t.isBoosted ? 15 : 10; // 強化時子彈更快
                    p.damage = t.isBoosted ? CharacterStats.Engineer.TURRET_BOOSTED_DAMAGE
                            : CharacterStats.Engineer.TURRET_SHOT_DAMAGE; // 強化時傷害翻倍
                    p.distanceTraveled = 0;
                    p.maxDistance = t.isBoosted ? 500 : 400;
                    p.type = t.isBoosted ? "turret_shot_boosted" : "turret_shot";
                    projectiles.add(p);
                }
            }
        }
    }

    // ==========================================
    // 補包邏輯 (Health Pack Logic)
    // ==========================================
    private void spawnInitialHealthPacks() {
        for (int i = 0; i < INITIAL_HEALTHPACK_COUNT; i++) {
            spawnOneHealthPack();
        }
    }

    private void checkHealthPackPickup() {
        List<HealthPack> picked = new ArrayList<>();
        synchronized (players) {
            for (PlayerData player : players.values()) {
                if (!player.isAlive)
                    continue;

                for (HealthPack hp : healthPacks) {
                    double dx = player.x - hp.x;
                    double dy = player.y - hp.y;
                    double distSq = dx * dx + dy * dy;

                    if (distSq <= HEALTHPACK_RADIUS * HEALTHPACK_RADIUS) {
                        int oldHp = player.currentHealth;
                        if (oldHp < player.maxHealth) {
                            player.currentHealth = Math.min(
                                    player.maxHealth,
                                    player.currentHealth + hp.healAmount);
                        }
                        if (!picked.contains(hp)) {
                            picked.add(hp);
                        }
                    }
                }
            }
        }

        if (!picked.isEmpty()) {
            healthPacks.removeAll(picked);
            for (int i = 0; i < picked.size(); i++) {
                spawnOneHealthPack();
            }
        }
    }

    private void spawnOneHealthPack() {
        HealthPack hp = new HealthPack();
        hp.id = nextHealthPackId++;
        hp.x = 100 + hpRandom.nextDouble() * (GameMap.WIDTH - 200);
        hp.y = 100 + hpRandom.nextDouble() * (GameMap.HEIGHT - 200);
        hp.healAmount = 40;
        hp.imageIndex = hpRandom.nextInt(17);
        healthPacks.add(hp);
    }
}

class Projectile {
    int id;
    int ownerId;
    String type;
    double x, y;
    double angle;
    double speed;
    int damage;
    double distanceTraveled;
    double maxDistance;
}

class Turret {
    int id;
    int ownerId;
    double x, y;
    double angle;
    long lastAttackTime;

    // ★★★ 新增血量 ★★★
    int currentHealth = 120;
    int maxHealth = 120;

    // ★★★ 新增強化狀態 ★★★
    boolean isBoosted = false;
    long boostEndTime = 0;
}
