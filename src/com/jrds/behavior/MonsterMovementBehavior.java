package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityMonster;

import java.util.Random;
import javafx.scene.canvas.GraphicsContext;

/**
 * 怪物智能移动组件
 * 实现 2~5 秒周期的随机移动或追击移动
 */
public class MonsterMovementBehavior implements IBehavior {

    private GameSceneEntityMonster owner;
    private boolean active = true;
    private final Random random = new Random();

    // 状态管理
    private enum State { IDLING, MOVING }
    private State currentState = State.IDLING;

    // 计时器
    private double decisionTimer = 0;
    private double nextDecisionTime;

    // 目标位置
    private double targetX, targetY;
    private final double arrivalThreshold = 5.0; // 到达判定阈值

    public MonsterMovementBehavior() {
        // 初始决策时间 2~5s
        this.nextDecisionTime = 2.0 + random.nextDouble() * 3.0;
    }

    @Override
    public String getName() {
        return "Monster AI Movement";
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

        switch (currentState) {
            case IDLING:
                updateIdling(deltaTime);
                break;
            case MOVING:
                updateMoving(deltaTime);
                break;
        }
    }

    private void updateIdling(double deltaTime) {
        decisionTimer += deltaTime;
        if (decisionTimer >= nextDecisionTime) {
            makeDecision();
            decisionTimer = 0;
        }
    }

    private void updateMoving(double deltaTime) {
        double dx = targetX - owner.getX();
        double dy = targetY - owner.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= arrivalThreshold) {
            // 到达目标，解锁并重新开始计时
            currentState = State.IDLING;
            nextDecisionTime = 2.0 + random.nextDouble() * 3.0;
            System.out.println("[AI] " + owner.getMonsterName() + " 已到达目标位置");
        } else {
            // 继续移动
            double speed = owner.getSpeed();
            owner.setX(owner.getX() + (dx / distance) * speed * deltaTime);
            owner.setY(owner.getY() + (dy / distance) * speed * deltaTime);
        }
    }

    private void makeDecision() {
        int choice = random.nextInt(2); // 0 或 1

        if (choice == 0) {
            // 指令1：朝当前攻击方向移动100像素
            double adx = owner.getAttackDx();
            double ady = owner.getAttackDy();
            targetX = owner.getX() + adx * 100;
            targetY = owner.getY() + ady * 100;
            System.out.println("[AI] " + owner.getMonsterName() + " 指令1: 追击移动");
        } else {
            // 指令2：随机方向移动50像素
            double angle = random.nextDouble() * Math.PI * 2;
            targetX = owner.getX() + Math.cos(angle) * 50;
            targetY = owner.getY() + Math.sin(angle) * 50;
            System.out.println("[AI] " + owner.getMonsterName() + " 指令2: 随机徘徊");
        }

        // 边界约束计算 (简单防止移出屏幕)
        targetX = Math.max(50, Math.min(974, targetX));
        targetY = Math.max(50, Math.min(600, targetY));

        currentState = State.MOVING;
    }

    @Override
    public void update2(double deltaTime) {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 渲染由 GameSceneRenderer 统一处理
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    // 可供 Renderer 调用以显示目标点
    public double getTargetX() { return targetX; }
    public double getTargetY() { return targetY; }
    public boolean isMoving() { return currentState == State.MOVING; }
}
