import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

/**
 * 地牢管理器 - 接受DungeonGenerator类可以提供连通图数据并创建游戏房间，实现全线（比如是否访问过）管理解锁 */
public class DungeonManager {

    private Map<Integer, GameRoom> gameRooms; // 游戏房间映射
    private GameRoom currentRoom; // 玩家当前所在房间
    private int[][] dungeonMap; // 连通图
    private int gridSize; // 网格大小
    private int bossRoomId = -1; // Boss房间ID（随机选择id>6的房间）

    public DungeonManager() {
        this.gameRooms = new HashMap<>();
    }

    /**
     * 根据地牢生成器的连通图创建游戏房间
     * 
     * @param dungeonMap 连通图数据（5x5矩阵，0表示无连接，>0表示房间ID）
     * @param gridSize   网格大小
     */
    public void generateRoomOperator(int[][] dungeonMap, int gridSize) {
        this.dungeonMap = dungeonMap;
        this.gridSize = gridSize;

        // 1. 收集所有id>6的房间ID，随机选择一个作为Boss房间
        List<Integer> candidateIds = new ArrayList<>();
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (dungeonMap[i][j] > 6) {
                    candidateIds.add(dungeonMap[i][j]);
                }
            }
        }
        if (!candidateIds.isEmpty()) {
            bossRoomId = candidateIds.get(new Random().nextInt(candidateIds.size()));
            System.out.println("[DungeonManager] Boss房间已随机选定: Room-" + bossRoomId);
        } else {
            // 如果没有id>6的房间，回退到最大ID房间
            bossRoomId = getMaxRoomId();
            System.out.println("[DungeonManager] 无id>6的房间，Boss房间回退为最大ID: Room-" + bossRoomId);
        }

        // 2. 遍历连通图，为每个节点创建对应的游戏房间
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (dungeonMap[i][j] != 0) {
                    int roomId = dungeonMap[i][j];
                    GameRoom.RoomType type = determineRoomType(roomId);

                    GameRoom gameRoom = createGameRoom(roomId, type, i, j);

                    // 计算像素坐标（每个房间200*150，间隔50）
                    double corridorWidth = 50;
                    gameRoom.pixelX = j * (gameRoom.getWidth() + corridorWidth) + corridorWidth;
                    gameRoom.pixelY = i * (gameRoom.getHeight() + corridorWidth) + corridorWidth;

                    gameRoom.initialize();
                    gameRooms.put(roomId, gameRoom);
                }
            }
        }

        // 3. 设置默认当前房间为第一个房间
        if (!gameRooms.isEmpty()) {
            currentRoom = gameRooms.values().iterator().next();
        }

        System.out.println("地牢生成完成！共 " + gameRooms.size() + " 个房间");
        System.out.println("当前房间: ID=" + currentRoom.getRoomId() + ", 类型=" + currentRoom.getType());
    }

    /**
     * 确定房间类型
     * roomId==1: SPAWN
     * roomId==bossRoomId: BOSS
     * 其他: 按1~9随机数分配，1/3/5=TREASURE，2/4/6/7/8/9=COMBAT
     */
    private GameRoom.RoomType determineRoomType(int roomId) {
        if (roomId == 1) {
            return GameRoom.RoomType.SPAWN;
        } else if (roomId == bossRoomId) {
            return GameRoom.RoomType.BOSS;
        } else {
            // 按1~9随机数分配：1,3,5=宝箱，2,4,6,7,8,9=战斗
            int roll = new Random().nextInt(9) + 1; // 1~9
            if (roll == 1 || roll == 3 || roll == 5) {
                return GameRoom.RoomType.TREASURE;
            } else {
                return GameRoom.RoomType.COMBAT;
            }
        }
    }

    /**
     * 获取最大房间ID
     */
    private int getMaxRoomId() {
        int maxId = 0;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (dungeonMap[i][j] > maxId) {
                    maxId = dungeonMap[i][j];
                }
            }
        }
        return maxId;
    }

    /**
     * 根据类型创建对应的游戏房间
     */
    private GameRoom createGameRoom(int roomId, GameRoom.RoomType type, int gridX, int gridY) {
        switch (type) {
            case SPAWN:
                return new SpawnRoom(roomId, gridX, gridY);
            case COMBAT:
                return new CombatRoom(roomId, gridX, gridY);
            case TREASURE:
                return new TreasureRoom(roomId, gridX, gridY);
            case BOSS:
                return new BossRoom(roomId, gridX, gridY);
            default:
                return new EmptyRoom(roomId, gridX, gridY);
        }
    }

    // 更新current
    public void setCurrentRoom(GameRoom room) {
        if (room == null) {
            System.err.println("[DungeonManager] ERROR: 尝试设置 null 为当前房间");
            throw new IllegalArgumentException("当前房间不能为 null");
        }

        // 记录切换前的房间信息（用于对比）
        GameRoom previousRoom = this.currentRoom;

        // 执行切换
        this.currentRoom = room;

        // 控制台输出切换信息
        System.out.println("");
        System.out.println("========================================");
        System.out.println("  [DungeonManager] 当前房间已更新");
        if (previousRoom != null) {
            System.out.println("  [切换前] Room-" + previousRoom.getRoomId() +
                    " | 类型: " + previousRoom.getType() +
                    " | 网格: (" + previousRoom.getGridX() + "," + previousRoom.getGridY() + ")");
        } else {
            System.out.println("  [切换前] NULL (初始状态)");
        }
        System.out.println("  [切换后] Room-" + room.getRoomId() +
                " | 类型: " + room.getType() +
                " | 网格: (" + room.getGridX() + "," + room.getGridY() + ")");
        System.out.println("========================================");
        System.out.println("");
    }

    // ====== Getters ======

    public GameRoom getCurrentRoom() {
        return currentRoom;
    }

    public Map<Integer, GameRoom> getGameRooms() {
        return gameRooms;
    }

    public int[][] getDungeonMap() {
        return dungeonMap;
    }

    public int getGridSize() {
        return gridSize;
    }

    /**
     * 获取指定ID的房间
     */
    public GameRoom getRoom(int roomId) {
        return gameRooms.get(roomId);
    }

    /**
     * 获取Boss房间ID
     */
    public int getBossRoomId() {
        return bossRoomId;
    }
}