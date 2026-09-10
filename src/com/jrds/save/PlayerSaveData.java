package com.jrds.save;

import com.jrds.behavior.HealthBehavior;
import com.jrds.behavior.HealthRegenBehavior;
import com.jrds.entity.GameSceneEntityPlayer;

import java.io.*;
import java.util.Properties;

import javafx.scene.canvas.GraphicsContext;

/**
 * 玩家状态持久化管理
 * 保存/读取玩家HP、状态效果组件到存档文件
 */
public class PlayerSaveData {

    private static final String SAVE_DIR = "level";
    private static final String SAVE_FILE = "level" + File.separator + "player_state.properties";

    // 玩家状态
    private int player1HP = 100;
    private int player1MaxHP = 100;
    private boolean player1HasHealthRegen = false;

    private int player2HP = 100;
    private int player2MaxHP = 100;
    private boolean player2HasHealthRegen = false;

    private int playerCount = 1;

    public PlayerSaveData() {}

    /**
     * 从玩家实体采集当前状态
     */
    public void captureFromPlayers(GameSceneEntityPlayer p1, GameSceneEntityPlayer p2) {
        if (p1 != null) {
            player1HP = p1.getHealth();
            player1MaxHP = p1.getMaxHealth();
            player1HasHealthRegen = p1.getBehavior(HealthRegenBehavior.class) != null;
        }
        if (p2 != null) {
            player2HP = p2.getHealth();
            player2MaxHP = p2.getMaxHealth();
            player2HasHealthRegen = p2.getBehavior(HealthRegenBehavior.class) != null;
        }
    }

    /**
     * 保存玩家状态到文件
     */
    public void save() {
        try {
            File dir = new File(SAVE_DIR);
            if (!dir.exists()) dir.mkdirs();

            Properties props = new Properties();
            props.setProperty("playerCount", String.valueOf(playerCount));
            props.setProperty("p1_hp", String.valueOf(player1HP));
            props.setProperty("p1_maxHP", String.valueOf(player1MaxHP));
            props.setProperty("p1_healthRegen", String.valueOf(player1HasHealthRegen));
            props.setProperty("p2_hp", String.valueOf(player2HP));
            props.setProperty("p2_maxHP", String.valueOf(player2MaxHP));
            props.setProperty("p2_healthRegen", String.valueOf(player2HasHealthRegen));

            try (FileOutputStream fos = new FileOutputStream(SAVE_FILE)) {
                props.store(fos, "Player State - Auto Saved");
            }
            System.out.println("[PlayerSave] 玩家状态已保存: P1_HP=" + player1HP + ", P1_Regen=" + player1HasHealthRegen);
        } catch (IOException e) {
            System.err.println("[PlayerSave] 保存失败: " + e.getMessage());
        }
    }

    /**
     * 从文件加载玩家状态
     * @return 是否成功加载
     */
    public boolean load() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            System.out.println("[PlayerSave] 无存档文件，使用初始状态");
            return false;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            Properties props = new Properties();
            props.load(fis);

            playerCount = Integer.parseInt(props.getProperty("playerCount", "1"));
            player1HP = Integer.parseInt(props.getProperty("p1_hp", "100"));
            player1MaxHP = Integer.parseInt(props.getProperty("p1_maxHP", "100"));
            player1HasHealthRegen = Boolean.parseBoolean(props.getProperty("p1_healthRegen", "false"));
            player2HP = Integer.parseInt(props.getProperty("p2_hp", "100"));
            player2MaxHP = Integer.parseInt(props.getProperty("p2_maxHP", "100"));
            player2HasHealthRegen = Boolean.parseBoolean(props.getProperty("p2_healthRegen", "false"));

            System.out.println("[PlayerSave] 玩家状态已加载: P1_HP=" + player1HP + ", P1_Regen=" + player1HasHealthRegen);
            return true;
        } catch (IOException e) {
            System.err.println("[PlayerSave] 加载失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 将加载的状态应用到玩家实体
     * @param p1 玩家1实体
     * @param p2 玩家2实体
     * @param player1MaxHPOverride 玩家1的HP上限（由角色决定），-1表示使用存档中的值
     * @param player2MaxHPOverride 玩家2的HP上限（由角色决定），-1表示使用存档中的值
     */
    public void applyToPlayers(GameSceneEntityPlayer p1, GameSceneEntityPlayer p2,
                              int player1MaxHPOverride, int player2MaxHPOverride) {
        if (p1 != null) {
            // 优先使用角色定义的HP上限
            int maxHP = (player1MaxHPOverride > 0) ? player1MaxHPOverride : player1MaxHP;
            // 通过HealthBehavior设置maxHP
            HealthBehavior hb1 = p1.getBehavior(HealthBehavior.class);
            if (hb1 != null) {
                hb1.setMaxHealth(maxHP);
            }
            // 当前HP不能超过上限
            p1.setHealth(Math.min(player1HP, maxHP));
            if (player1HasHealthRegen && p1.getBehavior(HealthRegenBehavior.class) == null) {
                p1.addBehavior(new HealthRegenBehavior(10, 5.0));
            }
        }
        if (p2 != null) {
            int maxHP = (player2MaxHPOverride > 0) ? player2MaxHPOverride : player2MaxHP;
            HealthBehavior hb2 = p2.getBehavior(HealthBehavior.class);
            if (hb2 != null) {
                hb2.setMaxHealth(maxHP);
            }
            p2.setHealth(Math.min(player2HP, maxHP));
            if (player2HasHealthRegen && p2.getBehavior(HealthRegenBehavior.class) == null) {
                p2.addBehavior(new HealthRegenBehavior(10, 5.0));
            }
        }
    }

    /**
     * 重载方法：使用存档中的HP上限
     */
    public void applyToPlayers(GameSceneEntityPlayer p1, GameSceneEntityPlayer p2) {
        applyToPlayers(p1, p2, -1, -1);
    }

    /**
     * 判断是否为非首次进入（有存档文件）
     */
    public boolean hasSaveData() {
        return new File(SAVE_FILE).exists();
    }

    // Getters
    public int getPlayer1HP() { return player1HP; }
    public int getPlayer1MaxHP() { return player1MaxHP; }
    public boolean isPlayer1HasHealthRegen() { return player1HasHealthRegen; }
    public int getPlayer2HP() { return player2HP; }
    public int getPlayer2MaxHP() { return player2MaxHP; }
    public boolean isPlayer2HasHealthRegen() { return player2HasHealthRegen; }
    public int getPlayerCount() { return playerCount; }

    public void setPlayerCount(int count) { this.playerCount = count; }
}
