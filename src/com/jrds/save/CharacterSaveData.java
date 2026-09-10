package com.jrds.save;

import java.io.*;
import java.util.Properties;

/**
 * 角色选择数据持久化
 * 保存/读取玩家选择的角色信息（名字、描述、颜色、PNG路径）
 * 用于在不同游戏会话间保持角色选择的一致性
 */
public class CharacterSaveData {

    private static final String SAVE_DIR = "level";
    private static final String SAVE_FILE = "level" + File.separator + "character_data.properties";

    // 玩家1角色数据
    private String player1Name = "";
    private String player1Description = "";
    private String player1Color = "";  // 格式: "r,g,b"
    private String player1ImagePath = "";
    private int player1MaxHP = 100;  // 角色基础HP上限

    // 玩家2角色数据
    private String player2Name = "";
    private String player2Description = "";
    private String player2Color = "";
    private String player2ImagePath = "";
    private int player2MaxHP = 100;

    private int playerCount = 1;

    public CharacterSaveData() {}

    /**
     * 从PlayerCharacterManager采集当前角色选择
     */
    public void captureFromManager() {
        PlayerCharacterManager manager = PlayerCharacterManager.getInstance();
        if (manager.getPlayer1Character() != null) {
            PlayerCharacterManager.CharacterInfo info = manager.getPlayer1Character();
            player1Name = info.getName();
            player1Description = info.getDescription();
            player1Color = colorToString(info.getColor());
            player1ImagePath = info.getImagePath();
            // 根据角色名获取HP上限
            player1MaxHP = getCharacterMaxHP(info.getName());
        }
        if (manager.getPlayer2Character() != null) {
            PlayerCharacterManager.CharacterInfo info = manager.getPlayer2Character();
            player2Name = info.getName();
            player2Description = info.getDescription();
            player2Color = colorToString(info.getColor());
            player2ImagePath = info.getImagePath();
            player2MaxHP = getCharacterMaxHP(info.getName());
        }
        playerCount = PlayerCharacterManager.getInstance().getPlayer2Character() != null ? 2 : 1;
    }

    /**
     * 根据角色名获取HP上限
     * 战士: 150, 杀手: 80
     */
    private int getCharacterMaxHP(String name) {
        if (name == null) return 100;
        if (name.contains("战士") || name.contains("Warrior")) return 150;
        if (name.contains("杀手") || name.contains("Assassin")) return 80;
        return 100;
    }

    /**
     * Color转字符串格式
     */
    private String colorToString(javafx.scene.paint.Color color) {
        if (color == null) return "100,100,100";
        return (int)(color.getRed()*255) + "," + (int)(color.getGreen()*255) + "," + (int)(color.getBlue()*255);
    }

    /**
     * 保存角色数据到文件
     */
    public void save() {
        try {
            File dir = new File(SAVE_DIR);
            if (!dir.exists()) dir.mkdirs();

            Properties props = new Properties();
            props.setProperty("playerCount", String.valueOf(playerCount));

            // 玩家1
            props.setProperty("p1_name", player1Name);
            props.setProperty("p1_description", player1Description);
            props.setProperty("p1_color", player1Color);
            props.setProperty("p1_imagePath", player1ImagePath);
            props.setProperty("p1_maxHP", String.valueOf(player1MaxHP));

            // 玩家2
            props.setProperty("p2_name", player2Name);
            props.setProperty("p2_description", player2Description);
            props.setProperty("p2_color", player2Color);
            props.setProperty("p2_imagePath", player2ImagePath);
            props.setProperty("p2_maxHP", String.valueOf(player2MaxHP));

            try (FileOutputStream fos = new FileOutputStream(SAVE_FILE)) {
                props.store(fos, "Character Selection Data");
            }
            System.out.println("[CharacterSave] 角色数据已保存: P1=" + player1Name + ", P2=" + player2Name);
        } catch (IOException e) {
            System.err.println("[CharacterSave] 保存失败: " + e.getMessage());
        }
    }

    /**
     * 从文件加载角色数据
     * @return 是否成功加载
     */
    public boolean load() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            System.out.println("[CharacterSave] 无角色存档文件");
            return false;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            Properties props = new Properties();
            props.load(fis);

            playerCount = Integer.parseInt(props.getProperty("playerCount", "1"));

            // 玩家1
            player1Name = props.getProperty("p1_name", "");
            player1Description = props.getProperty("p1_description", "");
            player1Color = props.getProperty("p1_color", "100,100,100");
            player1ImagePath = props.getProperty("p1_imagePath", "");
            player1MaxHP = Integer.parseInt(props.getProperty("p1_maxHP", "100"));

            // 玩家2
            player2Name = props.getProperty("p2_name", "");
            player2Description = props.getProperty("p2_description", "");
            player2Color = props.getProperty("p2_color", "100,100,100");
            player2ImagePath = props.getProperty("p2_imagePath", "");
            player2MaxHP = Integer.parseInt(props.getProperty("p2_maxHP", "100"));

            System.out.println("[CharacterSave] 角色数据已加载: P1=" + player1Name + ", P2=" + player2Name);
            return true;
        } catch (IOException | NumberFormatException e) {
            System.err.println("[CharacterSave] 加载失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 将加载的角色数据应用到PlayerCharacterManager
     */
    public void applyToManager() {
        PlayerCharacterManager manager = PlayerCharacterManager.getInstance();

        if (!player1Name.isEmpty()) {
            javafx.scene.paint.Color color = stringToColor(player1Color);
            manager.setPlayer1Character(new PlayerCharacterManager.CharacterInfo(
                    player1Name, player1Description, color, player1ImagePath));
        }

        if (playerCount == 2 && !player2Name.isEmpty()) {
            javafx.scene.paint.Color color = stringToColor(player2Color);
            manager.setPlayer2Character(new PlayerCharacterManager.CharacterInfo(
                    player2Name, player2Description, color, player2ImagePath));
        }
    }

    /**
     * 字符串转Color
     */
    private javafx.scene.paint.Color stringToColor(String colorStr) {
        if (colorStr == null || colorStr.isEmpty()) return javafx.scene.paint.Color.rgb(100, 100, 100);
        try {
            String[] parts = colorStr.split(",");
            int r = Integer.parseInt(parts[0].trim());
            int g = Integer.parseInt(parts[1].trim());
            int b = Integer.parseInt(parts[2].trim());
            return javafx.scene.paint.Color.rgb(r, g, b);
        } catch (Exception e) {
            return javafx.scene.paint.Color.rgb(100, 100, 100);
        }
    }

    /**
     * 获取玩家1的HP上限（由角色决定）
     */
    public int getPlayer1MaxHP() {
        return player1MaxHP;
    }

    /**
     * 获取玩家2的HP上限（由角色决定）
     */
    public int getPlayer2MaxHP() {
        return player2MaxHP;
    }

    /**
     * 判断是否有角色存档
     */
    public boolean hasData() {
        return new File(SAVE_FILE).exists() && !player1Name.isEmpty();
    }

    // Getters
    public String getPlayer1Name() { return player1Name; }
    public String getPlayer1Description() { return player1Description; }
    public String getPlayer1Color() { return player1Color; }
    public String getPlayer1ImagePath() { return player1ImagePath; }
    public String getPlayer2Name() { return player2Name; }
    public String getPlayer2Description() { return player2Description; }
    public String getPlayer2Color() { return player2Color; }
    public String getPlayer2ImagePath() { return player2ImagePath; }
    public int getPlayerCount() { return playerCount; }
}
