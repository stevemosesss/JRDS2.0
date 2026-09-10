package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityMonster;

import javafx.scene.canvas.GraphicsContext;
import java.util.Random;

/**
 * 怪物攻击行为 - 撕咬
 * 对扇形区域内的玩家造成一次性伤害
 */
public class BiteAttackBehavior implements IBehavior {

    private GameSceneEntityMonster owner;
    private boolean active = true;
    
    private double attackInterval; // 攻击间隔
    private double timer = 0;
    private final Random random = new Random();
    
    // 攻击参数
    private final double radius = 200.0;
    private final double angleRange = 60.0; // 弧度60度
    private final int damage = 15;
    
    // 渲染状态
    private boolean isAttacking = false;
    private boolean hasDamagedThisCycle = false; // 标记本次攻击是否已造成过伤害
    private double effectTimer = 0;
    private final double effectDuration = 0.3;

    public BiteAttackBehavior() {
        // 随机生成 3~10s 的攻击间隔
        this.attackInterval = 3.0 + random.nextDouble() * 7.0;
    }

    @Override
    public String getName() {
        return "Bite Attack";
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
    }

    @Override
    public void update1(double deltaTime) {
        if (owner == null || !active) return;

        timer += deltaTime;
        if (timer >= attackInterval) {
            performBite();
            timer = 0;
            // 重新随机下次攻击间隔
            this.attackInterval = 3.0 + random.nextDouble() * 7.0;
        }

        if (isAttacking) {
            effectTimer += deltaTime;
            if (effectTimer >= effectDuration) {
                isAttacking = false;
                hasDamagedThisCycle = false; // 重置标记
                effectTimer = 0;
            }
        }
    }

    @Override
    public void update2(double deltaTime) {
    }

    private void performBite() {
        isAttacking = true;
        hasDamagedThisCycle = false; // 开始新攻击，重置标记
        effectTimer = 0;
        System.out.println("[Monster] " + owner.getMonsterName() + " 发动了撕咬攻击！");
        // 实际伤害逻辑由 GameSceneApp 在 checkMonsterAttacks 中处理
    }

    @Override
    public void render(GraphicsContext gc) {
        // 渲染逻辑移至 GameSceneRenderer
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    // ====== Getters for Renderer/App ======
    public boolean isAttacking() { return isAttacking; }
    public boolean hasDamaged() { return hasDamagedThisCycle; }
    public void setHasDamaged(boolean val) { this.hasDamagedThisCycle = val; }
    public double getRadius() { return radius; }
    public double getAngleRange() { return angleRange; }
    public int getDamage() { return damage; }
    public GameSceneEntityMonster getOwner() { return owner; }
}
