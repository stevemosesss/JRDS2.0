package com.jrds.behavior;

import com.jrds.core.Bullet;
import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityMonster;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 怪物攻击行为 - 喷射
 * 向扇形区域发射毒液子弹
 */
public class SpitAttackBehavior implements IBehavior {

    private GameSceneEntityMonster owner;
    private boolean active = true;
    
    private double attackInterval = 4.0; // 喷射间隔较固定
    private double timer = 0;
    private final Random random = new Random();
    
    private List<VenomBullet> bullets = new ArrayList<>();

    /**
     * 毒液子弹实体类 - 继承自 Bullet
     */
    public static class VenomBullet extends Bullet {
        private double distanceTraveled = 0;
        private final double maxRange = 400.0;

        public VenomBullet(double x, double y, double dx, double dy, double speed, int damage, String ownerName) {
            super(x, y, dx, dy, speed, damage, ownerName);
            // 毒液子弹尺寸 40*20
            this.width = 40;
            this.height = 20;
        }

        @Override
        public void update(double deltaTime) {
            if (!active || markedForRemoval) return;
            
            double moveX = getDx() * getSpeed() * deltaTime;
            double moveY = getDy() * getSpeed() * deltaTime;
            
            x += moveX;
            y += moveY;
            
            distanceTraveled += Math.sqrt(moveX * moveX + moveY * moveY);
            //减小射程，避免超出屏幕
            if (distanceTraveled >= maxRange-100 || x < -100 || x > 1200 || y < -100 || y > 800) {
                markForRemoval();
            }
        }
    }

    @Override
    public String getName() {
        return "Spit Attack";
    }

    @Override
    public void onAttach(Entity owner) {
        if (owner instanceof GameSceneEntityMonster) {
            this.owner = (GameSceneEntityMonster) owner;
        }
    }

    @Override
    public void onDetach() {
        this.owner = null;
        bullets.clear();
    }

    @Override
    public void update1(double deltaTime) {
        if (owner == null || !active) return;

        timer += deltaTime;
        if (timer >= attackInterval) {
            fireVenom();
            timer = 0;
        }

        // 更新子弹
        Iterator<VenomBullet> it = bullets.iterator();
        while (it.hasNext()) {
            VenomBullet b = it.next();
            b.update(deltaTime);
            if (b.isMarkedForRemoval()) {
                it.remove();
            }
        }
    }

    @Override
    public void update2(double deltaTime) {
    }

    private void fireVenom() {
        System.out.println("[Monster] " + owner.getMonsterName() + " 喷射了毒液！");
        
        double startX = owner.getX() + owner.getWidth() / 2;
        double startY = owner.getY() + owner.getHeight() / 2;
        
        // 发射 3~5 颗毒液子弹
        int count = 3 + random.nextInt(3); // 3, 4, 5
        double baseAngle = Math.atan2(owner.getAttackDy(), owner.getAttackDx());
        double coneAngle = Math.toRadians(45.0); // 45度扇形

        for (int i = 0; i < count; i++) {
            // 在攻击方向为轴的45度区域内随机一个角度
            double randomOffset = (random.nextDouble() - 0.5) * coneAngle;
            double finalAngle = baseAngle + randomOffset;
            
            double bulletDx = Math.cos(finalAngle);
            double bulletDy = Math.sin(finalAngle);

            bullets.add(new VenomBullet(
                startX, startY, 
                bulletDx, bulletDy, 
                200.0, // 速度
                8,    // 伤害
                owner.getMonsterName()
            ));
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        // 子弹渲染由 GameSceneRenderer 统一处理
    }

    public List<VenomBullet> getBullets() {
        return bullets;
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
