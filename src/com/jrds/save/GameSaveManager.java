package com.jrds.save;

import java.io.*;
import java.util.Properties;

/**
 * 统一存档管理器
 * 合并管理玩家状态、地牢地图、角色选择数据的保存和加载
 * 确保三个properties文件的内容同步一致
 */
public class GameSaveManager {

    private static final String SAVE_DIR = "level";
    private static final String MASTER_FILE = "level" + File.separator + "game_save.properties";

    // 子存档管理器
    private PlayerSaveData playerSaveData;
    private DungeonMapSaveData dungeonMapSaveData;
    private CharacterSaveData characterSaveData;

    public GameSaveManager() {
        this.playerSaveData = new PlayerSaveData();
        this.dungeonMapSaveData = new DungeonMapSaveData();
        this.characterSaveData = new CharacterSaveData();
    }

    // ==================== 统一的保存/加载 ====================

    /**
     * 保存所有游戏数据
     * 依次保存角色数据、地牢地图、玩家状态到各自的properties文件
     * 同时保存主控文件标记保存时间
     */
    public void saveAll() {
        System.out.println("[GameSaveManager] 开始保存所有游戏数据...");

        // 1. 保存角色数据
        characterSaveData.captureFromManager();
        characterSaveData.save();

        // 2. 保存地牢地图（由外部调用者确保已captureFromGenerator）
        dungeonMapSaveData.save();

        // 3. 保存玩家状态
        playerSaveData.save();

        // 4. 保存主控文件
        saveMasterFile();

        System.out.println("[GameSaveManager] 所有游戏数据保存完成");
    }

    /**
     * 加载所有游戏数据
     * @return 是否成功加载任意数据
     */
    public boolean loadAll() {
        System.out.println("[GameSaveManager] 开始加载所有游戏数据...");

        boolean playerLoaded = playerSaveData.load();
        boolean mapLoaded = dungeonMapSaveData.load();
        boolean characterLoaded = characterSaveData.load();

        // 将角色数据应用到管理器
        if (characterLoaded) {
            characterSaveData.applyToManager();
        }

        boolean anyLoaded = playerLoaded || mapLoaded || characterLoaded;
        System.out.println("[GameSaveManager] 数据加载完成: player=" + playerLoaded +
                ", map=" + mapLoaded + ", character=" + characterLoaded);
        return anyLoaded;
    }

    /**
     * 保存主控文件（记录保存时间戳）
     */
    private void saveMasterFile() {
        try {
            File dir = new File(SAVE_DIR);
            if (!dir.exists()) dir.mkdirs();

            Properties props = new Properties();
            props.setProperty("lastSaveTime", String.valueOf(System.currentTimeMillis()));
            props.setProperty("version", "1.0");

            try (FileOutputStream fos = new FileOutputStream(MASTER_FILE)) {
                props.store(fos, "Game Save Master File - Last Save: " + new java.util.Date());
            }
        } catch (IOException e) {
            System.err.println("[GameSaveManager] 主控文件保存失败: " + e.getMessage());
        }
    }

    /**
     * 清除所有存档
     */
    public void clearAll() {
        File masterFile = new File(MASTER_FILE);
        if (masterFile.exists()) masterFile.delete();

        File playerFile = new File("level" + File.separator + "player_state.properties");
        if (playerFile.exists()) playerFile.delete();

        File mapFile = new File("level" + File.separator + "dungeon_map.properties");
        if (mapFile.exists()) mapFile.delete();

        File characterFile = new File("level" + File.separator + "character_data.properties");
        if (characterFile.exists()) characterFile.delete();

        File stateFile = new File("level" + File.separator + "dungeon_state.properties");
        if (stateFile.exists()) stateFile.delete();

        System.out.println("[GameSaveManager] 所有存档已清除");
    }

    // ==================== 子存档访问 ====================

    public PlayerSaveData getPlayerSaveData() { return playerSaveData; }
    public DungeonMapSaveData getDungeonMapSaveData() { return dungeonMapSaveData; }
    public CharacterSaveData getCharacterSaveData() { return characterSaveData; }

    /**
     * 获取玩家1的HP上限（由角色决定）
     * 用于在创建玩家时设置正确的HP上限
     */
    public int getPlayer1MaxHP() {
        // 优先使用角色数据中的HP上限
        if (characterSaveData.hasData()) {
            return characterSaveData.getPlayer1MaxHP();
        }
        // 如果没有角色存档，使用玩家状态存档中的HP
        return playerSaveData.getPlayer1MaxHP();
    }

    /**
     * 获取玩家2的HP上限（由角色决定）
     */
    public int getPlayer2MaxHP() {
        if (characterSaveData.hasData()) {
            return characterSaveData.getPlayer2MaxHP();
        }
        return playerSaveData.getPlayer2MaxHP();
    }

    /**
     * 判断是否有存档（任意类型）
     */
    public boolean hasAnySaveData() {
        return new File(MASTER_FILE).exists() ||
               playerSaveData.hasSaveData() ||
               dungeonMapSaveData.hasData() ||
               characterSaveData.hasData();
    }
}
