package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityPlayer;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * 生命恢复状态组件
 * 玩家永久性获得治疗效果：每5秒回复10hp
 * 渲染效果：红色光环（椭圆5:3扁平比）+ 向上漂浮的红十字粒子
 */
public class HealthRegenBehavior implements IBehavior {

    private Entity owner;
    private boolean active = true;

    // 恢复参数
    private int healAmount;       // 每次回复量
    private double healInterval;  // 回复间隔（秒）
    private double healTimer = 0; // 计时器

    // 红十字粒子系统
    private List<CrossParticle> particles = new ArrayList<>();
    private double particleSpawnTimer = 0;
    private static final double PARTICLE_SPAWN_INTERVAL = 0.3; // 每0.3秒生成一个粒子

    // 光环动画
    private double haloPhase = 0; // 光环脉动相位

    public HealthRegenBehavior(int healAmount, double healInterval) {
        this.healAmount = healAmount;
        this.healInterval = healInterval;
    }

    @Override
    public String getName() { return "HealthRegen"; }

    @Override
    public void onAttach(Entity owner) {
        this.owner = owner;
        System.out.println("[HealthRegen] 生命恢复效果已激活！每" + healInterval +
                "秒回复" + healAmount + "HP");
    }

    @Override
    public void onDetach() {
        this.owner = null;
        particles.clear();
    }

    @Override
    public void update1(double deltaTime) {
        if (!active || owner == null) return;
        updateHealAndParticles(deltaTime);
    }

    @Override
    public void update2(double deltaTime) {
        if (!active || owner == null) return;
        updateHealAndParticles(deltaTime);
    }

    /**
     * 统一的恢复和粒子更新逻辑
     * 供update1和update2共同调用，确保双人模式下各自独立恢复
     */
    private void updateHealAndParticles(double deltaTime) {
        // 1. 生命恢复计时
        healTimer += deltaTime;
        if (healTimer >= healInterval) {
            healTimer -= healInterval;
            performHeal();
        }

        // 2. 更新红十字粒子
        particleSpawnTimer += deltaTime;
        if (particleSpawnTimer >= PARTICLE_SPAWN_INTERVAL) {
            particleSpawnTimer -= PARTICLE_SPAWN_INTERVAL;
            spawnCrossParticle();
        }

        // 更新粒子位置和生命周期
        particles.removeIf(p -> {
            p.update(deltaTime);
            return p.isDead();
        });

        // 3. 光环脉动
        haloPhase += deltaTime * 2.0;
    }

    /**
     * 执行治疗 - 通过HealthBehavior的setHealth方法
     */
    private void performHeal() {
        if (owner instanceof GameSceneEntityPlayer) {
            GameSceneEntityPlayer player = (GameSceneEntityPlayer) owner;
            int currentHP = player.getHealth();
            int maxHP = player.getMaxHealth();

            if (currentHP < maxHP) {
                int newHP = Math.min(currentHP + healAmount, maxHP);
                player.setHealth(newHP);
                System.out.println("[HealthRegen] 回复" + healAmount + "HP (" +
                        currentHP + " -> " + newHP + ")");
            }
        }
    }

    /**
     * 生成红十字粒子
     */
    private void spawnCrossParticle() {
        double cx = owner.getX() + owner.getWidth() / 2;
        double cy = owner.getY() + owner.getHeight() / 2;

        // 随机偏移，在光环范围内
        double angle = Math.random() * Math.PI * 2;
        double radiusX = 25 + Math.random() * 10;
        double radiusY = 15 + Math.random() * 6; // 5:3扁平比

        double px = cx + Math.cos(angle) * radiusX;
        double py = cy + Math.sin(angle) * radiusY;

        particles.add(new CrossParticle(px, py));
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || owner == null) return;

        double cx = owner.getX() + owner.getWidth() / 2;
        double cy = owner.getY() + owner.getHeight() / 2;

        // 1. 绘制红色光环（椭圆，5:3扁平比）
        double haloW = 60;
        double haloH = 36; // 60 * 3/5 = 36

        // 脉动效果
        double pulse = 1.0 + 0.1 * Math.sin(haloPhase);
        double drawW = haloW * pulse;
        double drawH = haloH * pulse;

        gc.save();
        gc.setStroke(Color.rgb(255, 50, 50, 0.4));
        gc.setLineWidth(2);
        gc.strokeOval(cx - drawW / 2, cy - drawH / 2, drawW, drawH);

        // 内层光环
        gc.setStroke(Color.rgb(255, 100, 100, 0.2));
        gc.setLineWidth(1);
        gc.strokeOval(cx - drawW / 2 + 3, cy - drawH / 2 + 2, drawW - 6, drawH - 4);
        gc.restore();

        // 2. 绘制红十字粒子
        for (CrossParticle p : particles) {
            p.render(gc);
        }

        // 3. 绘制状态图标（左上角小十字标识）
        gc.save();
        double iconX = owner.getX() - 5;
        double iconY = owner.getY() - 15;

        // 红色十字小图标
        gc.setFill(Color.rgb(255, 80, 80, 0.9));
        gc.fillRect(iconX + 3, iconY, 4, 10);
        gc.fillRect(iconX, iconY + 3, 10, 4);
        gc.restore();
    }

    @Override
    public boolean isActive() { return active; }

    @Override
    public void setActive(boolean active) { this.active = active; }

    // ==================== 红十字粒子内部类 ====================

    /**
     * 红十字粒子 - 一层一层向上运动漂浮
     */
    private static class CrossParticle {
        private double x, y;
        private double vy;           // 上升速度
        private double life;         // 剩余生命
        private double maxLife;
        private double size;         // 十字大小
        private double driftX;       // 水平漂移

        public CrossParticle(double x, double y) {
            this.x = x;
            this.y = y;
            this.vy = -30 - Math.random() * 20; // 向上漂浮
            this.life = 1.0 + Math.random() * 0.5;
            this.maxLife = life;
            this.size = 4 + Math.random() * 4;
            this.driftX = (Math.random() - 0.5) * 10; // 水平漂移
        }

        public void update(double deltaTime) {
            y += vy * deltaTime;
            x += driftX * deltaTime;
            life -= deltaTime;
        }

        public boolean isDead() {
            return life <= 0;
        }

        public void render(GraphicsContext gc) {
            double alpha = Math.max(0, life / maxLife);
            gc.save();
            gc.setFill(Color.rgb(255, 60, 60, alpha * 0.8));

            // 绘制十字形状
            double s = size;
            double t = s * 0.3; // 十字粗细

            // 竖条
            gc.fillRect(x - t / 2, y - s / 2, t, s);
            // 横条
            gc.fillRect(x - s / 2, y - t / 2, s, t);

            gc.restore();
        }
    }
}
