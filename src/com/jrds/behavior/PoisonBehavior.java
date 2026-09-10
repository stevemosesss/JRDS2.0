package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityPlayer;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * 中毒效果状态组件
 * 玩家被Boss毒液命中后挂载
 * 渲染绿色小水滴形状状态图标
 */
public class PoisonBehavior implements IBehavior {

    private Entity owner;
    private boolean active = true;

    private int damagePerTick = 2;      // 每次扣血量
    private double tickInterval = 1.0;  // 每秒扣血
    private double tickTimer = 0;
    private double duration;            // 中毒持续时间
    private double elapsed = 0;

    public PoisonBehavior() {
        this(5.0); // 默认5秒
    }

    public PoisonBehavior(double duration) {
        this.duration = duration;
    }

    @Override
    public String getName() { return "Poison"; }

    @Override
    public void onAttach(Entity owner) {
        this.owner = owner;
        System.out.println("[Poison] 中毒效果已挂载，持续" + duration + "秒");
    }

    @Override
    public void onDetach() {
        this.owner = null;
    }

    @Override
    public void update1(double deltaTime) {
        if (!active || owner == null) return;

        elapsed += deltaTime;
        if (elapsed >= duration) {
            active = false;
            System.out.println("[Poison] 中毒效果已消退");
            return;
        }

        tickTimer += deltaTime;
        if (tickTimer >= tickInterval) {
            tickTimer -= tickInterval;
            if (owner instanceof GameSceneEntityPlayer) {
                GameSceneEntityPlayer player = (GameSceneEntityPlayer) owner;
                int hp = player.getHealth();
                player.setHealth(Math.max(0, hp - damagePerTick));
            }
        }
    }

    @Override
    public void update2(double deltaTime) {}

    @Override
    public void render(GraphicsContext gc) {
        if (!active || owner == null) return;

        // 绘制绿色小水滴状态图标
        double ix = owner.getX() + owner.getWidth() + 2;
        double iy = owner.getY() - 5;

        gc.save();
        gc.setFill(Color.rgb(50, 220, 50, 0.9));

        // 水滴形状：上方尖角 + 下方圆形
        gc.beginPath();
        gc.moveTo(ix + 4, iy);           // 顶部尖端
        gc.quadraticCurveTo(ix + 10, iy + 6, ix + 8, iy + 10);
        gc.quadraticCurveTo(ix + 4, iy + 14, ix, iy + 10);
        gc.quadraticCurveTo(ix - 2, iy + 6, ix + 4, iy);
        gc.fill();

        // 高光
        gc.setFill(Color.rgb(150, 255, 150, 0.6));
        gc.fillOval(ix + 2, iy + 5, 3, 3);
        gc.restore();
    }

    @Override
    public boolean isActive() { return active; }

    @Override
    public void setActive(boolean active) { this.active = active; }
}
