package com.jrds.entity;

import com.jrds.core.Entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

/**
 * 传送门实体 - 通关后生成
 * 玩家靠近按E键返回地牢场景
 */
public class Portal extends Entity {

    private boolean playerNearby = false;
    private double animPhase = 0; // 旋转动画相位

    // 预留：传送门图标资源
    private static final String PORTAL_ICON_PATH = "file:portal_icon.png";
    private Image portalImage;

    public Portal(double x, double y) {
        super(x, y);
        this.width = 60;
        this.height = 80;
        tryLoadPortalIcon();
    }

    private void tryLoadPortalIcon() {
        try {
            portalImage = new Image(PORTAL_ICON_PATH);
            System.out.println("[Portal] 传送门图标加载成功");
        } catch (Exception e) {
            portalImage = null;
        }
    }

    /**
     * 检测玩家是否在传送门附近（30px范围）
     */
    public boolean checkPlayerNearby(GameSceneEntityPlayer player) {
        if (player == null) return false;

        double portalCX = x + width / 2;
        double portalCY = y + height / 2;
        double playerCX = player.getX() + player.getWidth() / 2;
        double playerCY = player.getY() + player.getHeight() / 2;

        double dist = Math.sqrt(Math.pow(portalCX - playerCX, 2) + Math.pow(portalCY - playerCY, 2));
        playerNearby = dist <= 30 + Math.max(width, height) / 2;
        return playerNearby;
    }

    public boolean isPlayerNearby() { return playerNearby; }

    public void setPlayerNearby(boolean nearby) { this.playerNearby = nearby; }

    /**
     * 更新动画
     */
    public void updateAnimation(double deltaTime) {
        animPhase += deltaTime * 3.0;
    }

    @Override
    public void render(GraphicsContext gc) {
        double cx = x + width / 2;
        double cy = y + height / 2;

        // if (portalImage != null) {
        //     gc.drawImage(portalImage, x, y, width, height);
        // } else {
            // 外圈 - 紫色旋转光环
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(Math.toDegrees(animPhase * 30));

            gc.setStroke(Color.rgb(160, 80, 255, 0.8));
            gc.setLineWidth(3);
            gc.strokeOval(-width / 2, -height / 2, width, height);

            // 内圈 - 亮紫色
            gc.setStroke(Color.rgb(200, 130, 255, 0.6));
            gc.setLineWidth(2);
            gc.strokeOval(-width / 3, -height / 3, width * 2 / 3, height * 2 / 3);

            // 中心光晕
            gc.setFill(Color.rgb(180, 100, 255, 0.3 + 0.1 * Math.sin(animPhase * 2)));
            gc.fillOval(-width / 4, -height / 4, width / 2, height / 2);

            gc.restore();
        // }

        // 玩家靠近时显示E键提示
        if (playerNearby) {
            gc.setFill(Color.rgb(200, 160, 255, 0.9));
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 14));
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.fillText("[E] 进入传送门", cx, y - 10);
        }
    }

    @Override
    public Color getColor() {
        return Color.rgb(160, 80, 255);
    }
}
