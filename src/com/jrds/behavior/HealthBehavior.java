package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;

import javafx.scene.canvas.GraphicsContext;

/**
 * 血量行为组件 - 具有通用的扣血和死亡逻辑
 * 适用于玩家和怪物
 */
public class HealthBehavior implements IBehavior {

    private Entity owner;
    private boolean active = true;
    
    private int health;
    private int maxHealth;
    private boolean dead = false;
    
    // 受击效果
    private double hitFlashTimer = 0;
    private static final double FLASH_DURATION = 0.15;

    public HealthBehavior(int maxHP) {
        this.maxHealth = maxHP;
        this.health = maxHP;
    }

    @Override
    public String getName() {
        return "Health";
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
        if (hitFlashTimer > 0) {
            hitFlashTimer -= deltaTime;
        }
    }

    @Override
    public void update2(double deltaTime) {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 血条渲染由 Renderer 统一处理，但组件内部可以提供受击闪烁的状态
    }

    /**
     * 受到伤害
     */
    public void takeDamage(int damage) {
        if (dead || !active) return;
        
        this.health -= damage;
        this.hitFlashTimer = FLASH_DURATION;
        
        System.out.println("[Health] " + (owner != null ? owner.getClass().getSimpleName() : "Unknown") + 
                           " 受到 " + damage + " 点伤害，剩余血量: " + health);
        
        if (this.health <= 0) {
            this.health = 0;
            die();
        }
    }

    /**
     * 执行死亡逻辑
     */
    private void die() {
        this.dead = true;
        if (owner != null) {
            owner.setActive(false);
            owner.markForRemoval();
            System.out.println("[Health] " + owner.getClass().getSimpleName() + " 已死亡并标记移除");
        }
    }

    // ====== Getters & Setters ======
    
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }
    
    public int getMaxHealth() { return maxHealth; }
    public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; }
    
    public boolean isDead() { return dead; }
    public double getHitFlashTimer() { return hitFlashTimer; }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }
}
