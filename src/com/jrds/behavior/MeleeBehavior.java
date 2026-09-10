package com.jrds.behavior;

import com.jrds.core.Entity;
import com.jrds.core.IBehavior;
import com.jrds.entity.GameSceneEntityPlayer;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

/**
 * 近身格斗行为组件
 * 包含普通攻击（拳风）和特殊技能（冲刺）
 */
public class MeleeBehavior implements IBehavior {

    private GameSceneEntityPlayer owner;
    private boolean active = true;
    private Map<KeyCode, Boolean> keysPressed;

    // ==================== 普通攻击属性 ====================
    private double attackTimer = 0;           // 攻击计时器，累积到attackRate时触发一次攻击
    private int attackCount = 0;              // 连续攻击计数，达到4次后进入停顿
    private boolean isPausing = false;        // 是否处于攻击停顿状态
    private double pauseTimer = 0;            // 停顿计时器，累积到pauseDuration后恢复攻击
    private final double attackRate = 0.5;    // 攻击间隔（秒），每0.5秒攻击一次
    private final double pauseDuration = 1.0; // 停顿持续时间（秒），攻击4次后停顿1秒
    
    // ==================== 普通攻击渲染状态（供 Renderer 使用） ====================
    private boolean attacking = false;              // 当前是否正在播放攻击动画
    private boolean hasDamagedThisCycle = false;    // 标记本次攻击周期是否已造成过伤害（防止重复扣血）
    private double attackEffectTimer = 0;           // 攻击特效计时器
    private final double attackEffectDuration = 0.2;// 攻击特效持续时间（秒）

    // ==================== 特殊技能属性（F键冲刺） ====================
    private KeyCode skillKey;                 // 技能触发按键（玩家1用F，玩家2用;）
    private boolean isDashing = false;        // 是否正在冲刺中
    private double dashTimer = 0;             // 冲刺持续时间计时器
    private final double dashDuration = 0.2;  // 冲刺持续时间（秒）
    private final double dashSpeed = 800;     // 冲刺速度（像素/秒）
    private double dashCooldownTimer = 0;     // 冲刺冷却计时器，归零后可再次冲刺
    private final double dashCooldown = 2.0;  // 冲刺冷却时间（秒）
    
    // ==================== 技能渲染状态 ====================
    private boolean skillActive = false;      // 技能特效是否激活
    private double skillEffectTimer = 0;      // 技能特效计时器

    // ==================== 冲刺尾迹数据 ====================
    private List<double[]> dashTrail = new ArrayList<>();  // 尾迹位置列表，每项[x, y, alpha]
    private static final int MAX_TRAIL_POINTS = 12;         // 尾迹最大采样点数

    public MeleeBehavior(Map<KeyCode, Boolean> keysPressed, KeyCode skillKey) {
        this.keysPressed = keysPressed;
        this.skillKey = skillKey;
    }

    /**
     * 默认构造函数，使用F键作为技能按键
     */
    public MeleeBehavior(Map<KeyCode, Boolean> keysPressed) {
        this(keysPressed, KeyCode.F);
    }

    @Override
    public String getName() {
        return "Melee Combat";
    }

    @Override
    public void onAttach(Entity owner) {
        if (owner instanceof GameSceneEntityPlayer) {
            this.owner = (GameSceneEntityPlayer) owner;
            System.out.println("[Behavior] 近战格斗组件已挂载到: " + this.owner.getEntityName());
        }
    }

    @Override
    public void onDetach() {
        this.owner = null;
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

        // 1. 处理普通攻击逻辑
        if (isPausing) {
            pauseTimer += deltaTime;
            if (pauseTimer >= pauseDuration) {
                isPausing = false;
                pauseTimer = 0;
                attackCount = 0;
            }
        } else {
            attackTimer += deltaTime;
            if (attackTimer >= attackRate) {
                performMeleeAttack();
                attackTimer = 0;
                attackCount++;
                if (attackCount >= 4) {
                    isPausing = true;
                }
            }
        }

        // 2. 处理特殊技能（F键冲刺）
        if (dashCooldownTimer > 0) {
            dashCooldownTimer -= deltaTime;
        }
        
        if (keysPressed.getOrDefault(skillKey, false) && !isDashing && dashCooldownTimer <= 0) {
            startDash();
        }

        if (isDashing) {
            updateDash(deltaTime);
        }

        // 3. 更新渲染效果计时器
        if (attacking) {
            attackEffectTimer -= deltaTime;
            if (attackEffectTimer <= 0) {
                attacking = false;
                hasDamagedThisCycle = false; // 动画结束，重置标记
            }
        }
        if (skillActive) {
            skillEffectTimer -= deltaTime;
            if (skillEffectTimer <= 0) {
                skillActive = false;
                dashTrail.clear(); // 特效结束，清除尾迹
            } else {
                // 逐渐衰减尾迹透明度
                for (double[] pt : dashTrail) {
                    pt[2] -= deltaTime * 4.0; // 0.25秒内从1.0衰减到0
                }
                dashTrail.removeIf(pt -> pt[2] <= 0);
            }
        }
    }

    private void performMeleeAttack() {
        attacking = true;
        hasDamagedThisCycle = false; // 开始新一轮攻击，重置标记
        attackEffectTimer = attackEffectDuration;
    }

    private void startDash() {
        isDashing = true;
        dashTimer = 0;
        dashCooldownTimer = dashCooldown;
        skillActive = true;
        skillEffectTimer = dashDuration;
        System.out.println("[Skill] " + owner.getEntityName() + " 释放了冲刺技能！");
    }

    private void updateDash(double deltaTime) {
        dashTimer += deltaTime;

        // 记录尾迹位置
        double cx = owner.getX() + owner.getWidth() / 2;
        double cy = owner.getY() + owner.getHeight() / 2;
        dashTrail.add(new double[]{cx, cy, 1.0}); // alpha初始1.0

        // 限制尾迹点数
        while (dashTrail.size() > MAX_TRAIL_POINTS) {
            dashTrail.remove(0);
        }

        if (dashTimer >= dashDuration) {
            isDashing = false;
            return;
        }
        
        // 向当前朝向冲刺
        GameSceneEntityPlayer.Direction facing = owner.getFacing();
        owner.setX(owner.getX() + facing.dx * dashSpeed * deltaTime);
        owner.setY(owner.getY() + facing.dy * dashSpeed * deltaTime);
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

    // ====== Getter 方法供外部调用 ======

    public boolean isAttacking() { return attacking; }
    public boolean hasDamaged() { return hasDamagedThisCycle; }
    public void setHasDamaged(boolean val) { this.hasDamagedThisCycle = val; }
    public boolean isSkillActive() { return skillActive; }
    public List<double[]> getDashTrail() { return dashTrail; }
    
    /**
     * 获取攻击圆心的 X
     */
    public double getAttackCenterX() {
        return owner.getX() + owner.getWidth() / 2;
    }

    /**
     * 获取攻击圆心的 Y
     */
    public double getAttackCenterY() {
        return owner.getY() + owner.getHeight() / 2;
    }

    /**
     * 获取攻击半径
     */
    public double getAttackRadius() {
        return 100.0;
    }

    /**
     * 获取冲刺矩形范围 (用于碰撞检测)
     * 碰撞箱与玩家实体矩形大小一致，避免过早触发伤害
     */
    public javafx.scene.shape.Rectangle getDashRect() {
        if (!isDashing) return null;
        GameSceneEntityPlayer.Direction facing = owner.getFacing();
        double w = owner.getWidth();  // 与玩家实体宽度一致
        double h = owner.getHeight(); // 与玩家实体高度一致
        double rx = owner.getX();
        double ry = owner.getY();
        
        return new javafx.scene.shape.Rectangle(rx, ry, w, h);
    }
}
