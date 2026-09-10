package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

/**
 * 碰撞行为组件 - 负责检测和计算碰撞
 * 不涉及碰撞后的效果，只提供碰撞状态和碰撞箱
 */
public class CollisionBehavior implements IBehavior {

    private Entity owner;
    private boolean active = true;
    private double padding = 0; // 碰撞箱内缩或外扩的边距

    public CollisionBehavior() {
    }

    public CollisionBehavior(double padding) {
        this.padding = padding;
    }

    @Override
    public String getName() {
        return "Collision";
    }

    @Override
    public void onAttach(Entity owner) {
        this.owner = owner;
    }

    @Override
    public void onDetach() {
        this.owner = null;
    }

    @Override
    public void update1(double deltaTime) {
        // 碰撞组件通常不需要每帧主动更新逻辑，除非有动态调整碰撞箱的需求
    }

    @Override
    public void update2(double deltaTime) {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 调试用：可以绘制碰撞箱
        /*
        gc.setStroke(javafx.scene.paint.Color.RED);
        Rectangle box = getCollisionBox();
        gc.strokeRect(box.getX(), box.getY(), box.getWidth(), box.getHeight());
        */
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * 获取碰撞箱
     */
    public Rectangle getCollisionBox() {
        if (owner == null) return new Rectangle(0, 0, 0, 0);
        return new Rectangle(
            owner.getX() - padding / 2,
            owner.getY() - padding / 2,
            owner.getWidth() + padding,
            owner.getHeight() + padding
        );
    }

    /**
     * 检测是否与另一个实体发生碰撞
     */
    public boolean checkCollision(Entity other) {
        if (!active || owner == null || other == null) return false;
        
        CollisionBehavior otherCollision = other.getBehavior(CollisionBehavior.class);
        if (otherCollision != null) {
            return getCollisionBox().getBoundsInLocal().intersects(
                otherCollision.getCollisionBox().getBoundsInLocal()
            );
        } else {
            // 如果对方没有碰撞组件，退而求其次使用其基本坐标和尺寸
            Rectangle otherBox = new Rectangle(other.getX(), other.getY(), other.getWidth(), other.getHeight());
            return getCollisionBox().getBoundsInLocal().intersects(otherBox.getBoundsInLocal());
        }
    }
}
