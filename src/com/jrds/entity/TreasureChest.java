package com.jrds.entity;

import com.jrds.behavior.FoundTreasureBehavior;
import com.jrds.behavior.HealthRegenBehavior;
import com.jrds.core.Entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * 宝箱实体 - 继承Entity
 * 橙色矩形，放置在宝箱房间中央
 * 玩家靠近20px内触发"发现宝箱"状态
 * 按E键打开宝箱获得生命恢复效果
 */
public class TreasureChest extends Entity {

    private boolean opened = false;           // 宝箱是否已打开
    private boolean playerNearby = false;     // 玩家是否在附近
    private Image chestImage;                 // 预留：宝箱图标资源

    // 预留：宝箱图标png加载路径
    private static final String CHEST_ICON_PATH = "file:treasure_chest_icon.png";

    public TreasureChest(double x, double y) {
        super(x, y);
        this.width = 48;
        this.height = 40;
        tryLoadChestIcon();
    }

    /**
     * 预留：加载宝箱图标png资源
     */
    private void tryLoadChestIcon() {
        try {
            chestImage = new Image(CHEST_ICON_PATH);
            if (chestImage.isError()) {
                chestImage = null;
            }
        } catch (Exception e) {
            chestImage = null;
        }
    }

    /**
     * 检测玩家是否在宝箱附近（20px碰撞箱）
     */
    public boolean checkPlayerNearby(GameSceneEntityPlayer player) {
        if (opened || player == null) return false;

        double chestCX = x + width / 2;
        double chestCY = y + height / 2;
        double playerCX = player.getX() + player.getWidth() / 2;
        double playerCY = player.getY() + player.getHeight() / 2;

        double dist = Math.sqrt(Math.pow(chestCX - playerCX, 2) + Math.pow(chestCY - playerCY, 2));
        playerNearby = dist <= 20 + Math.max(width, height) / 2;
        return playerNearby;
    }

    /**
     * 打开宝箱 - 给玩家添加生命恢复组件
     */
    public void open(GameSceneEntityPlayer player) {
        if (opened || !playerNearby) return;

        opened = true;
        System.out.println("[TreasureChest] 宝箱已打开！玩家获得生命恢复效果");

        // 给玩家添加生命恢复组件
        HealthRegenBehavior regen = new HealthRegenBehavior(10, 5.0);
        player.addBehavior(regen);

        // 移除发现宝箱状态组件（如果有的话）
        FoundTreasureBehavior found = player.getBehavior(FoundTreasureBehavior.class);
        if (found != null) {
            player.removeBehavior(found);
        }
    }

    public boolean isOpened() { return opened; }
    public boolean isPlayerNearby() { return playerNearby; }

    @Override
    public void render(GraphicsContext gc) {
        if (opened) {
            // 已打开：绘制暗淡的空宝箱
            gc.setFill(Color.rgb(100, 70, 20, 0.5));
            gc.fillRect(x, y, width, height);
            gc.setStroke(Color.rgb(80, 50, 10, 0.5));
            gc.setLineWidth(2);
            gc.strokeRect(x, y, width, height);
        } else {
            // 未打开：绘制橙色宝箱
            if (chestImage != null) {
                gc.drawImage(chestImage, x, y, width, height);
            } else {
                // 默认：橙色矩形宝箱
                gc.setFill(Color.rgb(230, 150, 30));
                gc.fillRect(x, y, width, height);

                // 宝箱边框
                gc.setStroke(Color.rgb(180, 100, 10));
                gc.setLineWidth(2);
                gc.strokeRect(x, y, width, height);

                // 宝箱锁扣
                gc.setFill(Color.rgb(200, 180, 50));
                gc.fillRect(x + width / 2 - 4, y + height / 2 - 3, 8, 6);

                // 宝箱横条
                gc.setStroke(Color.rgb(180, 100, 10));
                gc.setLineWidth(2);
                gc.strokeLine(x, y + height / 2, x + width, y + height / 2);
            }

            // 如果玩家在附近，绘制感叹号提示
            if (playerNearby) {
                drawExclamationMark(gc);
            }
        }
    }

    /**
     * 绘制白底感叹号符号（发现宝箱提示）
     * 预留图标资源png加载方法
     */
    private void drawExclamationMark(GraphicsContext gc) {
        double markX = x + width / 2;
        double markY = y - 30;

        // 白色圆形背景
        gc.setFill(Color.WHITE);
        gc.fillOval(markX - 12, markY - 12, 24, 24);

        // 感叹号
        gc.setFill(Color.rgb(230, 150, 30));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("!", markX, markY + 7);

        // E键提示
        gc.setFill(Color.rgb(255, 255, 200));
        gc.setFont(Font.font("Arial", 11));
        gc.fillText("按E打开", markX, markY + 25);
    }

    @Override
    public Color getColor() {
        return opened ? Color.rgb(100, 70, 20) : Color.rgb(230, 150, 30);
    }
}
