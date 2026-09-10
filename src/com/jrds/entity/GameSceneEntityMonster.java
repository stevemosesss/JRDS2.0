package com.jrds.entity;

import com.jrds.behavior.CollisionBehavior;
import com.jrds.behavior.HealthBehavior;
import com.jrds.behavior.MonsterMovementBehavior;
import com.jrds.core.Entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * 怪物实体类 - 继承自基类Entity
 * 使用组件化设计：碰撞、血量等逻辑均拆分为行为组件
 */
public class GameSceneEntityMonster extends Entity {

    // ====== 怪物属性 ======
    private String monsterName;
    private double speed;
    private double attackDx = -1.0; // 攻击方向向量X (默认向左)
    private double attackDy = 0.0;  // 攻击方向向量Y
    
    public GameSceneEntityMonster(String name, double x, double y, int hp) {
        this(name, x, y, hp, -1.0, 0.0);
    }

    public GameSceneEntityMonster(String name, double x, double y, int hp, double adx, double ady) {
        super(x, y);
        this.monsterName = name;
        this.width = 40;
        this.height = 40;
        this.speed = 100.0; // 默认速度
        this.attackDx = adx;
        this.attackDy = ady;
        
        // 初始化行为组件
        addBehavior(new HealthBehavior(hp));
        addBehavior(new CollisionBehavior(4.0)); // 碰撞箱比渲染大小大4像素
        addBehavior(new MonsterMovementBehavior()); // 添加智能移动组件
        
        System.out.println("[Monster] 怪物生成: " + name + " HP:" + hp + " 初始攻击方向:(" + adx + "," + ady + ")");
    }

    /**
     * 更新怪物逻辑
     */
    @Override
    public void update(double deltaTime) {
        if (!active) return;
        super.update(deltaTime); // 更新所有行为组件
    }

    /**
     * 获取碰撞箱 - 委托给 CollisionBehavior
     */
    public Rectangle getCollisionBox() {
        CollisionBehavior cb = getBehavior(CollisionBehavior.class);
        return cb != null ? cb.getCollisionBox() : new Rectangle(x, y, width, height);
    }

    /**
     * 受到伤害 - 委托给 HealthBehavior
     */
    public void takeDamage(int damage) {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        if (hb != null) {
            hb.takeDamage(damage);
        }
    }

    @Override
    public Color getColor() {
        return Color.RED;
    }

    // ====== Getters & Setters ======
    public String getMonsterName() { return monsterName; }
    
    public int getHealth() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getHealth() : 0;
    }
    
    public int getMaxHealth() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getMaxHealth() : 0;
    }
    
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    
    public double getAttackDx() { return attackDx; }
    public double getAttackDy() { return attackDy; }
    public void setAttackDirection(double dx, double dy) {
        this.attackDx = dx;
        this.attackDy = dy;
    }
    
    public double getHitFlashTimer() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getHitFlashTimer() : 0;
    }

    @Override
    public void render(GraphicsContext gc) {
        // 由 GameSceneRenderer 处理
    }
}

