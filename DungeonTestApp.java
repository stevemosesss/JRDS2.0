import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.*;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * 地牢游戏测试主类 - 单例模式
 * 启动游戏并显示基于连通图生成的地牢
 * 使用方向键切换房间进行测试
 * 
 * 单例保证：整个游戏生命周期内只有一个DungeonTestApp实例，
 * lockRoom数组只初始化一次，场景切换时复用同一实例
 */
public class DungeonTestApp {

    // ====== 单例 ======
    public static DungeonTestApp instance;

    public static DungeonTestApp getInstance() {
        if (instance == null) {
            instance = new DungeonTestApp();
        }
        return instance;
    }

    // ====== 常量 ======
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 900;
    private static final String SAVE_DIR = "level";
    private static final String SAVE_FILE = "level" + File.separator + "dungeon_state.properties";

    // ====== 核心组件 ======
    private DungeonManager dungeonManager;
    private DungeonGenerator dungeonGenerator;
    private DungeonRenderer dungeonRenderer;
    private Canvas canvas;
    private GraphicsContext gc;
    private Scene dungeonScene;
    private Stage primaryStage;

    // 动画定时器（驱动Boss房间水波纹等动画）
    private AnimationTimer animationTimer;
    private long tickCounter = 0;

    // ====== 房间锁定状态 ======
    // 0 = 已解锁(可访问), 1 = 已锁定(不可访问), -1 = 无房间
    private int[][] lockRoom;

    // 已通关房间记录
    private Set<Integer> completedRooms = new HashSet<>();

    // 连通图和网格大小副本
    private int[][] dungeonMapCopy;
    private int gridSizeCopy;

    // 房间连通方向记录 - roomConnectivity[roomId] = "N,S,E,W" (有连通的方向)
    private Map<Integer, String> roomConnectivity = new java.util.HashMap<>();

    // 玩家数量
    private int playerCount = 1;

    // 配置的房间数量（从预览场景传入）
    private int configuredRoomCount = 15;

    // 玩家状态数据（从GameSceneApp通关返回时更新）
    private PlayerSaveData playerSaveData = new PlayerSaveData();

    // 地牢地图存档数据
    private DungeonMapSaveData dungeonMapSaveData = new DungeonMapSaveData();

    // 是否已初始化（地牢数据只生成一次）
    private boolean initialized = false;

    // 私有构造 - 单例
    public DungeonTestApp() {
    }

    /**
     * 首次启动地牢场景（入口方法）
     * 
     * @param primaryStage 主舞台
     * @param playerCount  玩家数量 (1=单人, 2=双人)
     * @param roomCount    配置的房间数量
     */
    public void startDungeon(Stage primaryStage, int playerCount, int roomCount) {
        this.primaryStage = primaryStage;
        this.playerCount = playerCount;
        this.configuredRoomCount = roomCount;

        // 首次启动：初始化地牢数据
        if (!initialized) {
            initDungeonData();
            initialized = true;
        } else {
            // 非首次启动：检查房间数是否匹配
            checkRoomCountMatch();
        }

        // 构建/重建场景并显示
        showDungeonScene();
    }

    /**
     * 兼容旧调用方式（默认15房间）
     */
    public void startDungeon(Stage primaryStage, int playerCount) {
        startDungeon(primaryStage, playerCount, 15);
    }

    /**
     * 检查存档房间数是否与当前配置匹配
     * 不匹配则清除旧存档，重新初始化
     */
    private void checkRoomCountMatch() {
        dungeonMapSaveData.load();
        if (dungeonMapSaveData.hasData() && !dungeonMapSaveData.isRoomCountMatch(configuredRoomCount)) {
            System.out.println("[DungeonTestApp] 房间数不匹配！存档=" + dungeonMapSaveData.getRoomCount()
                    + "，当前配置=" + configuredRoomCount + "，清除旧存档");
            dungeonMapSaveData.clearSave();
            completedRooms.clear();
            initialized = false;
            initDungeonData();
            initialized = true;
        }
    }

    /**
     * 从GameSceneApp通关返回（核心方法）
     * 复用同一实例，解锁新房间，持久化保存
     * 单人/双人模式统一处理
     * 
     * @param completedRoomId 已通关的房间ID
     */
    public void returnFromGameScene(int completedRoomId) {
        System.out.println("[returnFromGameScene] 通关返回，房间ID: " + completedRoomId +
                "，模式: " + playerCount + "人");

        // 1. 记录通关房间并解锁周围房间
        if (completedRoomId > 0 && !completedRooms.contains(completedRoomId)) {
            completedRooms.add(completedRoomId);
            System.out.println("[returnFromGameScene] 新通关房间: " + completedRoomId + "，开始解锁相邻房间");
            unlockAdjacentRooms(completedRoomId);
        } else if (completedRooms.contains(completedRoomId)) {
            System.out.println("[returnFromGameScene] 房间 " + completedRoomId + " 已通关过，跳过解锁");
        }

        // 2. 加载玩家最新状态
        playerSaveData.load();

        // 3. 持久化保存（保存通关数据 + 解锁状态 + 连通方向）
        saveDungeonState();

        // 4. 重新显示地牢场景（复用同一Stage，渲染已更新的lockRoom）
        showDungeonScene();
    }

    /**
     * 初始化地牢数据
     * 优先从存档读取地图数据，无存档则重新生成
     */
    private void initDungeonData() {
        dungeonManager = new DungeonManager();
        dungeonGenerator = new DungeonGenerator();

        // 尝试从存档加载地图数据
        dungeonMapSaveData.load();
        if (dungeonMapSaveData.hasData()) {
            System.out.println("[initDungeonData] 从存档加载地图数据，房间数=" + dungeonMapSaveData.getRoomCount());
            loadDungeonFromSave();
        } else {
            System.out.println("[initDungeonData] 无存档，重新生成地牢，房间数=" + configuredRoomCount);
            generateTestDungeon();
        }

        initializeRoomLock();
        // 尝试加载地牢状态存档（解锁进度等）
        loadDungeonState();
    }

    /**
     * 从存档的地图数据构建地牢
     */
    private void loadDungeonFromSave() {
        int[][] savedMap = dungeonMapSaveData.getDungeonMap();
        int savedGridSize = dungeonMapSaveData.getGridSize();

        // 用存档的地图数据构建房间
        dungeonManager.generateRoomOperator(savedMap, savedGridSize);

        // 保存连通图副本
        this.gridSizeCopy = savedGridSize;
        this.dungeonMapCopy = new int[gridSizeCopy][gridSizeCopy];
        for (int i = 0; i < gridSizeCopy; i++) {
            for (int j = 0; j < gridSizeCopy; j++) {
                this.dungeonMapCopy[i][j] = savedMap[i][j];
            }
        }

        buildRoomConnectivity();
    }

    /**
     * 构建并显示地牢场景
     * 每次切换回地牢视图时调用，复用同一Stage
     */
    public void showDungeonScene() {
        // 1. 停止之前的动画定时器
        if (animationTimer != null) {
            animationTimer.stop();
        }

        // 2. 创建画布
        canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        // 3. 创建渲染器
        dungeonRenderer = new DungeonRenderer();

        // 4. 设置场景
        StackPane root = new StackPane(canvas);
        dungeonScene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        // 5. 添加键盘事件
        dungeonScene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                // ESC返回主菜单
                returnToMainMenu();
                return;
            }
            handleRoomSwitch(e.getCode());
        });

        // 6. 启动动画定时器（驱动Boss房间水波纹等动画）
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tickCounter++;
                dungeonRenderer.setAnimationTick(tickCounter);
                dungeonRenderer.renderAllRooms(gc, dungeonManager.getGameRooms(), dungeonManager.getCurrentRoom(),
                        lockRoom, gridSizeCopy, dungeonManager.getDungeonMap(), WINDOW_WIDTH, WINDOW_HEIGHT,
                        completedRooms);

                // 渲染玩家状态信息
                renderPlayerStatus();
            }
        };
        animationTimer.start();

        // 7. 设置舞台（复用同一Stage）
        primaryStage.setScene(dungeonScene);
        primaryStage.setTitle("地牢连通图测试 - 方向键切换房间");
        primaryStage.setResizable(false);
        primaryStage.show();

        System.out.println("[DungeonTestApp] 地牢场景已显示（单例实例，动画已启动）");
    }

    // ====== 房间锁定逻辑 ======

    /**
     * 初始化房间锁定状态
     * 初始默认解锁id为1（出生房间）和2的房间
     */
    private void initializeRoomLock() {
        if (dungeonMapCopy == null || gridSizeCopy == 0) {
            return;
        }

        lockRoom = new int[gridSizeCopy][gridSizeCopy];

        for (int i = 0; i < gridSizeCopy; i++) {
            for (int j = 0; j < gridSizeCopy; j++) {
                int roomId = dungeonMapCopy[i][j];
                if (roomId == 1 || roomId == 2) {
                    lockRoom[i][j] = 0; // 出生房间和相邻房间默认解锁
                } else if (roomId > 0) {
                    lockRoom[i][j] = 1; // 其他房间锁定
                } else {
                    lockRoom[i][j] = -1; // 无房间位置
                }
            }
        }

        System.out.println("[RoomLock] 房间锁定状态已初始化，房间1和2默认解锁");
    }

    /**
     * 解锁指定房间连通方向上的相邻房间
     * 严格遵守地牢生成器的连通路径，只解锁有连通记录的方向
     * 
     * @param completedRoomId 已通关的房间ID
     */
    private void unlockAdjacentRooms(int completedRoomId) {
        if (dungeonMapCopy == null || gridSizeCopy == 0) {
            return;
        }

        // 找到已完成房间的网格位置
        int targetX = -1, targetY = -1;
        for (int i = 0; i < gridSizeCopy; i++) {
            for (int j = 0; j < gridSizeCopy; j++) {
                if (dungeonMapCopy[i][j] == completedRoomId) {
                    targetX = i;
                    targetY = j;
                    break;
                }
            }
        }

        if (targetX == -1 || targetY == -1) {
            System.out.println("[RoomLock] 未找到已通关房间 " + completedRoomId + " 的位置");
            return;
        }

        // 获取该房间的连通方向
        String connectivity = roomConnectivity.getOrDefault(completedRoomId, "");
        if (connectivity.isEmpty()) {
            System.out.println("[RoomLock] 房间 " + completedRoomId + " 无连通方向记录");
            return;
        }

        System.out.println("[RoomLock] 房间 " + completedRoomId + " 位于网格 (" + targetX + "," + targetY + ")");
        System.out.println("[RoomLock] 连通方向: " + connectivity);

        int unlockedCount = 0;

        // 只解锁连通方向上存在的房间
        // North: i-1, South: i+1, West: j-1, East: j+1
        if (connectivity.contains("North")) {
            int nx = targetX - 1, ny = targetY;
            if (nx >= 0 && dungeonMapCopy[nx][ny] > 0 && lockRoom[nx][ny] == 1) {
                lockRoom[nx][ny] = 0;
                unlockedCount++;
                System.out.println("[RoomLock] 已解锁 North 方向房间 " + dungeonMapCopy[nx][ny]);
            }
        }
        if (connectivity.contains("South")) {
            int nx = targetX + 1, ny = targetY;
            if (nx < gridSizeCopy && dungeonMapCopy[nx][ny] > 0 && lockRoom[nx][ny] == 1) {
                lockRoom[nx][ny] = 0;
                unlockedCount++;
                System.out.println("[RoomLock] 已解锁 South 方向房间 " + dungeonMapCopy[nx][ny]);
            }
        }
        if (connectivity.contains("West")) {
            int nx = targetX, ny = targetY - 1;
            if (ny >= 0 && dungeonMapCopy[nx][ny] > 0 && lockRoom[nx][ny] == 1) {
                lockRoom[nx][ny] = 0;
                unlockedCount++;
                System.out.println("[RoomLock] 已解锁 West 方向房间 " + dungeonMapCopy[nx][ny]);
            }
        }
        if (connectivity.contains("East")) {
            int nx = targetX, ny = targetY + 1;
            if (ny < gridSizeCopy && dungeonMapCopy[nx][ny] > 0 && lockRoom[nx][ny] == 1) {
                lockRoom[nx][ny] = 0;
                unlockedCount++;
                System.out.println("[RoomLock] 已解锁 East 方向房间 " + dungeonMapCopy[nx][ny]);
            }
        }

        System.out.println("[RoomLock] 房间 " + completedRoomId + " 通关后解锁了 " + unlockedCount + " 个相邻房间");
    }

    // ====== 持久化：保存/加载地牢状态 ======

    /**
     * 保存地牢解锁状态到本地 level/dungeon_state.properties
     */
    public void saveDungeonState() {
        try {
            // 确保 level 目录存在
            File dir = new File(SAVE_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
                System.out.println("[Save] 已创建存档目录: " + dir.getAbsolutePath());
            }

            Properties props = new Properties();

            // 保存已通关房间列表
            StringBuilder sb = new StringBuilder();
            for (Integer id : completedRooms) {
                if (sb.length() > 0)
                    sb.append(",");
                sb.append(id);
            }
            props.setProperty("completedRooms", sb.toString());

            // 保存lockRoom数组（逐行存储，逗号分隔）
            props.setProperty("gridSize", String.valueOf(gridSizeCopy));
            for (int i = 0; i < gridSizeCopy; i++) {
                StringBuilder row = new StringBuilder();
                for (int j = 0; j < gridSizeCopy; j++) {
                    if (j > 0)
                        row.append(",");
                    row.append(lockRoom[i][j]);
                }
                props.setProperty("lockRow_" + i, row.toString());
            }

            // 保存当前房间ID
            if (dungeonManager != null && dungeonManager.getCurrentRoom() != null) {
                props.setProperty("currentRoomId", String.valueOf(dungeonManager.getCurrentRoom().getRoomId()));
            }

            // 保存玩家数量
            props.setProperty("playerCount", String.valueOf(playerCount));

            // 保存配置的房间数量
            props.setProperty("configuredRoomCount", String.valueOf(configuredRoomCount));

            // 保存房间连通方向信息
            for (Map.Entry<Integer, String> entry : roomConnectivity.entrySet()) {
                props.setProperty("conn_" + entry.getKey(), entry.getValue());
            }

            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(SAVE_FILE)) {
                props.store(fos, "Dungeon State - Auto Saved");
            }

            System.out.println("[Save] 地牢状态已保存到: " + new File(SAVE_FILE).getAbsolutePath());
        } catch (IOException e) {
            System.err.println("[Save] 保存失败: " + e.getMessage());
        }
    }

    /**
     * 调试方法：解锁所有房间的可访问限制
     * 将lockRoom中所有值为1（锁定）的房间设为0（解锁）
     */
    public void debugUnlockAllRooms() {
        if (lockRoom == null) {
            System.err.println("[DEBUG] lockRoom 为 null，无法解锁");
            return;
        }
        int count = 0;
        for (int i = 0; i < gridSizeCopy; i++) {
            for (int j = 0; j < gridSizeCopy; j++) {
                if (lockRoom[i][j] == 1) {
                    lockRoom[i][j] = 0;
                    count++;
                }
            }
        }
        // 同时将所有房间标记为已通关
        if (dungeonManager != null) {
            for (GameRoom room : dungeonManager.getGameRooms().values()) {
                if (room != null) {
                    completedRooms.add(room.getRoomId());
                }
            }
        }
        // 持久化保存
        saveDungeonState();
        System.out.println("[DEBUG] 已解锁全部 " + count + " 个锁定房间，所有房间标记为已通关");
    }

    /**
     * 从本地 level/dungeon_state.properties 加载地牢解锁状态
     */
    private void loadDungeonState() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            System.out.println("[Load] 无存档文件，使用初始状态");
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            Properties props = new Properties();
            props.load(fis);

            // 校验房间数是否匹配
            int savedRoomCount = Integer.parseInt(props.getProperty("configuredRoomCount", "0"));
            if (savedRoomCount > 0 && savedRoomCount != configuredRoomCount) {
                System.out.println("[Load] 房间数不匹配！存档=" + savedRoomCount
                        + "，当前配置=" + configuredRoomCount + "，忽略存档");
                return;
            }

            // 加载已通关房间
            String completedStr = props.getProperty("completedRooms", "");
            if (!completedStr.isEmpty()) {
                for (String id : completedStr.split(",")) {
                    try {
                        completedRooms.add(Integer.parseInt(id.trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            // 加载lockRoom数组
            String gridSizeStr = props.getProperty("gridSize", "0");
            int savedGridSize = Integer.parseInt(gridSizeStr);

            if (savedGridSize == gridSizeCopy && savedGridSize > 0) {
                for (int i = 0; i < gridSizeCopy; i++) {
                    String rowStr = props.getProperty("lockRow_" + i, "");
                    if (rowStr.isEmpty())
                        continue;
                    String[] values = rowStr.split(",");
                    for (int j = 0; j < Math.min(values.length, gridSizeCopy); j++) {
                        try {
                            lockRoom[i][j] = Integer.parseInt(values[j].trim());
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }

            // 恢复当前房间
            String currentRoomStr = props.getProperty("currentRoomId", "1");
            try {
                int currentRoomId = Integer.parseInt(currentRoomStr);
                if (dungeonManager != null) {
                    GameRoom room = dungeonManager.getRoom(currentRoomId);
                    if (room != null) {
                        dungeonManager.setCurrentRoom(room);
                    }
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("[Load] 地牢状态已从存档恢复，已通关房间: " + completedRooms);
        } catch (IOException e) {
            System.err.println("[Load] 加载失败: " + e.getMessage());
        }
    }

    // ====== 地牢生成 ======

    /**
     * 生成测试用连通图（无存档时的回退方案）
     */
    private void generateTestDungeon() {
        dungeonGenerator.generateDungeon(configuredRoomCount);
        int[][] testMap = dungeonGenerator.getDungeonMap();
        dungeonManager.generateRoomOperator(testMap, 10);

        // 保存连通图副本用于房间锁定管理
        this.gridSizeCopy = dungeonGenerator.getGridSize();
        this.dungeonMapCopy = new int[gridSizeCopy][gridSizeCopy];
        for (int i = 0; i < gridSizeCopy; i++) {
            for (int j = 0; j < gridSizeCopy; j++) {
                this.dungeonMapCopy[i][j] = testMap[i][j];
            }
        }

        buildRoomConnectivity();

        // 同时保存地图数据到存档
        DungeonMapSaveData mapSave = new DungeonMapSaveData();
        mapSave.captureFromGenerator(dungeonGenerator);
        mapSave.save();
    }

    /**
     * 构建房间连通方向记录
     * 根据连通图记录每个房间的东南西北连通情况
     */
    private void buildRoomConnectivity() {
        roomConnectivity.clear();

        for (int i = 0; i < gridSizeCopy; i++) {
            for (int j = 0; j < gridSizeCopy; j++) {
                int roomId = dungeonMapCopy[i][j];
                if (roomId <= 0)
                    continue;

                StringBuilder dirs = new StringBuilder();

                // North: i-1
                if (i > 0 && dungeonMapCopy[i - 1][j] > 0) {
                    if (dirs.length() > 0)
                        dirs.append(",");
                    dirs.append("North");
                }
                // South: i+1
                if (i < gridSizeCopy - 1 && dungeonMapCopy[i + 1][j] > 0) {
                    if (dirs.length() > 0)
                        dirs.append(",");
                    dirs.append("South");
                }
                // West: j-1
                if (j > 0 && dungeonMapCopy[i][j - 1] > 0) {
                    if (dirs.length() > 0)
                        dirs.append(",");
                    dirs.append("West");
                }
                // East: j+1
                if (j < gridSizeCopy - 1 && dungeonMapCopy[i][j + 1] > 0) {
                    if (dirs.length() > 0)
                        dirs.append(",");
                    dirs.append("East");
                }

                roomConnectivity.put(roomId, dirs.toString());
            }
        }

        System.out.println("[TestApp_Connectivity] 房间连通方向已构建，共 " + roomConnectivity.size() + " 个房间");
        for (Map.Entry<Integer, String> entry : roomConnectivity.entrySet()) {
            System.out.println("  Room-" + entry.getKey() + ": " + entry.getValue());
        }
    }

    /**
     * 获取指定房间的连通方向
     */
    public String getRoomConnectivity(int roomId) {
        return roomConnectivity.getOrDefault(roomId, "");
    }

    // ====== 房间切换 ======

    /**
     * 处理房间切换
     */
    private void handleRoomSwitch(KeyCode key) {
        GameRoom currentRoom = dungeonManager.getCurrentRoom();
        int[][] map = dungeonManager.getDungeonMap();
        int gridSize = dungeonManager.getGridSize();
        int currentGridX = currentRoom.getGridX();
        int currentGridY = currentRoom.getGridY();
        int currentRoomId = currentRoom.getRoomId();

        // 获取当前房间的连通方向
        String connectivity = roomConnectivity.getOrDefault(currentRoomId, "");

        // 打印房间联通信息
        printRoomConnectivityInfo(currentRoom, map, gridSize);

        // 计算目标房间
        GameRoom nextRoom = null;
        int targetGridX = currentGridX;
        int targetGridY = currentGridY;

        switch (key) {
            case UP:
                System.out.println("操作：up");
                if (!connectivity.contains("North")) {
                    System.out.println("!! [ROOM-SWITCH] 当前房间无North连通方向");
                    return;
                }
                if (currentGridX > 0 && map[currentGridX - 1][currentGridY] > 0) {
                    targetGridX = currentGridX - 1;
                    targetGridY = currentGridY;
                    if (lockRoom[targetGridX][targetGridY] == 1) {
                        System.out.println("!! [ROOM-SWITCH] 目标房间已锁定！需要先通关相邻房间");
                        return;
                    }
                    nextRoom = dungeonManager.getRoom(map[targetGridX][targetGridY]);
                }
                break;
            case DOWN:
                System.out.println("操作：down");
                if (!connectivity.contains("South")) {
                    System.out.println("!! [ROOM-SWITCH] 当前房间无South连通方向");
                    return;
                }
                if (currentGridX < gridSize - 1 && map[currentGridX + 1][currentGridY] > 0) {
                    targetGridX = currentGridX + 1;
                    targetGridY = currentGridY;
                    if (lockRoom[targetGridX][targetGridY] == 1) {
                        System.out.println("!! [ROOM-SWITCH] 目标房间已锁定！需要先通关相邻房间");
                        return;
                    }
                    nextRoom = dungeonManager.getRoom(map[targetGridX][targetGridY]);
                }
                break;
            case LEFT:
                System.out.println("操作：left");
                if (!connectivity.contains("West")) {
                    System.out.println("!! [ROOM-SWITCH] 当前房间无West连通方向");
                    return;
                }
                if (currentGridY > 0 && map[currentGridX][currentGridY - 1] > 0) {
                    targetGridX = currentGridX;
                    targetGridY = currentGridY - 1;
                    if (lockRoom[targetGridX][targetGridY] == 1) {
                        System.out.println("!! [ROOM-SWITCH] 目标房间已锁定！需要先通关相邻房间");
                        return;
                    }
                    nextRoom = dungeonManager.getRoom(map[targetGridX][targetGridY]);
                }
                break;
            case RIGHT:
                System.out.println("操作：right");
                if (!connectivity.contains("East")) {
                    System.out.println("!! [ROOM-SWITCH] 当前房间无East连通方向");
                    return;
                }
                if (currentGridY < gridSize - 1 && map[currentGridX][currentGridY + 1] > 0) {
                    targetGridX = currentGridX;
                    targetGridY = currentGridY + 1;
                    if (lockRoom[targetGridX][targetGridY] == 1) {
                        System.out.println("!! [ROOM-SWITCH] 目标房间已锁定！需要先通关相邻房间");
                        return;
                    }
                    nextRoom = dungeonManager.getRoom(map[targetGridX][targetGridY]);
                }
                break;
            case ENTER:
                System.out.println("操作：enter");
                System.out.println("========================================");
                System.out.println("[ENTER] 进入当前房间的游戏场景");
                System.out.println("[ENTER] 当前房间: Room-" + currentRoom.getRoomId() +
                        " [" + currentRoom.getType() + "]");
                System.out.println("[ENTER] 房间网格坐标: (" + currentGridX + ", " + currentGridY + ")");
                System.out.println("========================================");

                // 启动游戏场景（传入单例this，确保GameSceneApp返回时使用同一实例）
                launchGameScene(currentRoom.getRoomId());
                return;
            default:
                break;
        }

        // 执行切换
        if (nextRoom != null) {
            dungeonManager.setCurrentRoom(nextRoom);
            // 动画定时器会自动重新渲染，无需手动调用

            System.out.println(">> [ROOM-SWITCH] 切换完成。当前房间: Room-" +
                    dungeonManager.getCurrentRoom().getRoomId() +
                    " [" + dungeonManager.getCurrentRoom().getType() + "]");
        } else {
            System.out.println("");
            System.out.println("!! [ROOM-SWITCH] ERROR: 该方向没有相邻房间！目标方向: " + key);
            System.out.println("");
        }
    }

    /**
     * 返回主菜单 - 替换primaryStage的Scene
     */
    private void returnToMainMenu() {
        if (animationTimer != null)
            animationTimer.stop();
        if (primaryStage == null) {
            System.err.println("[DungeonTestApp] 错误：primaryStage 为 null，无法返回主菜单");
            return;
        }
        System.out.println("[DungeonTestApp] 返回主菜单");
        Scene menuScene = Menu.getMainMenuScene(primaryStage);
        primaryStage.setScene(menuScene);
        primaryStage.setTitle("ROGUELIKE DUNGEON SHOOTER");
        primaryStage.setResizable(false);
    }

    /**
     * 启动游戏场景（单人/双人统一入口）
     * 传入单例this给GameSceneApp，确保通关返回时复用同一DungeonTestApp实例
     */
    private void launchGameScene(int roomId) {
        System.out.println("[launchGameScene] 为房间 Room-" + roomId + " 启动游戏场景，模式: " + playerCount + "人");

        GameSceneApp gameScene = new GameSceneApp();
        gameScene.GameSceneApp(primaryStage, this, playerCount, roomId);
    }

    // 返回当前场景实例
    public Scene getDungeonScene() {
        return dungeonScene;
    }

    // ====== Getters（供GameSceneApp等外部使用） ======

    public int getPlayerCount() {
        return playerCount;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public DungeonManager getDungeonManager() {
        return dungeonManager;
    }

    // ====== 打印辅助方法 ======

    /**
     * 打印房间联通信息
     */
    private void printRoomConnectivityInfo(GameRoom room, int[][] map, int gridSize) {
        int gx = room.getGridX();
        int gy = room.getGridY();
        int roomId = room.getRoomId();
        String roomType = room.getType().toString();

        String northInfo = getNeighborInfo(map, gridSize, gx - 1, gy);
        String southInfo = getNeighborInfo(map, gridSize, gx + 1, gy);
        String westInfo = getNeighborInfo(map, gridSize, gx, gy - 1);
        String eastInfo = getNeighborInfo(map, gridSize, gx, gy + 1);

        System.out.println("");
        System.out.println("+==============================================+");
        System.out.println("|           DUNGEON ROOM CONNECTIVITY          |");
        System.out.println("+==============================================+");

        System.out.println("| [CURRENT] ROOM-ID:    " + padRight(String.valueOf(roomId), 4) + "                   |");
        System.out.println("| [CURRENT] TYPE:       " + padRight(roomType, 8) + "               |");
        System.out.println("| [CURRENT] GRID-POS:   (" + gx + "," + gy + ")                |");
        System.out.println(
                "| [CURRENT] PIXEL-POS:  (" + (int) room.getPixelX() + "," + (int) room.getPixelY() + ")          |");
        System.out.println("+----------------------------------------------+");

        System.out.println("| [NORTH] " + northInfo + " |");
        System.out.println("| [SOUTH] " + southInfo + " |");
        System.out.println("| [WEST]  " + westInfo + " |");
        System.out.println("| [EAST]  " + eastInfo + " |");
        System.out.println("+----------------------------------------------+");

        printMiniGridMap(map, gridSize, gx, gy);

        System.out.println("+==============================================+");
        System.out.println("");
    }

    private String getNeighborInfo(int[][] map, int gridSize, int nx, int ny) {
        if (nx < 0 || nx >= gridSize || ny < 0 || ny >= gridSize) {
            return "[OUT-OF-BOUNDS]                     ";
        }
        if (map[nx][ny] == 0) {
            return "[EMPTY]                             ";
        }
        int neighborId = map[nx][ny];
        GameRoom neighbor = dungeonManager.getRoom(neighborId);
        if (neighbor != null) {
            String type = neighbor.getType().toString();
            return String.format("[ROOM-%d] TYPE:%-8s GRID:(%d,%d)", neighborId, type, nx, ny);
        }
        return "[UNKNOWN]                            ";
    }

    private void printMiniGridMap(int[][] map, int gridSize, int currentGx, int currentGy) {
        System.out.println("| [MINI-MAP]                                   |");
        System.out.println("|   GRID LAYOUT (" + gridSize + "x" + gridSize + "):                    |");

        for (int i = 0; i < gridSize; i++) {
            StringBuilder line = new StringBuilder("|   ");
            for (int j = 0; j < gridSize; j++) {
                if (i == currentGx && j == currentGy) {
                    line.append(String.format("[*%d]", map[i][j]));
                } else if (map[i][j] > 0) {
                    line.append(String.format("[ %d]", map[i][j]));
                } else {
                    line.append("[##]");
                }
            }
            line.append("          |");
            System.out.println(line.toString());
        }
    }

    private String padRight(String str, int length) {
        StringBuilder sb = new StringBuilder(str);
        while (sb.length() < length) {
            sb.append(" ");
        }
        return sb.toString();
    }

    /**
     * 渲染玩家状态信息（地牢选择场景右上角）
     */
    private void renderPlayerStatus() {
        if (!playerSaveData.hasSaveData())
            return;

        double panelX = WINDOW_WIDTH - 220;
        double panelY = 10;
        double panelW = 210;
        double panelH = playerCount == 2 ? 110 : 65;

        // 半透明背景
        gc.setFill(javafx.scene.paint.Color.rgb(20, 20, 40, 0.85));
        gc.fillRoundRect(panelX, panelY, panelW, panelH, 8, 8);
        gc.setStroke(javafx.scene.paint.Color.rgb(100, 100, 140, 0.6));
        gc.setLineWidth(1);
        gc.strokeRoundRect(panelX, panelY, panelW, panelH, 8, 8);

        // 玩家1状态
        gc.setFill(javafx.scene.paint.Color.rgb(136, 204, 255));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
        gc.fillText("P1 HP: " + playerSaveData.getPlayer1HP() + "/" + playerSaveData.getPlayer1MaxHP(), panelX + 10,
                panelY + 20);

        if (playerSaveData.isPlayer1HasHealthRegen()) {
            gc.setFill(javafx.scene.paint.Color.rgb(255, 80, 80));
            gc.setFont(javafx.scene.text.Font.font("Arial", 10));
            gc.fillText("[生命恢复]", panelX + 130, panelY + 20);
        }

        // 玩家2状态
        if (playerCount == 2) {
            gc.setFill(javafx.scene.paint.Color.rgb(136, 255, 204));
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
            gc.fillText("P2 HP: " + playerSaveData.getPlayer2HP() + "/" + playerSaveData.getPlayer2MaxHP(), panelX + 10,
                    panelY + 50);

            if (playerSaveData.isPlayer2HasHealthRegen()) {
                gc.setFill(javafx.scene.paint.Color.rgb(255, 80, 80));
                gc.setFont(javafx.scene.text.Font.font("Arial", 10));
                gc.fillText("[生命恢复]", panelX + 130, panelY + 50);
            }
        }
    }
}
