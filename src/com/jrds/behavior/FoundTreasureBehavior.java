package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.TreasureChest;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * 发现宝箱状态组件
 * 当玩家靠近宝箱时挂载此组件
 * 渲染白底感叹号符号，预留图标资源png加载方法
 */
public class FoundTreasureBehavior implements IBehavior {

    private Entity owner;
    private boolean active = true;
    private TreasureChest chest; // 关联的宝箱

    // 预留：感叹号图标png路径
    private static final String ICON_PATH = "file:exclamation_icon.png";

    public FoundTreasureBehavior(TreasureChest chest) {
        this.chest = chest;
    }

    @Override
    public String getName() { return "FoundTreasure"; }

    @Override
    public void onAttach(Entity owner) {
        this.owner = owner;
        System.out.println("[FoundTreasure] 玩家发现了宝箱！");
    }

    @Override
    public void onDetach() {
        this.owner = null;
    }

    @Override
    public void update1(double deltaTime) {
        // 检查宝箱是否已打开或玩家是否离开
        if (chest != null && chest.isOpened()) {
            this.active = false;
        }
    }

    @Override
    public void update2(double deltaTime) {}

    @Override
    public void render(GraphicsContext gc) {
        if (!active || owner == null) return;

        double px = owner.getX() + owner.getWidth() / 2;
        double py = owner.getY() - 25;

        // 白底圆形背景
        gc.setFill(Color.WHITE);
        gc.fillOval(px - 10, py - 10, 20, 20);

        // 感叹号
        gc.setFill(Color.rgb(230, 150, 30));
        gc.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("!", px, py + 5);

        // E键提示
        gc.setFill(Color.rgb(255, 220, 100));
        gc.setFont(Font.font("Arial", 10));
        gc.fillText("[E]", px, py + 18);
    }

    @Override
    public boolean isActive() { return active; }

    @Override
    public void setActive(boolean active) { this.active = active; }

    public TreasureChest getChest() { return chest; }
}
