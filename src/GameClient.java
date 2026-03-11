
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.net.*;
import java.util.*;
// 新增：補包
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.net.URL;

public class GameClient extends Frame implements Runnable, KeyListener {
    // ==========================================
    // 1. 連線設定 (Connection Settings)
    // ==========================================
    private String serverAddress = "localhost";
    private static final int DEFAULT_PORT = 1236;
    private int serverPort = DEFAULT_PORT;
    private static final int CLIENT_WIDTH = 1200;
    private static final int CLIENT_HEIGHT = 800;
    private static final int BUFFER_SIZE = 16384;

    // Packet Types
    public static final int PACKET_LOGIN = 1;
    public static final int PACKET_ID_ASSIGN = 2;
    public static final int PACKET_INPUT = 3;
    public static final int PACKET_GAME_STATE = 4;

    // ==========================================
    // 2. 網路變數 (Network Variables)
    // ==========================================
    private DatagramSocket socket;
    private InetAddress serverIP;
    private int myPlayerId;
    private int mouseX = 0;
    private int mouseY = 0;

    // ==========================================
    // 3. 遊戲狀態 (Game State)
    // ==========================================
    private Map<Integer, PlayerDisplay> players = new HashMap<>();
    private java.util.List<ProjectileDisplay> projectiles = new ArrayList<>();
    private java.util.List<TurretDisplay> turrets = new ArrayList<>();
    private PlayerDisplay myPlayer = null;
    private Image bufferImage; // 雙緩衝繪圖 (Double Buffering)
    private java.util.List<Particle> particles = new ArrayList<>();
    private java.util.List<HealthPackDisplay> healthPacks = new ArrayList<>(); // 新增：補包顯示列表
    private Image[] healthPackImages = new Image[17];

    // ==========================================
    // 4. 輸入狀態 (Input State)
    // ==========================================
    private boolean keyW = false, keyS = false, keyA = false, keyD = false;
    private boolean keySpace = false;
    private boolean mouseAttack = false;
    private boolean keyQ = false, keyE = false, keyR = false;

    // ==========================================
    // 5. 攝影機控制 (Camera Control)
    // ==========================================
    private double viewOffsetX = 0, viewOffsetY = 0;
    private double targetViewX = 0, targetViewY = 0;

    // ==========================================
    // 7. 世界常數 (World Constants)
    // ==========================================
    private GameMap gameMap = new GameMap();

    // ==========================================
    // 8. 重生與死亡提示 (Respawn & Death Info)
    // ==========================================
    private static final long RESPAWN_TIME_MS = 3000;
    private long lastDeathTime = 0;

    // ==========================================
    // 9. 衝刺與體力系統 (Sprint & Stamina System)
    // ==========================================
    private double stamina = 100;
    private static final double MAX_STAMINA = 100;
    private static final double STAMINA_COST_PER_TICK = 2.5;
    private static final double STAMINA_REGEN_PER_TICK = 1.5;
    private static final double SPRINT_SPEED_BONUS = 1.1;

    // ==========================================
    // 10. UI 顯示 (UI Elements)
    // ==========================================
    private String statusMessage = "";
    private String nickname = "";
    private String characterClass = "warrior";

    // ==========================================
    // 11. 技能特效系統 (Skill Effect System)
    // ==========================================
    private Map<Integer, SkillEffect> skillEffects = new HashMap<>();

    public static class SkillEffect {
        String type;
        String ownerClass;
        double x, y;
        double angle; // 角度（用於方向性技能如光束）
        long startTime;
        int duration;

        SkillEffect(String type, String ownerClass, double x, double y, int duration) {
            this.type = type;
            this.ownerClass = ownerClass;
            this.x = x;
            this.y = y;
            this.angle = 0;
            this.startTime = System.currentTimeMillis();
            this.duration = duration;
        }

        // 新增：帶角度的構造函數（用於方向性技能）
        SkillEffect(String type, String ownerClass, double x, double y, double angle, int duration) {
            this.type = type;
            this.ownerClass = ownerClass;
            this.x = x;
            this.y = y;
            this.angle = angle;
            this.startTime = System.currentTimeMillis();
            this.duration = duration;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - startTime > duration;
        }

        public float getProgress() {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = elapsed / (float) duration;
            return Math.max(0.0f, Math.min(1.0f, progress));
        }
    }

    // ==========================================
    // 12. 攻擊動畫系統 (Attack Animation System)
    // ==========================================
    private Map<Integer, AttackAnimation> attackAnimations = new HashMap<>();

    public static class AttackAnimation {
        long startTime;
        double angle;
        int duration = 300;

        AttackAnimation(double angle) {
            this.startTime = System.currentTimeMillis();
            this.angle = angle;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - startTime > duration;
        }

        float getProgress() {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = elapsed / (float) duration;
            return Math.max(0.0f, Math.min(1.0f, progress));
        }
    }

    // ==========================================
    // 13. 渲染器系統 (Renderer System)
    // ==========================================
    private Map<String, CharacterRenderer> renderers = new HashMap<>();

    // ==========================================
    // 14. 殘影系統 (Trail System)
    // ==========================================
    private Map<Integer, java.util.List<TrailPoint>> playerTrails = new HashMap<>();

    static class TrailPoint {
        double x, y;
        double angle;
        long timestamp;
        String characterClass;
        float alpha;

        TrailPoint(double x, double y, double angle, String characterClass) {
            this.x = x;
            this.y = y;
            this.angle = angle;
            this.characterClass = characterClass;
            this.timestamp = System.currentTimeMillis();
            this.alpha = 0.6f;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > 500;
        }

        float getAlpha() {
            long elapsed = System.currentTimeMillis() - timestamp;
            float progress = elapsed / 500.0f;
            return Math.max(0.0f, alpha * (1.0f - progress));
        }
    }

    public static void main(String[] args) {
        new GameClient();
    }

    public GameClient() {
        super("SDGsio - EcoWarriors.io");
        setSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        setResizable(false);

        setFocusable(true);
        requestFocusInWindow();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                requestFocusInWindow();
            }
        });

        showLoginDialog();

        enableEvents(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
        addKeyListener(this);
        setFocusable(true);
        requestFocus();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                disconnect();
                System.exit(0);
            }
        });

        setVisible(true);

        // 新增：載入補包圖片
        loadHealthPackImages();

        connectToServer();
        initRenderers();

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });
    }

    // 新增：補包圖片載入
    private void loadHealthPackImages() {
        // healthPackImages 長度 17 → index 0~16，對應 imageIndex 0~16
        for (int i = 0; i < 17; i++) {
            // 優先嘗試載入對應的 SDGs 圖片
            String path = "/assets/object/SDGs" + (i + 1) + ".png";
            URL url = getClass().getResource(path);

            // 如果找不到，嘗試載入通用圖片 (unnamed.jpg)
            if (url == null) {
                // System.out.println("找不到: " + path + "，嘗試載入 fallback...");
                path = "/assets/object/unnamed.jpg";
                url = getClass().getResource(path);
            }

            if (url == null) {
                System.err.println("找不到圖片資源 (含 fallback): " + path);
                continue;
            }

            try {
                BufferedImage img = ImageIO.read(url);
                healthPackImages[i] = img;
            } catch (IOException e) {
                System.err.println("載入圖片失敗: " + path);
                e.printStackTrace();
            }
        }
    }

    private void initRenderers() {
        renderers.put("warrior", new WarriorRenderer());
        renderers.put("archer", new ArcherRenderer());
        renderers.put("engineer", new EngineerRenderer());
        renderers.put("mage", new MageRenderer());
    }

    private void showLoginDialog() {
        Dialog loginDialog = new Dialog(this, "登錄", true);
        loginDialog.setSize(300, 250);
        loginDialog.setLayout(new GridLayout(5, 2));

        TextField nameField = new TextField("Player", 20);
        TextField ipField = new TextField("localhost", 20);
        Choice classChoice = new Choice();
        classChoice.add("warrior");
        classChoice.add("archer");
        classChoice.add("engineer");
        classChoice.add("mage");

        Button connectBtn = new Button("連接");
        connectBtn.addActionListener(e -> {
            nickname = nameField.getText();
            String rawAddress = ipField.getText().trim();
            if (rawAddress.contains(":")) {
                try {
                    String[] parts = rawAddress.split(":");
                    serverAddress = parts[0];
                    serverPort = Integer.parseInt(parts[1]);
                } catch (Exception ex) {
                    serverAddress = rawAddress;
                    serverPort = DEFAULT_PORT;
                }
            } else {
                serverAddress = rawAddress;
                serverPort = DEFAULT_PORT;
            }
            characterClass = classChoice.getSelectedItem();
            loginDialog.dispose();
        });

        loginDialog.add(new Label("暱稱:"));
        loginDialog.add(nameField);
        loginDialog.add(new Label("伺服器 IP:"));
        loginDialog.add(ipField);
        loginDialog.add(new Label("職業:"));
        loginDialog.add(classChoice);
        loginDialog.add(new Label());
        loginDialog.add(connectBtn);

        loginDialog.setLocationRelativeTo(this);
        loginDialog.setVisible(true);
    }

    private void connectToServer() {
        try {
            System.out.println("正在嘗試連接到伺服器: " + serverAddress + ":" + serverPort);
            socket = new DatagramSocket();
            serverIP = InetAddress.getByName(serverAddress);

            // 發送登錄封包
            ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(byteOut);
            out.writeInt(PACKET_LOGIN);
            out.writeUTF(nickname);
            out.writeUTF(characterClass);
            sendPacket(byteOut.toByteArray());

            // 等待 ID 分配
            byte[] buffer = new byte[BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.setSoTimeout(5000); // 5秒超時
            socket.receive(packet);

            ByteArrayInputStream byteIn = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
            DataInputStream in = new DataInputStream(byteIn);
            int type = in.readInt();
            if (type == PACKET_ID_ASSIGN) {
                myPlayerId = in.readInt();
                System.out.println("分配的玩家 ID: " + myPlayerId);
                socket.setSoTimeout(0); // 移除超時

                new Thread(this).start(); // 接收線程
                new Thread(this::sendInputLoop).start(); // 發送線程
                startAnimationLoop();
            } else {
                System.out.println("收到錯誤的初始封包: " + type);
            }

        } catch (IOException e) {
            e.printStackTrace();
            statusMessage = "連接失敗: " + e.getMessage();
        }
    }

    private void sendPacket(byte[] data) {
        try {
            DatagramPacket packet = new DatagramPacket(data, data.length, serverIP, serverPort);
            socket.send(packet);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendInputLoop() {
        while (socket != null && !socket.isClosed()) {
            try {
                double moveX = 0, moveY = 0;
                if (keyA)
                    moveX = -1;
                if (keyD)
                    moveX = 1;
                if (keyW)
                    moveY = -1;
                if (keyS)
                    moveY = 1;

                if (moveX != 0 || moveY != 0) {
                    double length = Math.sqrt(moveX * moveX + moveY * moveY);
                    moveX /= length;
                    moveY /= length;

                    if (keySpace && stamina > 0) {
                        double staminaAfter = stamina - STAMINA_COST_PER_TICK;
                        if (staminaAfter > 0) {
                            double speed = 1.0 + SPRINT_SPEED_BONUS;
                            moveX *= speed;
                            moveY *= speed;
                            stamina = staminaAfter;
                        } else {
                            stamina = 0;
                        }
                    } else {
                        stamina += STAMINA_REGEN_PER_TICK;
                        if (stamina > MAX_STAMINA)
                            stamina = MAX_STAMINA;
                    }
                } else {
                    stamina += STAMINA_REGEN_PER_TICK;
                    if (stamina > MAX_STAMINA)
                        stamina = MAX_STAMINA;
                }

                double faceAngle = myPlayer != null ? calculateMouseAngle() : 0;

                ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
                DataOutputStream out = new DataOutputStream(byteOut);
                out.writeInt(PACKET_INPUT);
                out.writeInt(myPlayerId);
                out.writeDouble(moveX);
                out.writeDouble(moveY);
                out.writeDouble(faceAngle);
                out.writeBoolean(mouseAttack);
                boolean sendQ = keyQ;
                // Removed client-side turret limit check to allow server to handle replacement
                // if (myPlayer != null && myPlayer.characterClass.equals("engineer") &&
                // countMyTurrets() >= 3) {
                // sendQ = false;
                // }
                out.writeBoolean(sendQ);
                out.writeBoolean(keyE);
                out.writeBoolean(keyR);

                sendPacket(byteOut.toByteArray());
                mouseAttack = false;

                Thread.sleep(50);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private double calculateMouseAngle() {
        if (myPlayer == null)
            return 0;

        double screenX = myPlayer.x - viewOffsetX;
        double screenY = myPlayer.y - viewOffsetY;

        double dx = mouseX - screenX;
        double dy = mouseY - screenY;

        return Math.toDegrees(Math.atan2(dy, dx));
    }

    @Override
    public void run() {
        byte[] buffer = new byte[BUFFER_SIZE];
        while (socket != null && !socket.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                ByteArrayInputStream byteIn = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
                DataInputStream in = new DataInputStream(byteIn);

                int type = in.readInt();
                if (type == PACKET_GAME_STATE) {
                    processGameState(in);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void processGameState(DataInputStream in) throws IOException {
        int playerCount = in.readInt();
        Map<Integer, PlayerDisplay> newPlayers = new HashMap<>();

        for (int i = 0; i < playerCount; i++) {
            int id = in.readInt();
            int x = in.readInt();
            int y = in.readInt();
            int angle = in.readInt();
            int currentHealth = in.readInt();
            int maxHealth = in.readInt();
            int score = in.readInt();
            int killStreak = in.readInt();
            boolean isAlive = in.readBoolean();
            boolean isAttacking = in.readBoolean();
            String name = in.readUTF();
            String charClass = in.readUTF();
            long skillQ = in.readLong();
            long skillE = in.readLong();
            long skillR = in.readLong();

            PlayerDisplay player = new PlayerDisplay();
            player.id = id;
            player.x = x;
            player.y = y;
            player.angle = angle;
            player.currentHealth = currentHealth;
            player.maxHealth = maxHealth;
            player.score = score;
            player.killStreak = killStreak;
            player.isAlive = isAlive;
            player.isAttacking = isAttacking;
            player.nickname = name;
            player.characterClass = charClass;
            player.skillQCooldown = skillQ;
            player.skillECooldown = skillE;
            player.skillRCooldown = skillR;

            // 殘影與特效邏輯
            PlayerDisplay prevPlayer = players.get(id);
            if (prevPlayer != null) {
                // 用來判斷移動距離（走路殘影 & 衝刺判斷）
                double distance = Math.sqrt(Math.pow(x - prevPlayer.x, 2) + Math.pow(y - prevPlayer.y, 2));

                // 只有「現在還活著」的時候才畫殘影
                if (isAlive && distance > 5) {
                    synchronized (players) {
                        if (!playerTrails.containsKey(id)) {
                            playerTrails.put(id, new ArrayList<>());
                        }
                        playerTrails.get(id)
                                .add(new TrailPoint(prevPlayer.x, prevPlayer.y, prevPlayer.angle, charClass));
                        if (playerTrails.get(id).size() > 10) {
                            playerTrails.get(id).remove(0);
                        }
                    }
                }

                // 技能特效檢測 ------------------------------------
                // Q 技能特效
                if (skillQ > prevPlayer.skillQCooldown + 5) {
                    // 法師 Q：有方向的光束
                    if (charClass.equals("mage")) {
                        skillEffects.put(id, new SkillEffect("beam", charClass, x, y, angle, 800));
                        if (id == myPlayerId)
                            statusMessage = "☀️ Q 技能：太陽能光束！";
                    } else {
                        // 其他職業：衝刺
                        skillEffects.put(id, new SkillEffect("dash", charClass, x, y, 800));
                        if (id == myPlayerId)
                            statusMessage = "⚡ Q 技能：突進！";
                    }
                } else if (isAlive && distance > 200) {
                    // 備用：位移距離很大也視為衝刺
                    skillEffects.put(id, new SkillEffect("dash", charClass, x, y, 800));
                    if (id == myPlayerId)
                        statusMessage = "⚡ Q 技能：突進！";
                }

                // 回血 / E 技能特效
                if (currentHealth > prevPlayer.currentHealth) {
                    skillEffects.put(id, new SkillEffect("heal", charClass, x, y, 1000));
                    if (id == myPlayerId)
                        statusMessage = "💚 恢復！";
                }
                // 不回血型 E（例如法師 E）靠冷卻時間變化偵測
                if (skillE > prevPlayer.skillECooldown + 5) {
                    skillEffects.put(id, new SkillEffect("e_skill", charClass, x, y, 1000));
                    if (id == myPlayerId)
                        statusMessage = "💚 E 技能：釋放！";
                }

                // R 技能特效
                if (skillR > prevPlayer.skillRCooldown + 5) {
                    skillEffects.put(id, new SkillEffect("ultimate", charClass, x, y, 2000));
                    if (id == myPlayerId)
                        statusMessage = "🔥 R 技能：大招釋放！";
                }

                // ▶ 死亡偵測：上一禎是活著，這一禎變成死亡
                if (id == myPlayerId && prevPlayer.isAlive && !isAlive) {
                    lastDeathTime = System.currentTimeMillis();
                    statusMessage = "你已被擊敗，" + (RESPAWN_TIME_MS / 1000) + " 秒後重生...";
                }
            }


            if (isAttacking) {
                attackAnimations.put(id, new AttackAnimation(angle));
            }

            newPlayers.put(id, player);
            if (id == myPlayerId) {
                myPlayer = player;
                targetViewX = player.x - CLIENT_WIDTH / 2.0;
                targetViewY = player.y - CLIENT_HEIGHT / 2.0;
                int margin = 50;
                targetViewX = Math.max(-margin, Math.min(GameMap.WIDTH - CLIENT_WIDTH + margin, targetViewX));
                targetViewY = Math.max(-margin, Math.min(GameMap.HEIGHT - CLIENT_HEIGHT + margin, targetViewY));
            }
        }

        synchronized (players) {
            players.clear();
            players.putAll(newPlayers);
        }

        int projectileCount = in.readInt();
        synchronized (projectiles) {
            projectiles.clear();
            for (int i = 0; i < projectileCount; i++) {
                ProjectileDisplay p = new ProjectileDisplay();
                p.id = in.readInt();
                p.type = in.readUTF();
                p.x = in.readDouble();
                p.y = in.readDouble();
                p.angle = in.readDouble();
                projectiles.add(p);
            }
        }

        int turretCount = in.readInt();

        synchronized (turrets) {
            // 保存舊砲台列表，用於檢測被摧毀的砲台
            java.util.List<TurretDisplay> oldTurrets = new ArrayList<>(turrets);
            java.util.Set<Integer> newTurretIds = new java.util.HashSet<>();

            turrets.clear();
            for (int i = 0; i < turretCount; i++) {
                TurretDisplay t = new TurretDisplay();
                t.id = in.readInt();
                t.x = in.readDouble();
                t.y = in.readDouble();
                t.angle = in.readDouble();
                t.ownerId = in.readInt();

                // ★ 新增血量讀取
                t.currentHealth = in.readInt();
                t.maxHealth = in.readInt();

                // ★ 新增強化狀態讀取
                t.isBoosted = in.readBoolean();

                newTurretIds.add(t.id);
                TurretDisplay previous = findOldTurretInList(oldTurrets, t.id);

                if (previous != null && t.currentHealth < previous.currentHealth) {
                    t.wasJustHit = true;
                    t.lastHitTime = System.currentTimeMillis();

                    // 增加火花效果
                    spawnHitParticles(t.x, t.y);
                }

                // ★ 這裡：判斷是否為我召喚的砲塔
                t.isMine = (t.ownerId == myPlayerId);

                turrets.add(t);
            }

            // 檢測被摧毀的砲台（舊列表中存在但新列表中不存在）
            for (TurretDisplay oldTurret : oldTurrets) {
                if (!newTurretIds.contains(oldTurret.id)) {
                    // 砲台被摧毀，觸發爆炸特效！
                    spawnExplosion(oldTurret.x, oldTurret.y);
                }
            }
        }
        // 新增：讀取補包數據
        int hpCount = in.readInt();
        synchronized (healthPacks) {
            healthPacks.clear();
            for (int i = 0; i < hpCount; i++) {
                HealthPackDisplay hp = new HealthPackDisplay();
                hp.id = in.readInt();
                hp.x = in.readDouble();
                hp.y = in.readDouble();
                hp.imageIndex = in.readInt();
                healthPacks.add(hp);
            }
        }

        repaint();
    }

    private TurretDisplay findOldTurretInList(java.util.List<TurretDisplay> list, int id) {
        for (TurretDisplay t : list) {
            if (t.id == id)
                return t;
        }
        return null;
    }

    public void startAnimationLoop() {
        new Thread(() -> {
            while (socket != null && !socket.isClosed()) {
                try {
                    repaint();
                    Thread.sleep(16);
                } catch (Exception e) {
                    break;
                }
            }
        }).start();
    }

    public void processMouseEvent(MouseEvent e) {
        if (e.getID() == MouseEvent.MOUSE_PRESSED && e.getButton() == MouseEvent.BUTTON1) {
            mouseAttack = true;
        }
        if (e.getID() == MouseEvent.MOUSE_RELEASED) {
            mouseAttack = false;
        }
    }

    static class Particle {
        double x, y;
        double dx, dy;
        long startTime;
        int life = 600; // ms
        Color color;
        int size;
        boolean isExplosion;
        double gravity;

        // 一般火花粒子
        Particle(double x, double y) {
            this.x = x;
            this.y = y;
            double angle = Math.random() * Math.PI * 2;
            double speed = 2 + Math.random() * 3;

            this.dx = Math.cos(angle) * speed;
            this.dy = Math.sin(angle) * speed;
            this.startTime = System.currentTimeMillis();
            this.color = new Color(255, 200, 0); // 黃橙色火花
            this.size = 4 + (int) (Math.random() * 3);
            this.isExplosion = false;
            this.gravity = 0;
        }

        // 爆炸粒子（帶顏色和重力）
        Particle(double x, double y, Color color, int life, boolean isExplosion) {
            this.x = x;
            this.y = y;
            double angle = Math.random() * Math.PI * 2;
            double speed = isExplosion ? (4 + Math.random() * 6) : (2 + Math.random() * 3);

            this.dx = Math.cos(angle) * speed;
            this.dy = Math.sin(angle) * speed;
            this.startTime = System.currentTimeMillis();
            this.life = life;
            this.color = color;
            this.size = isExplosion ? (6 + (int) (Math.random() * 8)) : (4 + (int) (Math.random() * 3));
            this.isExplosion = isExplosion;
            this.gravity = isExplosion ? 0.15 : 0;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - startTime > life;
        }

        float getAlpha() {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = elapsed / (float) life;
            return Math.max(0.0f, 1.0f - progress);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                keyW = true;
                break;
            case KeyEvent.VK_S:
                keyS = true;
                break;
            case KeyEvent.VK_A:
                keyA = true;
                break;
            case KeyEvent.VK_D:
                keyD = true;
                break;
            case KeyEvent.VK_SPACE:
                keySpace = true;
                break;
            case KeyEvent.VK_Q:
                keyQ = true;
                break;
            case KeyEvent.VK_E:
                keyE = true;
                break;
            case KeyEvent.VK_R:
                keyR = true;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                keyW = false;
                break;
            case KeyEvent.VK_S:
                keyS = false;
                break;
            case KeyEvent.VK_A:
                keyA = false;
                break;
            case KeyEvent.VK_D:
                keyD = false;
                break;
            case KeyEvent.VK_SPACE:
                keySpace = false;
                break;
            case KeyEvent.VK_Q:
                keyQ = false;
                break;
            case KeyEvent.VK_E:
                keyE = false;
                break;
            case KeyEvent.VK_R:
                keyR = false;
                break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public void update(Graphics g) {
        paint(g);
    }

    public void paint(Graphics g) {
        double lerpSpeed = 0.2;
        viewOffsetX += (targetViewX - viewOffsetX) * lerpSpeed;
        viewOffsetY += (targetViewY - viewOffsetY) * lerpSpeed;
        viewOffsetX = Math.max(0, Math.min(GameMap.WIDTH - CLIENT_WIDTH, viewOffsetX));
        viewOffsetY = Math.max(0, Math.min(GameMap.HEIGHT - CLIENT_HEIGHT, viewOffsetY));

        if (bufferImage == null || bufferImage.getWidth(null) != getWidth()
                || bufferImage.getHeight(null) != getHeight()) {
            bufferImage = createImage(getWidth(), getHeight());
        }
        Graphics bg = bufferImage.getGraphics();
        Graphics2D g2d = (Graphics2D) bg;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        gameMap.draw(g2d, viewOffsetX, viewOffsetY, getWidth(), getHeight());

        bg.setColor(new Color(0x1a3d0a));
        int gridOffsetX = (int) (-viewOffsetX % 100);
        int gridOffsetY = (int) (-viewOffsetY % 100);
        for (int x = gridOffsetX; x < getWidth(); x += 100)
            bg.drawLine(x, 0, x, getHeight());
        for (int y = gridOffsetY; y < getHeight(); y += 100)
            bg.drawLine(0, y, getWidth(), y);

        drawHealthPacks(bg); // 新增：繪製補包

        synchronized (players) {
            for (Map.Entry<Integer, java.util.List<TrailPoint>> entry : playerTrails.entrySet()) {
                java.util.List<TrailPoint> trail = entry.getValue();
                trail.removeIf(TrailPoint::isExpired);
                for (TrailPoint point : trail) {
                    int trailX = (int) (point.x - viewOffsetX);
                    int trailY = (int) (point.y - viewOffsetY);
                    if (trailX < -50 || trailX > getWidth() + 50 || trailY < -50 || trailY > getHeight() + 50)
                        continue;
                    drawPlayerTrail(bg, trailX, trailY, point);
                }
            }
        }

        synchronized (players) {
            for (PlayerDisplay player : players.values()) {
                if (!player.isAlive)
                    continue;
                int screenX = (int) (player.x - viewOffsetX);
                int screenY = (int) (player.y - viewOffsetY);
                if (screenX < -50 || screenX > getWidth() + 50 || screenY < -50 || screenY > getHeight() + 50)
                    continue;

                SkillEffect effect = skillEffects.get(player.id);
                if (effect != null && !effect.isExpired()) {
                    drawSkillEffect(bg, effect);
                } else if (effect != null && effect.isExpired()) {
                    skillEffects.remove(player.id);
                }

                AttackAnimation attackAnim = attackAnimations.get(player.id);
                drawPlayerCharacter(bg, screenX, screenY, player, attackAnim);
                if (attackAnim != null && attackAnim.isExpired())
                    attackAnimations.remove(player.id);

                int barWidth = 50;
                int barHeight = 5;
                bg.setColor(new Color(0, 0, 0, 180));
                bg.fillRect(screenX - barWidth / 2, screenY - 45, barWidth, barHeight);
                bg.setColor(Color.RED);
                int healthWidth = (int) (barWidth * (player.currentHealth / (double) player.maxHealth));
                bg.fillRect(screenX - barWidth / 2, screenY - 45, healthWidth, barHeight);

                // 體力條只顯示在自己的角色上（因為體力是客戶端本地處理的）
                if (player.id == myPlayerId) {
                    int staminaBarWidth = 50;
                    int staminaBarHeight = 5;
                    int staminaY = screenY - 55;
                    bg.setColor(new Color(0, 0, 0, 180));
                    bg.fillRect(screenX - staminaBarWidth / 2, staminaY, staminaBarWidth, staminaBarHeight);
                    double staminaRatio = stamina / MAX_STAMINA;
                    staminaRatio = Math.max(0.0, Math.min(1.0, staminaRatio));
                    int staminaFillWidth = (int) (staminaBarWidth * staminaRatio);
                    bg.setColor(Color.WHITE);
                    bg.fillRect(screenX - staminaBarWidth / 2, staminaY, staminaFillWidth, staminaBarHeight);
                }
            }
        }

        drawProjectiles(bg);
        drawTurrets(bg);
        drawParticles(bg);
        drawUI(bg);
        if (myPlayer != null)
            drawSkillBar(bg);

        bg.dispose();
        g.drawImage(bufferImage, 0, 0, this);
        requestFocus();
    }

    private void drawPlayerTrail(Graphics g, int x, int y, TrailPoint point) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        AffineTransform oldTransform = g2d.getTransform();
        g2d.translate(x, y);
        g2d.rotate(Math.toRadians(point.angle));
        float alpha = point.getAlpha();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.5f));
        Color bodyColor = getPlayerColor(point.characterClass);
        g2d.setColor(bodyColor);
        g2d.fillOval(-12, -12, 24, 24);
        g2d.setColor(new Color(0xFFDBAC));
        g2d.fillOval(4, -8, 16, 16);
        switch (point.characterClass) {
            case "warrior":
                g2d.setColor(new Color(0x888888));
                g2d.fillRect(-2, 12, 4, 12);
                break;
            case "archer":
                g2d.setColor(new Color(0x8B4513));
                g2d.drawArc(-10, -10, 20, 20, 270, 180);
                break;
            case "engineer":
                g2d.setColor(new Color(0x666666));
                g2d.fillRect(-2, 15, 4, 10);
                break;
            case "mage":
                g2d.setColor(new Color(0xC0C0C0));
                g2d.fillRect(-2, 15, 4, 8);
                break;
        }
        g2d.setTransform(oldTransform);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    private void drawPlayerCharacter(Graphics g, int x, int y, PlayerDisplay player, AttackAnimation attackAnim) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        AffineTransform oldTransform = g2d.getTransform();
        g2d.translate(x, y);
        g2d.rotate(Math.toRadians(player.angle));
        g2d.setColor(new Color(0, 0, 0, 80));
        g2d.fillOval(-10, 2, 20, 10);
        Color bodyColor = getPlayerColor(player.characterClass);
        Point2D center = new Point2D.Float(0, 0);
        float radius = 14;
        float[] dist = { 0.0f, 0.8f, 1.0f };
        Color[] colors = { bodyColor.brighter(), bodyColor, bodyColor.darker() };
        RadialGradientPaint p = new RadialGradientPaint(center, radius, dist, colors);
        g2d.setPaint(p);
        g2d.fillOval(-14, -14, 28, 28);
        g2d.setColor(bodyColor.darker());
        g2d.fillOval(-5, -18, 8, 8);
        g2d.fillOval(-5, 10, 8, 8);
        g2d.setColor(new Color(0xFFDBAC));
        g2d.fillOval(4, -9, 18, 18);
        g2d.setColor(Color.WHITE);
        g2d.fillOval(14, -6, 5, 5);
        g2d.fillOval(14, 2, 5, 5);
        g2d.setColor(Color.BLACK);
        g2d.fillOval(16, -5, 2, 2);
        g2d.fillOval(16, 3, 2, 2);
        CharacterRenderer renderer = renderers.get(player.characterClass);
        if (renderer != null) {
            renderer.draw(g2d, player, attackAnim);
        }
        g2d.setTransform(oldTransform);
    }

    private void drawSkillEffect(Graphics g, SkillEffect effect) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 世界 -> 螢幕座標
        double screenX = effect.x - viewOffsetX;
        double screenY = effect.y - viewOffsetY;

        // ① 新增：通用 heal 特效（不分職業）
        if ("heal".equals(effect.type)) {
            float progress = effect.getProgress();      // 0 → 1
            float alpha = 1.0f - progress;             // 1 → 0

            int baseRadius = 35;
            int radius = (int) (baseRadius + 25 * progress);  // 由小到大擴散

            // 外圈綠色光暈
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.6f));
            g2d.setColor(new Color(0, 255, 140, 160));
            g2d.fillOval((int) screenX - radius, (int) screenY - radius,
                        radius * 2, radius * 2);

            // 內層淡綠色
            int innerR = (int) (radius * 0.6);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
            g2d.setColor(new Color(150, 255, 200, 200));
            g2d.fillOval((int) screenX - innerR, (int) screenY - innerR,
                        innerR * 2, innerR * 2);

            // 中央白色十字
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(Color.WHITE);
            int crossSize = 16;
            g2d.fillRect((int) screenX - crossSize / 2, (int) screenY - 3, crossSize, 6);
            g2d.fillRect((int) screenX - 3, (int) screenY - crossSize / 2, 6, crossSize);

            // 還原透明度
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            return; // heal 在這裡就結束，不會走到下面
        }

        // ② 原本就有的：丟給各職業 renderer
        if (effect.ownerClass != null) {
            CharacterRenderer renderer = renderers.get(effect.ownerClass);
            if (renderer != null) {
                SkillEffect screenEffect = new SkillEffect(
                        effect.type, effect.ownerClass, screenX, screenY, effect.angle, effect.duration);
                screenEffect.startTime = effect.startTime; // 保持相同的開始時間
                renderer.drawSkillEffect(g2d, screenEffect);
                return;
            }
        }

        // ③ 原本的 fallback：白色圈圈
        float progress = effect.getProgress();
        float alpha = 1.0f - progress;
        int x = (int) screenX;
        int y = (int) screenY;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2d.setColor(Color.WHITE);
        g2d.drawOval(x - 10, y - 10, 20, 20);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }


    private Color getPlayerColor(String characterClass) {
        switch (characterClass) {
            case "warrior":
                return new Color(0x00FF00);
            case "archer":
                return new Color(0x00FFFF);
            case "engineer":
                return new Color(0xFFFF00);
            case "mage":
                return new Color(0x9C27B0);
            default:
                return Color.WHITE;
        }
    }

    // 新增：繪製補包
    private void drawHealthPacks(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        synchronized (healthPacks) {
            for (HealthPackDisplay hp : healthPacks) {
                int screenX = (int) (hp.x - viewOffsetX);
                int screenY = (int) (hp.y - viewOffsetY);
                // System.out.println("畫面上的第一個補包 screenX=" + screenX + " screenY=" + screenY);

                // 視野外就不用畫了
                if (screenX < -50 || screenX > getWidth() + 50 ||
                        screenY < -50 || screenY > getHeight() + 50) {
                    continue;
                }

                Image img = null;
                if (hp.imageIndex >= 0 && hp.imageIndex < healthPackImages.length) {
                    img = healthPackImages[hp.imageIndex];
                }

                int size = 32; // 補包圖示的大小，可改
                if (img != null) {
                    g2d.drawImage(img, screenX - size / 2, screenY - size / 2, size, size, this);
                } else {
                    // 如果圖片沒載到，畫一個簡單的十字當 fallback
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(screenX - 10, screenY - 3, 20, 6);
                    g2d.fillRect(screenX - 3, screenY - 10, 6, 20);
                }
            }
        }
    }

    private void drawTurrets(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        synchronized (turrets) {
            for (TurretDisplay t : turrets) {
                int screenX = (int) (t.x - viewOffsetX);
                int screenY = (int) (t.y - viewOffsetY);

                if (screenX < -50 || screenX > getWidth() + 50 ||
                        screenY < -50 || screenY > getHeight() + 50)
                    continue;

                AffineTransform oldTransform = g2d.getTransform();

                // 被攻擊時的震動效果（更強烈）
                int shakeX = 0, shakeY = 0;
                long timeSinceHit = System.currentTimeMillis() - t.lastHitTime;
                boolean isHitAnimating = t.wasJustHit && timeSinceHit < 200;

                if (isHitAnimating) {
                    double shakeIntensity = 8 * (1.0 - timeSinceHit / 200.0);
                    shakeX = (int) (Math.random() * shakeIntensity * 2 - shakeIntensity);
                    shakeY = (int) (Math.random() * shakeIntensity * 2 - shakeIntensity);
                }
                g2d.translate(screenX + shakeX, screenY + shakeY);

                // ★ 強化狀態特效（電網過載）
                if (t.isBoosted) {
                    // 外圈電流光環
                    long time = System.currentTimeMillis();
                    float pulseAlpha = 0.4f + 0.3f * (float) Math.sin(time * 0.01);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pulseAlpha));
                    g2d.setColor(new Color(0, 255, 255)); // 青色電流
                    g2d.fillOval(-30, -30, 60, 60);

                    // 電弧效果
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
                    g2d.setColor(new Color(100, 200, 255));
                    g2d.setStroke(new BasicStroke(2));
                    for (int i = 0; i < 6; i++) {
                        double angle = Math.toRadians(i * 60 + (time * 0.2) % 360);
                        int x1 = (int) (Math.cos(angle) * 20);
                        int y1 = (int) (Math.sin(angle) * 20);
                        int x2 = (int) (Math.cos(angle) * 35 + Math.random() * 6 - 3);
                        int y2 = (int) (Math.sin(angle) * 35 + Math.random() * 6 - 3);
                        g2d.drawLine(x1, y1, x2, y2);
                    }
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                }

                // 被攻擊時的紅色閃爍光環
                if (isHitAnimating) {
                    float hitAlpha = (float) (1.0 - timeSinceHit / 200.0) * 0.6f;
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hitAlpha));
                    g2d.setColor(new Color(255, 50, 50));
                    g2d.fillOval(-25, -25, 50, 50);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                }

                // 本體（強化時變青色，被攻擊時閃紅）
                if (isHitAnimating && (System.currentTimeMillis() % 100) < 50) {
                    g2d.setColor(new Color(200, 80, 80));
                } else if (t.isBoosted) {
                    g2d.setColor(new Color(50, 150, 150)); // 強化時青色
                } else {
                    g2d.setColor(new Color(100, 100, 100));
                }
                g2d.fillRect(-15, -15, 30, 30);
                g2d.setColor(t.isBoosted ? new Color(0, 255, 255) : new Color(150, 150, 150));
                g2d.setStroke(new BasicStroke(t.isBoosted ? 2 : 1));
                g2d.drawRect(-15, -15, 30, 30);

                g2d.rotate(Math.toRadians(t.angle));
                g2d.setColor(t.isBoosted ? new Color(30, 80, 80) : new Color(50, 50, 50));
                g2d.fillRect(0, -5, 25, 10);

                // 中心核心（強化時發光，被攻擊時變紅）
                if (isHitAnimating) {
                    g2d.setColor(new Color(255, 100, 50));
                } else if (t.isBoosted) {
                    // 強化時核心發出青色光芒
                    g2d.setColor(new Color(0, 255, 255));
                } else {
                    g2d.setColor(Color.ORANGE);
                }
                g2d.fillOval(-8, -8, 16, 16);

                // 強化時核心外圈光暈
                if (t.isBoosted) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                    g2d.setColor(new Color(100, 255, 255));
                    g2d.fillOval(-12, -12, 24, 24);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                }

                g2d.setTransform(oldTransform);

                // 低血量時的警告效果（閃爍紅光）
                double healthRatio = t.currentHealth / (double) t.maxHealth;
                if (healthRatio < 0.3 && (System.currentTimeMillis() % 500) < 250) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.setColor(Color.RED);
                    g2d.fillOval(screenX - 20, screenY - 20, 40, 40);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                }

                // ★ 血條
                int barWidth = 40;
                int barHeight = 5;

                g2d.setColor(new Color(0, 0, 0, 180));
                g2d.fillRect(screenX - barWidth / 2, screenY - 30, barWidth, barHeight);

                // 血條顏色根據血量變化
                if (healthRatio > 0.5) {
                    g2d.setColor(new Color(0, 255, 0)); // 綠色
                } else if (healthRatio > 0.25) {
                    g2d.setColor(new Color(255, 200, 0)); // 黃色
                } else {
                    g2d.setColor(new Color(255, 50, 50)); // 紅色
                }
                int fill = (int) (barWidth * healthRatio);
                g2d.fillRect(screenX - barWidth / 2, screenY - 30, fill, barHeight);

                t.wasJustHit = false;
            }
        }
    }

    private void spawnHitParticles(double x, double y) {
        // 黃色/橙色火花
        for (int i = 0; i < 8; i++) {
            Color sparkColor = Math.random() > 0.5 ? new Color(255, 200, 0) : new Color(255, 150, 0);
            particles.add(new Particle(x, y, sparkColor, 400, false));
        }
        // 白色小火花
        for (int i = 0; i < 4; i++) {
            particles.add(new Particle(x, y, new Color(255, 255, 255), 300, false));
        }
    }

    private void spawnExplosion(double x, double y) {
        // 大量橙紅色爆炸粒子
        for (int i = 0; i < 20; i++) {
            Color explosionColor = new Color(
                    255,
                    50 + (int) (Math.random() * 150),
                    0);
            particles.add(new Particle(x, y, explosionColor, 800, true));
        }
        // 黃色火焰
        for (int i = 0; i < 15; i++) {
            Color flameColor = new Color(255, 255, (int) (Math.random() * 100));
            particles.add(new Particle(x, y, flameColor, 600, true));
        }
        // 黑色煙霧（較慢消散）
        for (int i = 0; i < 10; i++) {
            int gray = 30 + (int) (Math.random() * 50);
            Color smokeColor = new Color(gray, gray, gray);
            particles.add(new Particle(x, y, smokeColor, 1200, true));
        }
        // 白色閃光碎片
        for (int i = 0; i < 8; i++) {
            particles.add(new Particle(x, y, Color.WHITE, 400, true));
        }
    }

    private void drawParticles(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();

            if (p.isExpired()) {
                it.remove();
                continue;
            }

            int screenX = (int) (p.x - viewOffsetX);
            int screenY = (int) (p.y - viewOffsetY);

            // 計算透明度
            float alpha = p.getAlpha();
            int alphaInt = (int) (alpha * 255);
            alphaInt = Math.max(0, Math.min(255, alphaInt));

            // 根據粒子類型繪製
            Color drawColor = new Color(
                    p.color.getRed(),
                    p.color.getGreen(),
                    p.color.getBlue(),
                    alphaInt);
            g2d.setColor(drawColor);

            // 爆炸粒子有漸變大小效果
            int drawSize = p.isExplosion ? (int) (p.size * (0.5 + alpha * 0.5)) : p.size;

            g2d.fillOval(screenX - drawSize / 2, screenY - drawSize / 2, drawSize, drawSize);

            // 爆炸粒子添加光暈效果
            if (p.isExplosion && alpha > 0.3f) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.3f));
                g2d.setColor(p.color);
                int glowSize = drawSize * 2;
                g2d.fillOval(screenX - glowSize / 2, screenY - glowSize / 2, glowSize, glowSize);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }

            // 更新位置
            p.x += p.dx;
            p.y += p.dy;
            p.dy += p.gravity; // 重力效果

            // 減速效果
            p.dx *= 0.98;
            p.dy *= 0.98;
        }
    }

    private void drawUI(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Stroke oldStroke = g2d.getStroke();
        g2d.setStroke(new BasicStroke(1));
        int topInset = getInsets().top;
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(10, 10 + topInset, 320, 220);
        g.setColor(new Color(0x00FF88));
        g.drawRect(10, 10 + topInset, 320, 220);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.BOLD, 14));
        g.drawString(statusMessage, 20, 30 + topInset);
        if (myPlayer != null) {
            g.setFont(new Font("Dialog", Font.PLAIN, 12));
            g.setColor(new Color(0x00FF88));
            g.setFont(new Font("Dialog", Font.BOLD, 12));
            g.drawString("=== 技能說明 ===", 20, 60 + topInset);
            g.setFont(new Font("Dialog", Font.PLAIN, 11));
            switch (myPlayer.characterClass) {
                case "warrior":
                    g.setColor(new Color(0x00FF00));
                    g.drawString("⚔️ 戰士 (SDG 16: 和平與正義):", 20, 150 + topInset);
                    g.setColor(Color.WHITE);
                    g.drawString("Q - 正義衝鋒：向前衝刺 (立即生效)", 25, 165 + topInset);
                    g.drawString("E - 和平護盾：減傷 50% 並反彈傷害", 25, 180 + topInset);
                    g.drawString("R - 正義裁決：範圍傷害", 25, 195 + topInset);
                    g.setColor(new Color(0xFFFF00));
                    g.drawString("💡 提示：按 Q 會立即向前衝刺！", 25, 210 + topInset);
                    break;
                case "archer":
                    g.setColor(new Color(0x00FFFF));
                    g.drawString("🏹 弓手 (SDG 15: 陸地生物):", 20, 150 + topInset);
                    g.setColor(Color.WHITE);
                    g.drawString("Q - 森林翻滾：長距離迴避", 25, 165 + topInset);
                    g.drawString("E - 根鬚纏繞：定身敵人 2 秒", 25, 180 + topInset);
                    g.drawString("R - 種子箭雨：大範圍持續傷害", 25, 195 + topInset);
                    break;
                case "engineer":
                    g.setColor(new Color(0xFFFF00));
                    g.drawString("🔧 工程師 (SDG 9: 產業創新):", 20, 150 + topInset);
                    g.setColor(Color.WHITE);
                    g.drawString("Q - 自動防禦塔：放置自動攻擊炮塔", 25, 165 + topInset);
                    g.drawString("E - 太陽能炮：範圍傷害與擊退", 25, 180 + topInset);
                    g.drawString("R - 電網過載：強化所有炮塔", 25, 195 + topInset);
                    break;
                case "mage":
                    g.setColor(new Color(0x9C27B0));
                    g.drawString("🔮 法師 (SDG 7: 清潔能源):", 20, 150 + topInset);
                    g.setColor(Color.WHITE);
                    g.drawString("Q - 太陽能光束：前方直線傷害", 25, 165 + topInset);
                    g.drawString("E - 再生能源爆發：範圍傷害", 25, 180 + topInset);
                    g.drawString("R - 清潔能源風暴：大範圍高額傷害", 25, 195 + topInset);
                    break;
            }
            g.setColor(new Color(0x00FF88));
            g.setFont(new Font("Dialog", Font.PLAIN, 10));
            g.drawString("WASD - 移動 | 左鍵 - 攻擊", 20, 253);
        }
        int minimapMargin = 10;
        int minimapWidth = 150;
        int minimapHeight = 150;
        int minimapX = getWidth() - minimapWidth - minimapMargin;
        int minimapY = 10 + topInset;
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(minimapX, minimapY, minimapWidth, minimapHeight);
        g.setColor(new Color(0x00FF88));
        g.drawRect(minimapX, minimapY, minimapWidth, minimapHeight);
        double scaleX = minimapWidth / (double) GameMap.WIDTH;
        double scaleY = minimapHeight / (double) GameMap.HEIGHT;
        double scale = Math.min(scaleX, scaleY);
        synchronized (players) {
            for (PlayerDisplay player : players.values()) {
                if (player == null)
                    continue;
                int dotX = minimapX + (int) (player.x * scale);
                int dotY = minimapY + (int) (player.y * scale);
                if (player.id == myPlayerId)
                    g.setColor(Color.GREEN);
                else
                    g.setColor(Color.RED);
                int dotSize = 6;
                g.fillOval(dotX - dotSize / 2, dotY - dotSize / 2, dotSize, dotSize);
            }
        }
        // 在小地圖上顯示砲台（紅色 X）
        synchronized (turrets) {
            for (TurretDisplay t : turrets) {
                int turretX = minimapX + (int) (t.x * scale);
                int turretY = minimapY + (int) (t.y * scale);
                // 自己的砲台用黃色，敵人的用紅色
                if (t.ownerId == myPlayerId) {
                    g.setColor(Color.YELLOW);
                } else {
                    g.setColor(Color.RED);
                }
                // 畫 X 符號
                int xSize = 4;
                g.drawLine(turretX - xSize, turretY - xSize, turretX + xSize, turretY + xSize);
                g.drawLine(turretX - xSize, turretY + xSize, turretX + xSize, turretY - xSize);
            }
        }
        int leaderboardTop = minimapY + minimapHeight + 30;
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(getWidth() - 210, leaderboardTop, 200, 250);
        g.setColor(new Color(0x00FF88));
        g.drawRect(getWidth() - 210, leaderboardTop, 200, 250);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.BOLD, 14));
        g.drawString("🏆 排行榜", getWidth() - 200, leaderboardTop - 10);
        java.util.List<PlayerDisplay> sortedPlayers;
        synchronized (players) {
            sortedPlayers = new ArrayList<>(players.values());
        }
        sortedPlayers.removeIf(Objects::isNull);
        sortedPlayers.sort((a, b) -> Integer.compare(b.score, a.score));
        g.setFont(new Font("Dialog", Font.PLAIN, 12));
        int y = leaderboardTop + 25;
        for (int i = 0; i < Math.min(10, sortedPlayers.size()); i++) {
            PlayerDisplay p = sortedPlayers.get(i);
            if (p.id == myPlayerId)
                g.setColor(new Color(0x00FF88));
            else
                g.setColor(Color.WHITE);
            g.drawString((i + 1) + ". " + p.nickname + " - " + p.score, getWidth() - 200, y);
            y += 18;
        }

        // 死亡倒數與 SDGs 宣傳面板
        if (myPlayer != null && !myPlayer.isAlive && lastDeathTime > 0) {
            long elapsed = System.currentTimeMillis() - lastDeathTime;
            long remainingMs = RESPAWN_TIME_MS - elapsed;
            if (remainingMs < 0)
                remainingMs = 0;
            int panelWidth = 600;
            int panelHeight = 200;
            int panelX = (getWidth() - panelWidth) / 2;
            int panelY = (getHeight() - panelHeight) / 2;
            g.setColor(new Color(0, 0, 0, 200));
            g.fillRect(panelX, panelY, panelWidth, panelHeight);
            g.setColor(new Color(0x00FF88));
            g.drawRect(panelX, panelY, panelWidth, panelHeight);
            double remainingSec = remainingMs / 1000.0;
            String countdown = String.format("將在 %.1f 秒後重生", remainingSec);
            String sdgTitle = "";
            String sdgLine1 = "";
            String sdgLine2 = "";
            switch (myPlayer.characterClass) {
                case "archer":
                    sdgTitle = "SDG 15：守護森林與生命的弓箭手";
                    sdgLine1 = "每一支射向遠方的箭，";
                    sdgLine2 = "都象徵你願意守住森林、野生生物與這片大地的呼吸。";
                    break;
                case "warrior":
                    sdgTitle = "SDG 16：為正義而戰的戰士";
                    sdgLine1 = "真正的力量不是擊倒敵人，";
                    sdgLine2 = "而是讓世界因你的堅持而更加公平、更加和平。";
                    break;
                case "mage":
                    sdgTitle = "SDG 7：能量掌控者的永續魔法";
                    sdgLine1 = "你所操縱的魔力，正象徵能源的流動，";
                    sdgLine2 = "若能善用它，每一份能量都能點亮世界，而不是燃燒它。";
                    break;
                case "engineer":
                    sdgTitle = "SDG 9：以創新築起未來的工程師";
                    sdgLine1 = "你打造的每一個裝置、每一道結構，";
                    sdgLine2 = "都是支撐未來世界的科技基石，也是永續文明的起點。";
                    break;
                default:
                    sdgTitle = "SDGs：永續發展目標";
                    sdgLine1 = "每一次重生，都是重新選擇改變世界的機會。";
                    sdgLine2 = "";
                    break;
            }
            g.setColor(Color.WHITE);
            g.setFont(new Font("Dialog", Font.BOLD, 20));
            g.drawString("你已被擊敗…", panelX + 30, panelY + 40);
            g.setFont(new Font("Dialog", Font.PLAIN, 16));
            g.drawString(countdown, panelX + 30, panelY + 70);
            g.setColor(new Color(0x00FF88));
            g.setFont(new Font("Dialog", Font.BOLD, 18));
            g.drawString(sdgTitle, panelX + 30, panelY + 110);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Dialog", Font.PLAIN, 14));
            if (!sdgLine1.isEmpty())
                g.drawString(sdgLine1, panelX + 30, panelY + 140);
            if (!sdgLine2.isEmpty())
                g.drawString(sdgLine2, panelX + 30, panelY + 165);
        }
        g2d.setStroke(oldStroke);
    }

    private void disconnect() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class PlayerDisplay {
        int id;
        double x, y;
        double angle;
        int damage;
        double distanceTraveled;
        double maxDistance;
        int currentHealth;
        int maxHealth;
        int score;
        int killStreak;
        boolean isAlive;
        String nickname;
        String characterClass;
        Boolean isAttacking = false;
        long skillQCooldown;
        long skillECooldown;
        long skillRCooldown;
    }

    private void drawSkillBar(Graphics g) {
        int iconSize = 60;
        int padding = 15;
        int totalWidth = (iconSize * 3) + (padding * 2);
        int startX = (getWidth() - totalWidth) / 2;
        int startY = getHeight() - iconSize - 30;
        long currentTime = System.currentTimeMillis();
        boolean qDisabled = false; // (myPlayer.characterClass.equals("engineer") && countMyTurrets() >= 3);

        drawSkillIcon(
                g, startX, startY, iconSize, "Q",
                myPlayer.skillQCooldown, currentTime,
                qDisabled ? new Color(100, 100, 100) : new Color(0xFFD700),
                qDisabled);

        drawSkillIcon(
                g,
                startX + iconSize + padding,
                startY,
                iconSize,
                "E",
                myPlayer.skillECooldown,
                currentTime,
                new Color(0x00FF00),
                false);

        drawSkillIcon(
                g,
                startX + (iconSize + padding) * 2,
                startY,
                iconSize,
                "R",
                myPlayer.skillRCooldown,
                currentTime,
                new Color(0xFF0000),
                false);
    }

    private void drawSkillIcon(Graphics g, int x, int y, int size,
            String key, long cooldownTime, long currentTime,
            Color color, boolean disabled) {

        Graphics2D g2d = (Graphics2D) g;

        // 背景框
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRoundRect(x, y, size, size, 10, 10);

        // 外框
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, size, size, 10, 10);

        // 按鍵文字 (Q/E/R)
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Dialog", Font.BOLD, 16));
        g2d.drawString(key, x + 8, y + 20);

        // 灰色不可用狀態（工程師 3 塔）
        if (disabled) {
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRoundRect(x, y, size, size, 10, 10);
            return;
        }

        // 冷卻時間
        if (cooldownTime > currentTime) {
            long remaining = cooldownTime - currentTime;

            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRoundRect(x, y, size, size, 10, 10);

            String timeStr = String.format("%.1f", remaining / 1000.0);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Dialog", Font.BOLD, 20));

            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(timeStr);
            int textHeight = fm.getAscent();

            g2d.drawString(timeStr, x + (size - textWidth) / 2,
                    y + (size + textHeight) / 2 - 4);
        }
    }

    private void drawProjectiles(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        synchronized (projectiles) {
            for (ProjectileDisplay p : projectiles) {
                int screenX = (int) (p.x - viewOffsetX);
                int screenY = (int) (p.y - viewOffsetY);
                if (screenX < -50 || screenX > getWidth() + 50 || screenY < -50 || screenY > getHeight() + 50)
                    continue;
                AffineTransform oldTransform = g2d.getTransform();
                g2d.translate(screenX, screenY);
                g2d.rotate(Math.toRadians(p.angle));
                if (p.type.equals("arrow")) {
                    g2d.setColor(new Color(0x8B4513));
                    g2d.fillRect(-10, -1, 20, 2);
                    g2d.setColor(Color.GRAY);
                    g2d.fillPolygon(new int[] { 10, 10, 15 }, new int[] { -3, 3, 0 }, 3);
                    g2d.setColor(Color.WHITE);
                    g2d.fillPolygon(new int[] { -10, -10, -15 }, new int[] { -3, 3, 0 }, 3);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(-40, -1, 30, 2);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                } else if (p.type.equals("magic_ball")) {
                    g2d.setColor(new Color(0x9C27B0));
                    g2d.fillOval(-6, -6, 12, 12);
                    g2d.setColor(new Color(0xE1BEE7));
                    g2d.fillOval(-3, -3, 6, 6);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                    g2d.setColor(new Color(0xAB47BC));
                    for (int i = 1; i <= 3; i++) {
                        g2d.fillOval(-6 - (i * 8), -6 + (i), 12 - (i * 2), 12 - (i * 2));
                    }
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                }
                g2d.setTransform(oldTransform);
            }
        }
    }

    private int countMyTurrets() {
        int count = 0;
        synchronized (turrets) {
            for (TurretDisplay t : turrets) {
                if (t.ownerId == myPlayerId) {
                    count++;
                }
            }
        }
        return count;
    }

    static class ProjectileDisplay {
        int id;
        String type;
        double x, y;
        double angle;
    }

    static class TurretDisplay {
        boolean isMine;
        int id;
        double x, y;
        double angle;
        int ownerId;

        // ➕ 新增砲台血量
        int currentHealth;
        int maxHealth;

        long lastHitTime = 0;
        boolean wasJustHit = false;

        // ➕ 新增強化狀態
        boolean isBoosted = false;
    }

    // 新增：補包
    static class HealthPackDisplay {
        int id;
        double x, y;
        int imageIndex;
    }
}
