package com.jrds.app;

import com.jrds.behavior.BiteAttackBehavior;
import com.jrds.behavior.CollisionBehavior;
import com.jrds.behavior.FoundTreasureBehavior;
import com.jrds.behavior.HealthBehavior;
import com.jrds.behavior.HealthRegenBehavior;
import com.jrds.behavior.MeleeBehavior;
import com.jrds.behavior.MovementBehaviorIJKL;
import com.jrds.behavior.MovementBehaviorWASD;
import com.jrds.behavior.PoisonBehavior;
import com.jrds.behavior.ShootingBehavior;
import com.jrds.behavior.SpitAttackBehavior;
import com.jrds.controller.GameSceneController;
import com.jrds.core.Bullet;
import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.BossEntity;
import com.jrds.entity.GameSceneEntityMonster;
import com.jrds.entity.GameSceneEntityPlayer;
import com.jrds.entity.Portal;
import com.jrds.entity.TreasureChest;
import com.jrds.map.GameRoom;
import com.jrds.render.GameSceneRenderer;
import com.jrds.save.PlayerCharacterManager;
import com.jrds.save.PlayerSaveData;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import java.util.Iterator;

// int RecievedPlayerCount = 0;

/**
 * 游戏场景应用 - 单房间游戏场景
 * 用于展示单个房间内的实体和交互
 * 初期功能：渲染一个简单实体并在控制台打印位置信息//还要更新实现游戏内循环，渲染和控制分离
 * muqiansh目前设置的游戏循环结束标志：玩家坐标到达窗口最右方
 */
public class GameSceneApp {

    // 窗口尺寸
    private static final double WINDOW_WIDTH = 1024;
    private static final double WINDOW_HEIGHT = 650;
    private static final double WIN_X_THRESHOLD = WINDOW_WIDTH - 50; // 胜利判断阈值

    // 静态传参判断游戏模式
    // 传参判断角色信息？
    // privite CharacterSelectionScene CharacterData;
    // 可变量
    private Stage primaryStage;
    private Stage NextStage;
    private int roomId;

    private int RecievedPlayerCount = 0;

    // 地牢场景引用 - 单例，通关返回时复用同一实例
    private DungeonTestApp dungeonApp;

    // 当前房间类型 - 决定胜利条件
    private GameRoom.RoomType currentRoomType;

    // 战斗房间：需要击杀的怪物总数（用于判断是否全部击杀）
    private int totalMonsterCount = 0;
    // 战斗房间：怪物波次管理
    private int monsterWave = 0;
    private int maxWaves = 3; // 战斗房间共3波怪物
    private boolean waveCleared = false;

    // 核心组件
    private Canvas canvas;
    private GraphicsContext gc;
    private GameSceneController controller1, controller2;
    private GameSceneRenderer renderer;
    private GameSceneEntityPlayer player1, player2;

    // 角色动画帧（直接在循环中轮播）
    // 玩家1行走帧 (01~06循环)
    private Image[] player1WalkFrames = new Image[6];
    private Image player1StandFrame = null;
    private int player1FrameIndex = 0;
    private double player1FrameTimer = 0;
    private static final double WALK_FRAME_INTERVAL = 0.1; // 0.1秒/帧

    // 玩家2行走帧
    private Image[] player2WalkFrames = new Image[6];
    private Image player2StandFrame = null;
    private int player2FrameIndex = 0;
    private double player2FrameTimer = 0;

    // 实体列表
    private ArrayList<GameSceneEntityMonster> monsters = new ArrayList<>();

    // 宝箱实体（宝箱房间使用）
    private TreasureChest treasureChest = null;

    // Boss实体（Boss房间使用）
    private BossEntity boss = null;

    // 传送门实体（通关后生成）
    private Portal portal = null;
    private boolean victoryTriggered = false;

    // 玩家状态持久化
    private PlayerSaveData playerSaveData = new PlayerSaveData();

    // 计时器
    private double monsterSpawnTimer = 0;

    // 游戏循环
    private AnimationTimer gameLoop;
    private boolean gameRunning = true;
    private long lastUpdateTime = 0;

    // 输入状态管理
    // 两个玩家共享了同一个 keysPressed Map，但按键映射逻辑未正确隔离
    // 据此按键映射分离
    private Map<KeyCode, Boolean> keysPressed1 = new HashMap<>();
    private Map<KeyCode, Boolean> keysPressed2 = new HashMap<>(); // 玩家2专用按键映射

    // @Override//像DungeonTestApp测试一样，要把主类设置为一个scene而不是一个独立启动类
    public void GameSceneApp(Stage primaryStage, DungeonTestApp dungeonApp, int PlayerCount, int roomId) {

        this.dungeonApp = dungeonApp; // 保存单例引用
        RecievedPlayerCount = PlayerCount;
        this.roomId = roomId;

        // 获取当前房间类型（决定胜利条件和怪物生成）
        GameRoom currentGameRoom = dungeonApp.getDungeonManager().getRoom(roomId);
        if (currentGameRoom != null) {
            currentRoomType = currentGameRoom.getType();
        } else {
            currentRoomType = GameRoom.RoomType.COMBAT; // 默认战斗房间
        }

        System.out.println("========================================");
        System.out.println("[GameScene] 启动游戏场景");
        System.out.println("[GameScene] 房间ID: " + roomId + "，房间类型: " + currentRoomType);
        System.out.println("========================================");

        // 1. 创建画布和图形上下文
        canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        // 2. 创建玩家实体
        createPlayers(RecievedPlayerCount);
//废弃的实例玩家方式
        // GameSceneEntityPlayer player1 = new GameSceneEntityPlayer("Player1", 100,
        // 150);
        // player1.addBehavior(new MovementBehavior(keysPressed,
        // MovementBehavior.WASD));
        // players.add(player1);

        // 3. 创建控制器（处理输入和逻辑）
        if (RecievedPlayerCount == 1)
            controller1 = new GameSceneController(player1, keysPressed1, RecievedPlayerCount, monsters);
        if (RecievedPlayerCount == 2) {
            controller1 = new GameSceneController(player1, player2, keysPressed1, RecievedPlayerCount, monsters);
            // controller2 = new GameSceneController(player2, keysPressed);
        }
        System.out.println("[GameScene] 控制器已初始化");

        // 4. 创建渲染器
        renderer = new GameSceneRenderer(gc);
        System.out.println("[GameScene] 渲染器已初始化");

        // 根据房间类型初始化怪物
        if (currentRoomType == GameRoom.RoomType.SPAWN) {
            // 出生房间：不生成怪物
            System.out.println("[GameScene] 出生房间 - 无怪物，到达右方区域即可通关");
        } else if (currentRoomType == GameRoom.RoomType.COMBAT) {
            // 战斗房间：3波怪物
            maxWaves = 3;
            monsterWave = 1;
            spawnCombatWave();
            System.out.println("[GameScene] 战斗房间 - 第1波怪物已生成，共3波");
        } else if (currentRoomType == GameRoom.RoomType.BOSS) {
            // Boss房间：生成Boss实体
            boss = new BossEntity(512 - 150, 325 - 150); // 居中放置
            maxWaves = 1; // Boss房间只有1波（Boss本身）
            monsterWave = 1;
            System.out.println("[GameScene] Boss房间 - Boss实体已生成");
        } else if (currentRoomType == GameRoom.RoomType.TREASURE) {
            // 宝箱房间：创建宝箱实体在场景中央
            treasureChest = new TreasureChest(WINDOW_WIDTH / 2 - 24, WINDOW_HEIGHT / 2 - 20);
            System.out.println("[GameScene] 宝箱房间 - 宝箱已生成在场景中央");
        } else {
            // 其他房间（宝箱等）：生成少量怪物
            spawnMonster();
        }

        // 5. 设置场景布局
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        // 6. 设置键盘事件监听
        setupKeyboardHandlers(scene);

        // 7. 启动游戏循环（使用AnimationTimer实现高帧率）[8](@ref)
        startGameLoop();

        // 8. 设置舞台
        primaryStage.setTitle("游戏场景 - WASD移动，到达右侧胜利");
        primaryStage.setScene(scene);
        primaryStage.show();

        NextStage = primaryStage;
        this.roomId = roomId;

        System.out.println("[GameScene] 游戏场景已启动！");
        System.out.println("[GameScene] 使用WASD移动，到达X>" + WIN_X_THRESHOLD + "即胜利");
    }

    private void createPlayers(int PlayerCount) {
        PlayerCharacterManager manager = PlayerCharacterManager.getInstance();

        // 尝试加载存档
        boolean hasSave = playerSaveData.load();
        playerSaveData.setPlayerCount(PlayerCount);

        if (PlayerCount == 1) {
            // ====== 单人模式：创建1个玩家 ======
            PlayerCharacterManager.CharacterInfo info1 = manager.getPlayer1Character();
            player1 = new GameSceneEntityPlayer("Player1", 75, 300, info1);

            // 1. 挂载基础组件 - 根据角色类型设置血量上限
            int p1MaxHP = getMaxHPForCharacter(info1, hasSave, playerSaveData.getPlayer1MaxHP());
            player1.addBehavior(new HealthBehavior(p1MaxHP));
            player1.addBehavior(new CollisionBehavior());

            // 2. 挂载移动组件
            player1.addBehavior(new MovementBehaviorWASD(keysPressed1));

            // 3. 根据角色选择挂载攻击组件
            if (info1 != null) {
                String name = info1.getName().toLowerCase();
                if (name.contains("assassin")) {
                    player1.addBehavior(new ShootingBehavior());
                } else if (name.contains("warrior")) {
                    player1.addBehavior(new MeleeBehavior(keysPressed1));
                }
            }

            // 4. 从存档恢复状态
            // 加载玩家1动画帧
            // loadPlayerFrames(1);
            if (hasSave) {
                player1.setHealth(playerSaveData.getPlayer1HP());
                if (playerSaveData.isPlayer1HasHealthRegen()) {
                    player1.addBehavior(new HealthRegenBehavior(10, 5.0));
                }
                System.out.println("[GameSceneApp] 从存档恢复玩家1状态: HP=" + playerSaveData.getPlayer1HP());
            }

            System.out.println("[GameSceneApp] 单人模式 - 玩家创建及组件装配完成: " + player1.getEntityName());

        } else if (PlayerCount == 2) {
            // ====== 双人模式：创建2个玩家 ======
            PlayerCharacterManager.CharacterInfo info1 = manager.getPlayer1Character();
            PlayerCharacterManager.CharacterInfo info2 = manager.getPlayer2Character();

            // --- 玩家1 初始化 ---
            player1 = new GameSceneEntityPlayer("Player1", 75, 300, info1);
            int p1MaxHP = getMaxHPForCharacter(info1, hasSave, playerSaveData.getPlayer1MaxHP());
            player1.addBehavior(new HealthBehavior(p1MaxHP));
            player1.addBehavior(new CollisionBehavior());
            player1.addBehavior(new MovementBehaviorWASD(keysPressed1));
            if (info1 != null) {
                String name = info1.getName().toLowerCase();
                if (name.contains("assassin"))
                    player1.addBehavior(new ShootingBehavior());
                else if (name.contains("warrior"))
                    player1.addBehavior(new MeleeBehavior(keysPressed1));
            }
            // 加载玩家1动画帧
            // loadPlayerFrames(1);
            if (hasSave) {
                player1.setHealth(playerSaveData.getPlayer1HP());
                if (playerSaveData.isPlayer1HasHealthRegen()) {
                    player1.addBehavior(new HealthRegenBehavior(10, 5.0));
                }
            }

            // --- 玩家2 初始化 ---
            player2 = new GameSceneEntityPlayer("Player2", 125, 300, info2);
            int p2MaxHP = getMaxHPForCharacter(info2, hasSave, playerSaveData.getPlayer2MaxHP());
            player2.addBehavior(new HealthBehavior(p2MaxHP));
            player2.addBehavior(new CollisionBehavior());
            player2.addBehavior(new MovementBehaviorIJKL(keysPressed1));
            if (info2 != null) {
                String name = info2.getName().toLowerCase();
                if (name.contains("assassin"))
                    player2.addBehavior(new ShootingBehavior());
                else if (name.contains("warrior"))
                    player2.addBehavior(new MeleeBehavior(keysPressed2, KeyCode.SEMICOLON)); // 玩家2使用;键
            }
            // 加载玩家2动画帧
            // loadPlayerFrames(2);
            if (hasSave) {
                player2.setHealth(playerSaveData.getPlayer2HP());
                if (playerSaveData.isPlayer2HasHealthRegen()) {
                    player2.addBehavior(new HealthRegenBehavior(10, 5.0));
                }
            }

            System.out.println("[GameSceneApp] 双人模式 - 玩家创建及组件装配完成");
        }
    }

    /**
     * 根据角色类型获取HP上限
     * 优先使用角色定义的HP上限，避免存档中其他角色HP覆盖当前角色
     * @param info 角色信息
     * @param hasSave 是否有存档
     * @param savedMaxHP 存档中的HP上限（仅作为备用）
     * @return 当前角色应有的HP上限
     */
    private int getMaxHPForCharacter(PlayerCharacterManager.CharacterInfo info, boolean hasSave, int savedMaxHP) {
        // 始终优先使用角色定义的HP上限
        if (info != null) {
            String name = info.getName().toLowerCase();
            if (name.contains("warrior"))
                return 150;  // 战士150HP
            if (name.contains("assassin"))
                return 80;   // 杀手80HP
        }
        return 100; // 默认HP上限
    }

    /**
     * 设置双人模式控制键位
     * 玩家1: WASD
     * 玩家2: IJKL (或者方向键)
     */
    private void setupDualPlayerControls() {
        System.out.println("[GameSceneApp] 双人模式控制键位:");
        System.out.println("  玩家1: W(上) A(左) S(下) D(右)");
        System.out.println("  玩家2: I(上) J(左) K(下) L(右)");
    }

    /**
     * 设置键盘事件处理器
     * 使用Map跟踪按键状态，支持同时按多个键[11](@ref)
     */
    private int ESC_count = 0;
    private boolean paused = false;
    private int pauseMenuSelection = 0; // 0=继续, 1=设置, 2=退出本关, 3=返回首页
    private static final int PAUSE_MENU_ITEMS = 4;

    private void setupKeyboardHandlers(Scene scene) {
        scene.setOnKeyPressed(e -> {
            // 暂停菜单导航
            if (paused) {
                switch (e.getCode()) {
                    case UP:
                    case W:
                        pauseMenuSelection = (pauseMenuSelection - 1 + PAUSE_MENU_ITEMS) % PAUSE_MENU_ITEMS;
                        renderPauseMenu();
                        break;
                    case DOWN:
                    case S:
                        pauseMenuSelection = (pauseMenuSelection + 1) % PAUSE_MENU_ITEMS;
                        renderPauseMenu();
                        break;
                    case ENTER:
                        handlePauseMenuSelect();
                        break;
                    case ESCAPE:
                        resumeGame();
                        break;
                }
                return;
            }

            // 更新玩家1的按键状态 (WASD + F)
            keysPressed1.put(e.getCode(), true);

            // 更新玩家2的按键状态 (IJKL + ;)
            keysPressed2.put(e.getCode(), true);

            // 按ESC 暂停游戏并显示菜单
            if (e.getCode() == KeyCode.ESCAPE) {
                pauseGame();
            }

            // 按P键调试：杀死全部怪物+Boss，生成传送门
            if (e.getCode() == KeyCode.P) {
                debugKillAllAndSpawnPortal();
            }

            // 按E键打开宝箱/进入传送门
            if (e.getCode() == KeyCode.E) {
                // 优先检查传送门
                if (portal != null) {
                    tryEnterPortal();
                }
                // 其次检查宝箱
                if (treasureChest != null && !treasureChest.isOpened()) {
                    tryOpenTreasureChest();
                }
            }
        });

        scene.setOnKeyReleased(e -> {
            keysPressed1.put(e.getCode(), false);
            keysPressed2.put(e.getCode(), false);
        });
    }

    /**
     * 暂停游戏
     */
    private void pauseGame() {
        paused = true;
        gameRunning = false;
        pauseMenuSelection = 0;
        renderPauseMenu();
        System.out.println("[GameScene] 游戏已暂停");
    }

    /**
     * 恢复游戏
     */
    private void resumeGame() {
        paused = false;
        gameRunning = true;
        lastUpdateTime = 0; // 重置时间防止大跳跃
        gameLoop.start();
        System.out.println("[GameScene] 游戏已继续");
    }

    /**
     * 处理暂停菜单选择
     */
    private void handlePauseMenuSelect() {
        switch (pauseMenuSelection) {
            case 0: // 继续游戏
                resumeGame();
                break;
            case 1: // 设置（暂不实现）
                System.out.println("[PauseMenu] 设置功能暂未实现");
                break;
            case 2: // 退出本关（不通关，不解锁房间）
                exitCurrentLevel();
                break;
            case 3: // 返回首页
                returnToMainMenu();
                break;
        }
    }

    /**
     * 退出本关 - 不通关，不解锁房间，返回地牢选择
     */
    private void exitCurrentLevel() {
        gameRunning = false;
        if (gameLoop != null)
            gameLoop.stop();
        paused = false;
        System.out.println("[PauseMenu] 退出本关，返回地牢选择（不通关，不解锁房间）");
        if (dungeonApp != null) {
            dungeonApp.showDungeonScene();
        } else {
            System.err.println("[PauseMenu] 错误：dungeonApp 为 null，无法返回地牢");
        }
    }

    /**
     * 返回首页 - 替换primaryStage的Scene为主菜单
     */
    private void returnToMainMenu() {
        gameRunning = false;
        if (gameLoop != null)
            gameLoop.stop();
        paused = false;

        // 确保 primaryStage 不为 null
        Stage stage = this.primaryStage;
        if (stage == null && dungeonApp != null) {
            stage = dungeonApp.getPrimaryStage();
        }
        if (stage == null) {
            System.err.println("[PauseMenu] 错误：primaryStage 为 null，无法返回主菜单");
            return;
        }

        System.out.println("[PauseMenu] 返回主菜单");
        Scene menuScene = Menu.getMainMenuScene(stage);
        stage.setScene(menuScene);
        stage.setTitle("ROGUELIKE DUNGEON SHOOTER");
        stage.setResizable(false);
    }

    /**
     * 渲染暂停菜单
     */
    private void renderPauseMenu() {
        if (gc == null)
            return;

        // 半透明遮罩
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        double centerX = WINDOW_WIDTH / 2;
        double startY = 180;

        // 标题
        gc.setFill(Color.rgb(255, 255, 255 ));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 36));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("游戏暂停", centerX, startY);

        // 菜单项
        String[] items = { "Continue", "Settings", "Exit Level", "Main Menu" };
        double itemY = startY + 70;

        for (int i = 0; i < items.length; i++) {
            double y = itemY + i * 55;
            boolean selected = (i == pauseMenuSelection);

            // 选中背景
            if (selected) {
                gc.setFill(Color.rgb(80, 60, 120, 0.6));
                gc.fillRoundRect(centerX - 130, y - 22, 260, 44, 8, 8);
                gc.setStroke(Color.rgb(180, 140, 255));
                gc.setLineWidth(2);
                gc.strokeRoundRect(centerX - 130, y - 22, 260, 44, 8, 8);
            }

            // 文字
            gc.setFill(selected ? Color.rgb(255, 220, 100) : Color.rgb(180, 180, 200));
            gc.setFont(javafx.scene.text.Font.font("Arial",
                    selected ? javafx.scene.text.FontWeight.BOLD : javafx.scene.text.FontWeight.NORMAL, 22));
            gc.fillText(items[i], centerX, y + 6);
        }

        // 提示
        gc.setFill(Color.rgb(120, 120, 140));
        gc.setFont(javafx.scene.text.Font.font("Arial", 13));
        gc.fillText("W/S or Up/Down to select, Enter to confirm, ESC to resume", centerX,
                itemY + items.length * 55 + 30);
    }

    /**
     * 调试方法：按P键杀死全部怪物+Boss，生成传送门
     */
     private void debugKillAllAndSpawnPortal() {
        System.out.println("[DEBUG-P] 执行调试：杀死全部怪物+Boss，解锁所有房间，返回地牢选择");

        // 杀死所有怪物
        for (GameSceneEntityMonster monster : monsters) {
            monster.setActive(false);
        }
        monsters.clear();

        // 杀死Boss
        if (boss != null) {
            boss.setActive(false);
            boss = null;
        }

        // 清除所有子弹
        if (player1 != null) {
            ShootingBehavior sb = player1.getBehavior(ShootingBehavior.class);
            if (sb != null) sb.getBullets().clear();
        }
        if (player2 != null) {
            ShootingBehavior sb = player2.getBehavior(ShootingBehavior.class);
            if (sb != null) sb.getBullets().clear();
        }

        // 保存玩家状态
        playerSaveData.captureFromPlayers(player1, player2);
        playerSaveData.save();

        // 停止游戏循环
        gameRunning = false;
        if (gameLoop != null) gameLoop.stop();

        // 解锁所有房间并返回地牢选择
        if (dungeonApp != null) {
            dungeonApp.debugUnlockAllRooms();
            dungeonApp.returnFromGameScene(roomId);
        }
    }

    /**
     * 启动游戏循环 - 使用AnimationTimer
     * 这是JavaFX提供的高帧率动画循环组件，每帧自动调用handle方法[8](@ref)
     */
    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!gameRunning)
                    return;

                // 计算帧时间差（增量时间dt）
                if (lastUpdateTime == 0) {
                    lastUpdateTime = now;
                    return;
                }

                double deltaTime = (now - lastUpdateTime) / 1_000_000_000.0; // 纳秒转秒
                lastUpdateTime = now;

                // 限制deltaTime防止卡顿时的大跳跃
                if (deltaTime > 0.1)
                    deltaTime = 0.1;

                // 执行游戏循环的三个核心步骤：更新游戏状态、渲染帧、检查胜利条件
                // 更新游戏状态
                updateGameState(deltaTime);
                renderFrame();
                checkWinCondition();
            }
        };

        gameLoop.start();
        System.out.println("[GameScene] 游戏循环已启动（AnimationTimer）");
    }

    /**
     * 更新游戏状态 - 调用控制层
     */
    private void updateGameState(double deltaTime) {
        if (RecievedPlayerCount == 1)
            controller1.update1(deltaTime);
        else if (RecievedPlayerCount == 2)
            controller1.update2(deltaTime);

        // 更新角色动画状态
        updateCharacterAnimations(deltaTime);

        // 更新怪物
        Iterator<GameSceneEntityMonster> it = monsters.iterator();
        while (it.hasNext()) {
            GameSceneEntityMonster m = it.next();
            m.update(deltaTime);
            if (m.isMarkedForRemoval()) {
                it.remove();
            }
        }

        // 怪物生成（根据房间类型）
        if (currentRoomType == GameRoom.RoomType.TREASURE) {
            // 宝箱房间：不生成怪物，由宝箱实体处理
        } else if (currentRoomType != GameRoom.RoomType.COMBAT && currentRoomType != GameRoom.RoomType.BOSS) {
            // 其他非战斗房间：定时生成少量怪物
            monsterSpawnTimer += deltaTime;
            if (monsterSpawnTimer > 8.0) {
                spawnMonster();
                monsterSpawnTimer = 0;
            }
        }
        // COMBAT和BOSS房间由波次系统管理，不使用定时生成

        // 战斗房间：检查波次推进
        if ((currentRoomType == GameRoom.RoomType.COMBAT || currentRoomType == GameRoom.RoomType.BOSS)
                && monsters.isEmpty() && monsterWave > 0 && monsterWave < maxWaves && !waveCleared) {
            // 当前波次怪物全部击杀，进入下一波
            monsterWave++;
            System.out.println("[GameScene] 第 " + (monsterWave - 1) + " 波怪物已清除，生成第 " + monsterWave + " 波");
            spawnCombatWave();
        }

        // 碰撞检测：子弹 vs 怪物
        checkBulletMonsterCollisions();

        // 碰撞检测：近战攻击/技能 vs 怪物
        checkMeleeCollisions();

        // 碰撞检测：怪物攻击 vs 玩家
        checkMonsterAttacks();

        // Boss更新：锁定最近玩家
        if (boss != null && boss.isActive()) {
            GameSceneEntityPlayer nearestPlayer = findNearestPlayer(boss);
            boss.setTargetPlayer(nearestPlayer);
            // 构建玩家列表传递给Boss
            List<GameSceneEntityPlayer> playerList = new ArrayList<>();
            if (player1 != null) playerList.add(player1);
            if (player2 != null) playerList.add(player2);
            boss.setAllPlayers(playerList); // 设置所有玩家列表
            boss.update(deltaTime);
            checkBossVenomCollisions();
            checkBulletBossCollisions();
        }

        // 自动更新玩家攻击方向（跟随最近敌人/Boss）
        updatePlayerAttackDirections();

        // 传送门动画更新
        if (portal != null) {
            portal.updateAnimation(deltaTime);
            checkPortalProximity();
        }

        // 宝箱房间：检测玩家靠近宝箱
        if (currentRoomType == GameRoom.RoomType.TREASURE && treasureChest != null && !treasureChest.isOpened()) {
            checkTreasureChestProximity();
        }
    }

    /**
     * 更新角色动画状态（直接在循环中轮播帧）
     * 战士行走：01~06 循环播放，每帧0.1秒
     * 待机：显示 stand 帧
     */
    private void updateCharacterAnimations(double deltaTime) {
        // 玩家1动画更新
        if (player1 != null) {
            MovementBehaviorWASD move1 = player1.getBehavior(MovementBehaviorWASD.class);
            double dx = (move1 != null) ? move1.getLastDx() : 0;
            double dy = (move1 != null) ? move1.getLastDy() : 0;
            boolean isMoving = (dx != 0 || dy != 0);
            updatePlayerWalkFrame(1, isMoving, deltaTime);
        }

        // 玩家2动画更新
        if (player2 != null) {
            MovementBehaviorIJKL move2 = player2.getBehavior(MovementBehaviorIJKL.class);
            double dx = (move2 != null) ? move2.getLastDx() : 0;
            double dy = (move2 != null) ? move2.getLastDy() : 0;
            boolean isMoving = (dx != 0 || dy != 0);
            updatePlayerWalkFrame(2, isMoving, deltaTime);
        }
    }

    /**
     * 更新玩家行走帧（轮播）
     * @param playerNum 玩家编号 1或2
     * @param isMoving 是否在移动
     * @param deltaTime 帧间隔时间（秒）
     */
    private void updatePlayerWalkFrame(int playerNum, boolean isMoving, double deltaTime) {
        if (playerNum == 1) {
            if (isMoving) {
                player1FrameTimer += deltaTime;
                if (player1FrameTimer >= WALK_FRAME_INTERVAL) {
                    player1FrameTimer = 0;
                    player1FrameIndex = (player1FrameIndex + 1) % player1WalkFrames.length;
                }
            } else {
                player1FrameTimer = 0;
                player1FrameIndex = 0; // 待机时回到首帧
            }
        } else if (playerNum == 2) {
            if (isMoving) {
                player2FrameTimer += deltaTime;
                if (player2FrameTimer >= WALK_FRAME_INTERVAL) {
                    player2FrameTimer = 0;
                    player2FrameIndex = (player2FrameIndex + 1) % player2WalkFrames.length;
                }
            } else {
                player2FrameTimer = 0;
                player2FrameIndex = 0;
            }
        }
    }

    /**
     * 获取玩家当前应该显示的帧
     * @param playerNum 玩家编号 1或2
     * @param isMoving 是否在移动
     * @return 当前帧图片
     */
    public Image getCurrentPlayerFrame(int playerNum, boolean isMoving) {
        if (playerNum == 1) {
            if (isMoving) {
                Image[] frames = player1WalkFrames;
                if (frames != null && frames[player1FrameIndex] != null) {
                    return frames[player1FrameIndex];
                }
            } else {
                return player1StandFrame;
            }
        } else if (playerNum == 2) {
            if (isMoving) {
                Image[] frames = player2WalkFrames;
                if (frames != null && frames[player2FrameIndex] != null) {
                    return frames[player2FrameIndex];
                }
            } else {
                return player2StandFrame;
            }
        }
        return null;
    }

    // /**
    //  * 加载玩家行走/待机帧（懒加载）
    //  * @param playerNum 玩家编号 1或2
    //  */
    // private void loadPlayerFrames(int playerNum) {
    //     String prefix = "file:images/warrior/";
    //     if (playerNum == 1) {
    //         if (player1WalkFrames[0] == null) {
    //             for (int i = 0; i < 6; i++) {
    //                 String num = String.format("%02d", i + 1);
    //                 try {
    //                     player1WalkFrames[i] = new Image(prefix + num + ".png");
    //                 } catch (Exception e) {
    //                     System.err.println("[Anim] 玩家1行走帧" + num + "加载失败");
    //                 }
    //             }
    //         }
    //         if (player1StandFrame == null) {
    //             try {
    //                 player1StandFrame = new Image(prefix + "warrior_stand_1.png");
    //             } catch (Exception e) {
    //                 System.err.println("[Anim] 玩家1待机帧加载失败");
    //             }
    //         }
    //     } else if (playerNum == 2) {
    //         if (player2WalkFrames[0] == null) {
    //             for (int i = 0; i < 6; i++) {
    //                 String num = String.format("%02d", i + 1);
    //                 try {
    //                     player2WalkFrames[i] = new Image(prefix + num + ".png");
    //                 } catch (Exception e) {
    //                     System.err.println("[Anim] 玩家2行走帧" + num + "加载失败");
    //                 }
    //             }
    //         }
    //         if (player2StandFrame == null) {
    //             try {
    //                 player2StandFrame = new Image(prefix + "warrior_stand_1.png");
    //             } catch (Exception e) {
    //                 System.err.println("[Anim] 玩家2待机帧加载失败");
    //             }
    //         }
    //     }
    // }

    /**
     * 自动更新所有玩家的攻击方向
     * 攻击方向指向最近的敌人（怪物或Boss）
     */
    private void updatePlayerAttackDirections() {
        // 更新玩家1
        if (player1 != null && player1.isAlive()) {
            updatePlayerAttackDirection(player1);
        }
        // 更新玩家2
        if (player2 != null && player2.isAlive()) {
            updatePlayerAttackDirection(player2);
        }
    }

    /**
     * 更新单个玩家的攻击方向
     */
    private void updatePlayerAttackDirection(GameSceneEntityPlayer player) {
        double px = player.getX() + player.getWidth() / 2;
        double py = player.getY() + player.getHeight() / 2;
        double nearestDist = Double.MAX_VALUE;
        double nearestDx = 1; // 默认向右
        double nearestDy = 0;

        // 找最近的怪物
        for (GameSceneEntityMonster monster : monsters) {
            if (!monster.isActive()) continue;
            double mx = monster.getX() + monster.getWidth() / 2;
            double my = monster.getY() + monster.getHeight() / 2;
            double dx = mx - px;
            double dy = my - py;
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearestDx = dx / dist;
                nearestDy = dy / dist;
            }
        }

        // 找最近的Boss
        if (boss != null && boss.isActive()) {
            double bx = boss.getX() + boss.getWidth() / 2;
            double by = boss.getY() + boss.getHeight() / 2;
            double dx = bx - px;
            double dy = by - py;
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearestDx = dx / dist;
                nearestDy = dy / dist;
            }
        }

        // 更新玩家攻击方向
        player.setAttackDirection(nearestDx, nearestDy);
    }

    /**
     * 找到距离指定实体最近的存活玩家
     * 用于Boss锁定最近玩家
     */
    private GameSceneEntityPlayer findNearestPlayer(Entity entity) {
        GameSceneEntityPlayer nearest = null;
        double nearestDist = Double.MAX_VALUE;

        // 构建玩家列表
        List<GameSceneEntityPlayer> playerList = new ArrayList<>();
        if (player1 != null) playerList.add(player1);
        if (player2 != null) playerList.add(player2);

        for (GameSceneEntityPlayer player : playerList) {
            if (player == null || !player.isAlive()) continue;

            double px = player.getX() + player.getWidth() / 2;
            double py = player.getY() + player.getHeight() / 2;
            double ex = entity.getX() + entity.getWidth() / 2;
            double ey = entity.getY() + entity.getHeight() / 2;

            double dx = px - ex;
            double dy = py - ey;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = player;
            }
        }

        return nearest;
    }

    /**
     * 检查怪物的攻击检测
     */
    private void checkMonsterAttacks() {
        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null)
            players.add(player1);
        if (player2 != null)
            players.add(player2);

        for (GameSceneEntityMonster monster : monsters) {
            if (!monster.isActive())
                continue;

            // 1. 检查撕咬攻击 (BiteAttackBehavior)
            BiteAttackBehavior bite = monster.getBehavior(BiteAttackBehavior.class);
            if (bite != null && bite.isAttacking() && !bite.hasDamaged()) {
                double mx = monster.getX() + monster.getWidth() / 2;
                double my = monster.getY() + monster.getHeight() / 2;
                double r = bite.getRadius();
                double angleRange = bite.getAngleRange();

                // 使用怪物的攻击方向向量计算基准角度
                double baseAngle = Math.toDegrees(Math.atan2(monster.getAttackDy(), monster.getAttackDx()));
                if (baseAngle < 0)
                    baseAngle += 360;

                boolean hitAnyone = false;
                for (GameSceneEntityPlayer player : players) {
                    if (!player.isAlive())
                        continue;

                    double px = player.getX() + player.getWidth() / 2;
                    double py = player.getY() + player.getHeight() / 2;

                    double dx = px - mx;
                    double dy = py - my;
                    double dist = Math.sqrt(dx * dx + dy * dy);

                    if (dist <= r) {
                        double angle = Math.toDegrees(Math.atan2(dy, dx));
                        if (angle < 0)
                            angle += 360;

                        // 检查是否在扇形范围内
                        double diff = Math.abs(angle - baseAngle);
                        if (diff > 180)
                            diff = 360 - diff;

                        if (diff <= angleRange / 2) {
                            HealthBehavior hb = player.getBehavior(HealthBehavior.class);
                            if (hb != null) {
                                hb.takeDamage(bite.getDamage());
                                hitAnyone = true;
                            }
                        }
                    }
                }
                if (hitAnyone) {
                    bite.setHasDamaged(true); // 本轮攻击已造成伤害，不再重复计算
                }
            }

            // 2. 检查毒液喷射 (SpitAttackBehavior)
            SpitAttackBehavior spit = monster.getBehavior(SpitAttackBehavior.class);
            if (spit != null) {
                for (SpitAttackBehavior.VenomBullet bullet : spit.getBullets()) {
                    if (!bullet.isActive())
                        continue;

                    for (GameSceneEntityPlayer player : players) {
                        if (!player.isAlive())
                            continue;

                        CollisionBehavior playerCB = player.getBehavior(CollisionBehavior.class);
                        if (playerCB != null && bullet.getCollisionBox().getBoundsInLocal().intersects(
                                playerCB.getCollisionBox().getBoundsInLocal())) {

                            // 造成伤害
                            HealthBehavior hb = player.getBehavior(HealthBehavior.class);
                            if (hb != null) {
                                hb.takeDamage(bullet.getDamage());
                            }

                            // 施加中毒效果
                            if (player.getBehavior(PoisonBehavior.class) == null) {
                                player.addBehavior(new PoisonBehavior());
                            }

                            bullet.markForRemoval();
                            break;
                        }
                    }
                }
            }
        }
    }

    /**
     * Boss毒液子弹碰撞检测 - 命中玩家附带中毒效果
     */
    private void checkBossVenomCollisions() {
        if (boss == null)
            return;

        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null && player1.isAlive())
            players.add(player1);
        if (player2 != null && player2.isAlive())
            players.add(player2);

        for (BossEntity.BossVenomBullet bullet : boss.getVenomBullets()) {
            if (!bullet.isActive())
                continue;

            for (GameSceneEntityPlayer player : players) {
                CollisionBehavior playerCB = player.getBehavior(CollisionBehavior.class);
                if (playerCB != null && bullet.getCollisionBox().getBoundsInLocal().intersects(
                        playerCB.getCollisionBox().getBoundsInLocal())) {

                    HealthBehavior hb = player.getBehavior(HealthBehavior.class);
                    if (hb != null) {
                        hb.takeDamage(bullet.getDamage());
                    }

                    // 附带中毒效果（8秒）
                    if (player.getBehavior(PoisonBehavior.class) == null) {
                        player.addBehavior(new PoisonBehavior(8.0));
                    }

                    bullet.markForRemoval();
                    break;
                }
            }
        }
    }

    /**
     * 玩家子弹/近战 vs Boss碰撞检测
     */
    private void checkBulletBossCollisions() {
        if (boss == null || !boss.isActive())
            return;

        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null)
            players.add(player1);
        if (player2 != null)
            players.add(player2);

        // 子弹 vs Boss
        for (GameSceneEntityPlayer player : players) {
            for (IBehavior behavior : player.getBehaviors()) {
                if (behavior instanceof ShootingBehavior && behavior.isActive()) {
                    List<Bullet> bullets = ((ShootingBehavior) behavior).getBullets();
                    for (Bullet bullet : bullets) {
                        if (!bullet.isActive())
                            continue;

                        javafx.scene.shape.Rectangle bossBox = new javafx.scene.shape.Rectangle(
                                boss.getX(), boss.getY(), boss.getWidth(), boss.getHeight());
                        if (bullet.getCollisionBox().getBoundsInLocal().intersects(
                                bossBox.getBoundsInLocal())) {
                            boss.takeDamage(bullet.getDamage());
                            bullet.markForRemoval();
                            break;
                        }
                    }
                }

                // 近战 vs Boss
                if (behavior instanceof MeleeBehavior && behavior.isActive()) {
                    MeleeBehavior melee = (MeleeBehavior) behavior;
                    if (melee.isAttacking() && !melee.hasDamaged()) {
                        double cx = melee.getAttackCenterX();
                        double cy = melee.getAttackCenterY();
                        double r = melee.getAttackRadius();
                        double adx = player.getAttackDx();
                        double ady = player.getAttackDy();
                        double baseAngle = Math.toDegrees(Math.atan2(ady, adx));
                        if (baseAngle < 0)
                            baseAngle += 360;

                        double bmx = boss.getX() + boss.getWidth() / 2;
                        double bmy = boss.getY() + boss.getHeight() / 2;
                        double dx = bmx - cx;
                        double dy = bmy - cy;
                        double distSq = dx * dx + dy * dy;

                        if (distSq < Math.pow(r + 50, 2)) {
                            double angle = Math.toDegrees(Math.atan2(dy, dx));
                            if (angle < 0)
                                angle += 360;
                            double diff = Math.abs(angle - baseAngle);
                            if (diff > 180)
                                diff = 360 - diff;
                            if (diff <= 60) {
                                boss.takeDamage(20);
                                melee.setHasDamaged(true);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 检查近战攻击和技能的碰撞
     */
    private void checkMeleeCollisions() {
        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null)
            players.add(player1);
        if (player2 != null)
            players.add(player2);

        for (GameSceneEntityPlayer player : players) {
            for (IBehavior behavior : player.getBehaviors()) {
                if (behavior instanceof MeleeBehavior && behavior.isActive()) {
                    MeleeBehavior melee = (MeleeBehavior) behavior;

                    // 1. 普通近战攻击 (扇形范围，基于攻击方向向量)
                    if (melee.isAttacking() && !melee.hasDamaged()) {
                        double cx = melee.getAttackCenterX();
                        double cy = melee.getAttackCenterY();
                        double r = melee.getAttackRadius();

                        // 获取玩家的攻击方向向量
                        double adx = player.getAttackDx();
                        double ady = player.getAttackDy();
                        double baseAngle = Math.toDegrees(Math.atan2(ady, adx));
                        if (baseAngle < 0)
                            baseAngle += 360;

                        double sectorAngle = 120.0; // 玩家近战攻击范围120度

                        boolean hitAnyone = false;
                        for (GameSceneEntityMonster monster : monsters) {
                            if (!monster.isActive())
                                continue;

                            double mx = monster.getX() + monster.getWidth() / 2;
                            double my = monster.getY() + monster.getHeight() / 2;

                            double dx = mx - cx;
                            double dy = my - cy;
                            double distSq = dx * dx + dy * dy;

                            if (distSq < Math.pow(r + 20, 2)) {
                                double angle = Math.toDegrees(Math.atan2(dy, dx));
                                if (angle < 0)
                                    angle += 360;

                                double diff = Math.abs(angle - baseAngle);
                                if (diff > 180)
                                    diff = 360 - diff;

                                if (diff <= sectorAngle / 2) {
                                    monster.takeDamage(20);
                                    hitAnyone = true;
                                }
                            }
                        }
                        if (hitAnyone) {
                            melee.setHasDamaged(true);
                        }
                    }

                    // 2. 冲刺特殊技能 (长条矩形范围)
                    if (melee.isSkillActive()) {
                        javafx.scene.shape.Rectangle dashRect = melee.getDashRect();
                        if (dashRect != null) {
                            // 冲刺矩形坐标（世界坐标）
                            double dashX = dashRect.getX();
                            double dashY = dashRect.getY();
                            double dashW = dashRect.getWidth();
                            double dashH = dashRect.getHeight();

                            // 对怪物造成50伤害
                            for (GameSceneEntityMonster monster : monsters) {
                                if (!monster.isActive())
                                    continue;

                                CollisionBehavior monsterCB = monster.getBehavior(CollisionBehavior.class);
                                if (monsterCB != null) {
                                    Rectangle monsterBox = monsterCB.getCollisionBox();
                                    // AABB碰撞检测
                                    if (dashX < monsterBox.getX() + monsterBox.getWidth() &&
                                        dashX + dashW > monsterBox.getX() &&
                                        dashY < monsterBox.getY() + monsterBox.getHeight() &&
                                        dashY + dashH > monsterBox.getY()) {
                                        monster.takeDamage(50); // 技能造成50伤害
                                    }
                                }
                            }
                            // 对Boss造成75伤害（碰撞箱250x250）
                            if (boss != null && boss.isActive()) {
                                Rectangle bossCollision = boss.getCollisionBox();
                                if (bossCollision != null) {
                                    // AABB碰撞检测
                                    if (dashX < bossCollision.getX() + bossCollision.getWidth() &&
                                        dashX + dashW > bossCollision.getX() &&
                                        dashY < bossCollision.getY() + bossCollision.getHeight() &&
                                        dashY + dashH > bossCollision.getY()) {
                                        boss.takeDamage(75); // 冲刺对Boss造成75伤害
                                        System.out.println("[Dash] 冲刺命中Boss！造成75伤害");
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 检查子弹与怪物的碰撞
     */
    private void checkBulletMonsterCollisions() {
        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null)
            players.add(player1);
        if (player2 != null)
            players.add(player2);

        for (GameSceneEntityPlayer player : players) {
            for (IBehavior behavior : player.getBehaviors()) {
                if (behavior instanceof ShootingBehavior && behavior.isActive()) {
                    List<Bullet> bullets = ((ShootingBehavior) behavior).getBullets();
                    for (Bullet bullet : bullets) {
                        if (!bullet.isActive())
                            continue;

                        for (GameSceneEntityMonster monster : monsters) {
                            if (!monster.isActive())
                                continue;

                            // 使用 CollisionBehavior 进行碰撞检测
                            CollisionBehavior monsterCB = monster.getBehavior(CollisionBehavior.class);
                            if (monsterCB != null && bullet.getCollisionBox().getBoundsInLocal().intersects(
                                    monsterCB.getCollisionBox().getBoundsInLocal())) {

                                // 怪物受伤 (HealthBehavior 处理)
                                monster.takeDamage(bullet.getDamage());
                                // 子弹消失
                                bullet.markForRemoval();
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    private void spawnMonster() {
        GameSceneEntityMonster monster = new GameSceneEntityMonster("Enemy", 600 + Math.random() * 200,
                200 + Math.random() * 200, 50);

        // 随机加载攻击组件
        if (Math.random() > 0.5) {
            monster.addBehavior(new BiteAttackBehavior());
        } else {
            monster.addBehavior(new SpitAttackBehavior());
        }

        monsters.add(monster);
    }

    /**
     * 战斗房间波次怪物生成
     * 每波生成2-4个怪物，随波次增加
     */
    private void spawnCombatWave() {
        int count = 5 + monsterWave; // 第1波3个，第2波4个，第3波5个
        System.out.println("[GameScene] 生成第 " + monsterWave + " 波怪物，数量: " + count);

        for (int i = 0; i < count; i++) {
            GameSceneEntityMonster monster = new GameSceneEntityMonster(
                    "Wave" + monsterWave + "_Enemy" + (i + 1),
                    400 + Math.random() * 400,
                    100 + Math.random() * 400,
                    50 + monsterWave * 10 // 随波次增加血量
            );

            // 随机加载攻击组件
            if (Math.random() > 0.5) {
                monster.addBehavior(new BiteAttackBehavior());
            } else {
                monster.addBehavior(new SpitAttackBehavior());
            }

            monsters.add(monster);
        }

        totalMonsterCount += count;
    }

    /**
     * 渲染帧 - 调用渲染层（传入房间类型和波次信息）
     */
    private void renderFrame() {
        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null)
            players.add(player1);
        if (player2 != null)
            players.add(player2);

        renderer.render(players, monsters, currentRoomType, monsterWave, maxWaves, RecievedPlayerCount, treasureChest,
                boss, portal);
    }

    /**
     * 检测玩家是否靠近宝箱，挂载/移除发现宝箱状态组件
     */
    private void checkTreasureChestProximity() {
        if (treasureChest == null || treasureChest.isOpened())
            return;

        // 检测所有玩家
        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null && player1.isAlive())
            players.add(player1);
        if (player2 != null && player2.isAlive())
            players.add(player2);

        for (GameSceneEntityPlayer player : players) {
            boolean nearby = treasureChest.checkPlayerNearby(player);

            FoundTreasureBehavior found = player.getBehavior(FoundTreasureBehavior.class);
            if (nearby && found == null) {
                // 玩家靠近宝箱，挂载发现宝箱组件
                player.addBehavior(new FoundTreasureBehavior(treasureChest));
            } else if (!nearby && found != null) {
                // 玩家离开宝箱，移除组件
                player.removeBehavior(found);
            }
        }
    }

    /**
     * 打开宝箱（E键触发）
     */
    private void tryOpenTreasureChest() {
        if (treasureChest == null || treasureChest.isOpened())
            return;

        // 检测所有玩家
        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null && player1.isAlive())
            players.add(player1);
        if (player2 != null && player2.isAlive())
            players.add(player2);

        for (GameSceneEntityPlayer player : players) {
            if (treasureChest.checkPlayerNearby(player)) {
                treasureChest.open(player);
                break; // 一次只有一个玩家打开
            }
        }
    }

    /**
     * 检查胜利条件 - 根据房间类型判定
     * 
     * 初始房间(SPAWN)：玩家移动到房间右方区域时判定胜利
     * 战斗房间(COMBAT/BOSS)：击杀所有波次的怪物后判定胜利
     */
    private void checkWinCondition() {
        if (!gameRunning)
            return;
        if (victoryTriggered)
            return; // 已触发胜利则不再检查

        switch (currentRoomType) {
            case SPAWN:
                checkSpawnRoomWin();
                break;
            case COMBAT:// 向下继续走
            case BOSS:
                checkCombatRoomWin();
                break;
            case TREASURE:
                checkTreasureRoomWin();
                break;
            default:
                checkSpawnRoomWin();
                break;
        }
    }

    /**
     * 初始房间胜利条件：玩家到达窗口右方区域
     */
    private void checkSpawnRoomWin() {
        boolean p1Reached = player1 != null && player1.getX() >= WIN_X_THRESHOLD;
        boolean p2Reached = player2 != null && player2.getX() >= WIN_X_THRESHOLD;

        boolean won = (RecievedPlayerCount == 1 && p1Reached) ||
                (RecievedPlayerCount == 2 && p1Reached && p2Reached);

        if (won && !victoryTriggered) {
            victoryTriggered = true;
            System.out.println("[WinCheck] 初始房间: 玩家到达右方区域，自动保存返回");

            // 保存玩家状态
            playerSaveData.captureFromPlayers(player1, player2);
            playerSaveData.save();

            // 停止游戏循环
            gameRunning = false;
            if (gameLoop != null)
                gameLoop.stop();

            // 直接返回地牢
            if (dungeonApp != null) {
                dungeonApp.returnFromGameScene(roomId);
            }
        }
    }

    /**
     * 战斗房间胜利条件：击杀所有波次的所有怪物
     * Boss房间：击杀Boss
     */
    private void checkCombatRoomWin() {
        if (currentRoomType == GameRoom.RoomType.BOSS) {
            // Boss房间：Boss死亡即胜利
            if (boss != null && !boss.isActive() && !waveCleared) {
                waveCleared = true;
                triggerWin("Boss已被击杀！");
            }
        } else {
                     // 普通战斗房间：检查是否所有波次都已生成且怪物全部击杀
            boolean allWavesSpawned = monsterWave >= maxWaves;
            boolean noMonsters = monsters.isEmpty();
            // System.out.println("[WinCheck-Combat] wave=" + monsterWave + "/" + maxWaves +
            //         ", monsters=" + monsters.size() + ", waveCleared=" + waveCleared);
            if (allWavesSpawned && noMonsters && !waveCleared) {
                waveCleared = true;
                System.out.println("[WinCheck] 战斗房间: 所有怪物已击杀，触发胜利");
                triggerWin("所有怪物已被击杀（共 " + maxWaves + " 波）");
            }
        }
    }

    /**
     * 宝箱房间胜利条件：打开宝箱即可
     */
    private void checkTreasureRoomWin() {
        if (treasureChest != null && treasureChest.isOpened() && !waveCleared) {
            waveCleared = true;
            triggerWin("宝箱已开启");
        }
    }

    /**
     * 触发胜利 - 生成传送门而非直接返回
     */
    private void triggerWin(String reason) {
        if (victoryTriggered)
            return; // 防止重复触发
        victoryTriggered = true;

        System.out.println("========================================");
        System.out.println("[胜利] " + reason + "！");
        System.out.println("[胜利] 传送门已生成，靠近按E键返回地牢");
        System.out.println("========================================");

        // 生成传送门在场景中央
        portal = new Portal(WINDOW_WIDTH / 2 - 30, WINDOW_HEIGHT / 2 - 40);

        // 调试：验证传送门是否生成
        System.out.println("[Portal-Debug] 传送门实例: " + (portal != null ? "已生成" : "NULL"));
        System.out.println("[Portal-Debug] 传送门位置: (" + portal.getX() + ", " + portal.getY() + ")");
        System.out.println("[Portal-Debug] 传送门尺寸: " + portal.getWidth() + "x" + portal.getHeight());
        System.out.println("[Portal-Debug] victoryTriggered=" + victoryTriggered);
    }

    /**
     * 通过传送门返回地牢 - 保存玩家状态
     */
    private void tryEnterPortal() {
        if (portal == null)
            return;

        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null && player1.isAlive())
            players.add(player1);
        if (player2 != null && player2.isAlive())
            players.add(player2);

        for (GameSceneEntityPlayer player : players) {
            if (portal.checkPlayerNearby(player)) {
                // 保存玩家状态
                playerSaveData.captureFromPlayers(player1, player2);
                playerSaveData.save();

                // 停止游戏循环
                gameRunning = false;
                gameLoop.stop();

                System.out.println("[传送门] 玩家进入传送门，返回地牢");
                System.out.println("[传送门] 房间ID: " + roomId + "，类型: " + currentRoomType);

                // 通过单例返回地牢场景
                dungeonApp.returnFromGameScene(roomId);
                return;
            }
        }
    }

    /**
     * 检测玩家是否靠近传送门
     */
    private void checkPortalProximity() {
        if (portal == null)
            return;

        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player1 != null && player1.isAlive())
            players.add(player1);
        if (player2 != null && player2.isAlive())
            players.add(player2);

        // 检查是否有任何玩家靠近传送门
        boolean anyPlayerNearby = false;
        for (GameSceneEntityPlayer player : players) {
            if (portal.checkPlayerNearby(player)) {
                anyPlayerNearby = true;
                break; // 找到一个靠近的就退出
            }
        }
        portal.setPlayerNearby(anyPlayerNearby);
    }

    // public static void main(String[] args) {
    // launch(args);
    // }
}