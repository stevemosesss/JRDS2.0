package com.jrds.behavior;

import com.jrds.core.Bullet;
import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityPlayer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * 自动射击行为组件
 * 现在管理实体子弹 (Bullet.java)
 */
public class ShootingBehavior implements IBehavior {

    private GameSceneEntityPlayer owner;
    private boolean active = true;
    private double fireTimer = 0;
    private double fireRate = 0.4; // 射速
    
    // 子弹实体列表
    private List<Bullet> bullets = new ArrayList<>();

    @Override
    public String getName() {
        return "Auto Shooting";
    }

    @Override
    public void onAttach(Entity owner) {
        if (owner instanceof GameSceneEntityPlayer) {
            this.owner = (GameSceneEntityPlayer) owner;
            System.out.println("[Behavior] 自动射击组件已挂载到: " + this.owner.getEntityName());
        }
    }

    @Override
    public void onDetach() {
        this.owner = null;
        bullets.clear();
    }

    @Override
    public void update1(double deltaTime) {
        commonUpdate(deltaTime);
    }

    @Override
    public void update2(double deltaTime) {
        commonUpdate(deltaTime);
    }

    private void commonUpdate(double deltaTime) {
        if (owner == null || !active) return;

        // 1. 处理射击冷却
        fireTimer += deltaTime;
        if (fireTimer >= fireRate) {
            fireBullet();
            fireTimer = 0;
        }

        // 2. 更新所有子弹实体
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.update(deltaTime);
            if (b.isMarkedForRemoval()) {
                it.remove();
            }
        }
    }

    private void fireBullet() {
        double startX = owner.getX() + owner.getWidth() / 2 - 4; // 居中发射
        double startY = owner.getY() + owner.getHeight() / 2 - 4;
        
        bullets.add(new Bullet(
            startX, startY, 
            owner.getAttackDx(), owner.getAttackDy(), 
            450.0, // 速度
            10,    // 伤害
            owner.getEntityName()
        ));
    }

    /**
     * 获取当前管理的子弹列表 (用于碰撞检测)
     */
    public List<Bullet> getBullets() {
        return bullets;
    }

    @Override
    public void render(GraphicsContext gc) {
        // 渲染逻辑移至 GameSceneRenderer，但在组件内保留渲染调用以支持旧架构
        // 实际上 Renderer 会遍历组件调用此方法
        for (Bullet b : bullets) {
            // 注意：这里不再由子弹自己渲染，而是通过渲染器
            // 但为了兼容现有架构，我们在这里调用渲染器的静态方法或让渲染器处理
        }
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }
}
