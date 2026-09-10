package com.jrds.save;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * 玩家角色管理器 - Singleton 模式
 * 负责在场景间传递玩家选择的角色信息
 */
public class PlayerCharacterManager {
    
    private static PlayerCharacterManager instance;
    
    // 存储玩家1和玩家2的选择
    private CharacterInfo player1Character;
    private CharacterInfo player2Character;
    
    private PlayerCharacterManager() {}
    
    public static PlayerCharacterManager getInstance() {
        if (instance == null) {
            instance = new PlayerCharacterManager();
        }
        return instance;
    }
    
    public void setPlayer1Character(CharacterInfo info) {
        this.player1Character = info;
    }
    
    public void setPlayer2Character(CharacterInfo info) {
        this.player2Character = info;
    }
    
    public CharacterInfo getPlayer1Character() {
        return player1Character;
    }
    
    public CharacterInfo getPlayer2Character() {
        return player2Character;
    }
    
    /**
     * 角色信息传输类
     */
    public static class CharacterInfo {
        private final String name;
        private final String description;
        private final Color color;
        private final String imagePath;
        private Image playerImage;

        public CharacterInfo(String name, String description, Color color, String imagePath) {
            this.name = name;
            this.description = description;
            this.color = color;
            this.imagePath = imagePath;
            
            // 提前加载图片，避免游戏中卡顿
            if (imagePath != null && !imagePath.isEmpty()) {
                try {
                    this.playerImage = new Image(imagePath);
                } catch (Exception e) {
                    System.err.println("无法加载角色图片: " + imagePath);
                }
            }
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public Color getColor() { return color; }
        public String getImagePath() { return imagePath; }
        public Image getPlayerImage() { return playerImage; }
    }
}
