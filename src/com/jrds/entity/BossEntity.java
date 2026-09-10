package com.jrds.entity;

import com.jrds.behavior.CollisionBehavior;
import com.jrds.behavior.HealthBehavior;
import com.jrds.core.Bullet;
import com.jrds.core.Entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Boss实体类 - 只在Boss房间生成
 * 碰撞箱300x300，血量1000
 * AI：每5~10秒执行状态变化
 * 1~2: 喷溅攻击（3轮180度毒液子弹，附带中毒）
 * 4~5: 冲撞（朝最近玩家75px/s移动，碰撞30hp伤害，屏幕震动）
 * 9: 镭射眼（锁定玩家坐标，5秒持续，3伤害/10帧）
 */
public class BossEntity extends Entity {

    // ====== Boss属性 ======
    private int bossHP = 1000;
    private int bossMaxHP = 1000;

    // Boss渲染大小300x300，碰撞箱250x250
    private static final double BOSS_RENDER_SIZE = 300;
    private static final double BOSS_COLLISION_SIZE = 250;
    private double collisionOffsetX = (BOSS_RENDER_SIZE - BOSS_COLLISION_SIZE) / 2;
    private double collisionOffsetY = (BOSS_RENDER_SIZE - BOSS_COLLISION_SIZE) / 2;

    // ====== AI状态 ======
    public enum BossState {
        IDLE, // 空闲
        SPLASH_ATTACK, // 喷溅攻击
        CHARGING, // 冲撞
        LASER_EYE // 镭射眼
    }

    private BossState currentState = BossState.IDLE;
    private double aiTimer = 0;
    private double nextActionInterval = 5.0; // 下次行动间隔
    private final Random random = new Random();

    // ====== 喷溅攻击 ======
    private int splashRound = 0; // 当前喷射轮次
    private double splashRoundTimer = 0; // 轮次间隔计时
    private List<BossVenomBullet> venomBullets = new ArrayList<>();

    // ====== 冲撞 ======
    private double chargeTargetX = 0;
    private double chargeTargetY = 0;
    private double chargeSpeed = 75.0;
    private boolean chargeHit = false; // 冲撞期间是否已造成伤害

    // ====== 镭射眼 ======
    private double laserTargetX = 0;
    private double laserTargetY = 0;
    private double laserAngle = 0; // 镭射角度
    private double laserDeviation = 0; // 偏离角度（±15度内）
    private double laserDuration = 0; // 镭射持续时间
    private double laserMaxDuration = 5.0;
    private int laserFrameCount = 0; // 帧计数器
    private int laserDamageAccum = 0; // 帧累积
    // 镭射旋转追踪
    private double laserAngularSpeed = 0; // 角速度（弧度/秒），约5度/秒
    private int laserRotationDirection = 1; // 1=顺时针，-1=逆时针
    private double laserBaseAngle = 0; // 基准角度（玩家方向+15度偏移）
    private List<SparkParticle> sparkParticles = new ArrayList<>(); // 火星粒子

    // ====== 攻击方向指示 ======
    private double attackDirX = 0;
    private double attackDirY = 0;

    // ====== 玩家引用 ======
    private GameSceneEntityPlayer targetPlayer = null;
    private List<GameSceneEntityPlayer> allPlayers = new ArrayList<>(); // 所有玩家列表（用于镭射检测）

    // ====== 屏幕震动 ======
    private boolean screenShaking = false;
    private double shakeIntensity = 0;
    private double shakeTimer = 0;

    // ====== 受击闪烁 ======
    private double hitFlashTimer = 0;

    // 预留：Boss图像资源
    private static final String BOSS_IMAGE_PATH = "file:boss_image.png";

    public BossEntity(double x, double y) {
        super(x, y);
        this.width = BOSS_RENDER_SIZE;
        this.height = BOSS_RENDER_SIZE;
        addBehavior(new HealthBehavior(bossMaxHP));
        System.out.println("[Boss] Boss实体已生成，HP: " + bossMaxHP + "，渲染: " + BOSS_RENDER_SIZE + "x" + BOSS_RENDER_SIZE
                + "，碰撞箱: " + BOSS_COLLISION_SIZE + "x" + BOSS_COLLISION_SIZE);
    }

    /**
     * 获取碰撞箱矩形（250x250）
     */
    public Rectangle getCollisionBox() {
        return new Rectangle(x + collisionOffsetX, y + collisionOffsetY, BOSS_COLLISION_SIZE, BOSS_COLLISION_SIZE);
    }

    /**
     * 获取碰撞箱大小
     */
    public double getCollisionSize() {
        return BOSS_COLLISION_SIZE;
    }

    /**
     * 设置目标玩家（由GameSceneApp调用）
     */
    public void setTargetPlayer(GameSceneEntityPlayer player) {
        this.targetPlayer = player;
    }

    /**
     * 设置所有玩家列表（用于镭射碰撞检测）
     */
    public void setAllPlayers(List<GameSceneEntityPlayer> players) {
        this.allPlayers = players;
    }

    /**
     * 获取最近玩家坐标
     */
    private double[] getNearestPlayerPos() {
        if (targetPlayer != null) {
            return new double[] {
                    targetPlayer.getX() + targetPlayer.getWidth() / 2,
                    targetPlayer.getY() + targetPlayer.getHeight() / 2
            };
        }
        return new double[] { 512, 325 }; // 默认中心
    }

    @Override
    public void update(double deltaTime) {
        if (!active)
            return;
        super.update(deltaTime);

        // 更新受击闪烁
        if (hitFlashTimer > 0)
            hitFlashTimer -= deltaTime;

        // 更新屏幕震动
        if (screenShaking) {
            shakeTimer -= deltaTime;
            if (shakeTimer <= 0) {
                screenShaking = false;
                shakeIntensity = 0;
            }
        }

        // AI状态机
        switch (currentState) {
            case IDLE:
                updateIdle(deltaTime);
                break;
            case SPLASH_ATTACK:
                updateSplashAttack(deltaTime);
                break;
            case CHARGING:
                updateCharging(deltaTime);
                break;
            case LASER_EYE:
                updateLaserEye(deltaTime);
                break;
        }

        // 更新毒液子弹
        venomBullets.removeIf(b -> {
            b.update(deltaTime);
            return b.isMarkedForRemoval();
        });

        // 更新攻击方向指示（始终指向最近玩家）
        double[] pp = getNearestPlayerPos();
        double myCX = x + width / 2;
        double myCY = y + height / 2;
        double dx = pp[0] - myCX;
        double dy = pp[1] - myCY;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist > 0) {
            attackDirX = dx / dist;
            attackDirY = dy / dist;
        }
    }

    // ====== IDLE状态 ======
    private void updateIdle(double deltaTime) {
        aiTimer += deltaTime;
        if (aiTimer >= nextActionInterval) {
            aiTimer = 0;
            nextActionInterval = 5.0 + random.nextDouble() * 5.0; // 5~10秒

            // 随机1~9决定行动
            int action = random.nextInt(9) + 1;

            if (action <= 2) {
                startSplashAttack();
            } else if (action <= 5) {
                startCharging();
            } else if (action == 9) {
                startLaserEye();
            }
            // 3,6,7,8: 继续IDLE（Boss在观察）
        }
    }

    // ====== 喷溅攻击 ======
    private void startSplashAttack() {
        currentState = BossState.SPLASH_ATTACK;
        splashRound = 0;
        splashRoundTimer = 0;
        System.out.println("[Boss] 开始喷溅攻击！");
    }

    private void updateSplashAttack(double deltaTime) {
        splashRoundTimer += deltaTime;

        // 每0.5秒一轮，共3轮
        if (splashRoundTimer >= 0.5 && splashRound < 3) {
            splashRoundTimer = 0;
            splashRound++;
            fireSplashRound();
        }

        // 3轮结束后回到IDLE
        if (splashRound >= 3 && splashRoundTimer >= 0.5) {
            currentState = BossState.IDLE;
            System.out.println("[Boss] 喷溅攻击结束");
        }
    }

    private void fireSplashRound() {
        double[] pp = getNearestPlayerPos();
        double myCX = x + width / 2;
        double myCY = y + height / 2;

        double baseAngle = Math.atan2(pp[1] - myCY, pp[0] - myCX);
        int count = 12 + random.nextInt(4); // 12~15颗

        for (int i = 0; i < count; i++) {
            // 180度范围内随机方向
            double offset = (random.nextDouble() - 0.5) * Math.PI; // ±90度
            double angle = baseAngle + offset;
            double bdx = Math.cos(angle);
            double bdy = Math.sin(angle);

            venomBullets.add(new BossVenomBullet(myCX, myCY, bdx, bdy, 180.0, 5, "Boss"));
        }
        System.out.println("[Boss] 第" + splashRound + "轮喷射: " + count + "颗毒液");
    }

    // ====== 冲撞 ======
    private void startCharging() {
        currentState = BossState.CHARGING;
        chargeHit = false;

        double[] pp = getNearestPlayerPos();
        chargeTargetX = pp[0];
        chargeTargetY = pp[1];

        // 启动屏幕震动
        screenShaking = true;
        shakeIntensity = 8;
        shakeTimer = 5.0; // 冲撞持续最多5秒

        System.out.println("[Boss] 开始冲撞！目标: (" + chargeTargetX + ", " + chargeTargetY + ")");
    }

    private void updateCharging(double deltaTime) {
        double dx = chargeTargetX - (x + width / 2);
        double dy = chargeTargetY - (y + height / 2);
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist > 10) {
            double nx = dx / dist;
            double ny = dy / dist;
            x += nx * chargeSpeed * deltaTime;
            y += ny * chargeSpeed * deltaTime;
        }

        // 边界限制
        x = Math.max(0, Math.min(1024 - width, x));
        y = Math.max(0, Math.min(650 - height, y));

        // 碰撞检测 - 对所有玩家造成30hp伤害（仅一次）
        if (!chargeHit) {
            Rectangle bossCollisionBox = getCollisionBox(); // 250x250碰撞箱
            for (GameSceneEntityPlayer player : allPlayers) {
                if (player == null || !player.isAlive())
                    continue;

                CollisionBehavior playerCB = player.getBehavior(CollisionBehavior.class);
                if (playerCB != null && bossCollisionBox.getBoundsInParent().intersects(
                        playerCB.getCollisionBox().getBoundsInParent())) {
                    player.setHealth(Math.max(0, player.getHealth() - 30));
                    System.out.println("[Boss] 冲撞命中玩家 " + player.getEntityName() + "！受到30点伤害");
                    chargeHit = true; // 只造成一次伤害
                    break;
                }
            }
        }

        // 到达目标或超时则结束
        if (dist <= 10 || shakeTimer <= 0)

        {
            currentState = BossState.IDLE;
            screenShaking = false;
            System.out.println("[Boss] 冲撞结束");
        }
    }

    // ====== 镭射眼 ======
    private void startLaserEye() {
        currentState = BossState.LASER_EYE;
        laserDuration = 0;
        laserFrameCount = 0;
        laserDamageAccum = 0;

        double[] pp = getNearestPlayerPos();
        laserTargetX = pp[0];
        laserTargetY = pp[1];

        // Boss中心坐标
        double myCX = x + width / 2;
        double myCY = y + height / 2;

        // 计算基准角度（指向玩家的方向）
        laserBaseAngle = Math.atan2(laserTargetY - myCY, laserTargetX - myCX);

        // 随机偏离±15度作为初始镭射角度
        laserDeviation = (random.nextDouble() - 0.5) * Math.toRadians(30); // ±15度

        // 随机选择顺时针或逆时针旋转
        laserRotationDirection = random.nextBoolean() ? 1 : -1;

        // 角速度：每秒5度（转换为弧度）
        laserAngularSpeed = Math.toRadians(5.0);

        // 清除旧的火星粒子
        sparkParticles.clear();

        System.out.println("[Boss] 镭射眼启动！持续5秒，旋转方向: " + (laserRotationDirection > 0 ? "顺时针" : "逆时针"));
    }

    private void updateLaserEye(double deltaTime) {
        laserDuration += deltaTime;
        laserFrameCount++;

        // Boss中心坐标
        double myCX = x + width / 2;
        double myCY = y + height / 2;

        // 镭射角度：基于初始锁定的玩家坐标，只改变旋转方向
        // 以每秒5度的角速度旋转
        laserDeviation += laserRotationDirection * laserAngularSpeed * deltaTime;

        // 限制偏离角度在±30度范围内
        double maxDeviation = Math.toRadians(30);
        if (laserDeviation > maxDeviation) {
            laserDeviation = maxDeviation;
            laserRotationDirection = -1; // 反弹
        } else if (laserDeviation < -maxDeviation) {
            laserDeviation = -maxDeviation;
            laserRotationDirection = 1; // 反弹
        }

        // 生成火星粒子
        spawnSparkParticles(myCX, myCY);

        // 更新火星粒子
        updateSparkParticles(deltaTime);

        // 每10帧检测一次碰撞伤害
        if (laserFrameCount % 10 == 0) {
            checkLaserCollision();
        }

        // 5秒后结束
        if (laserDuration >= laserMaxDuration) {
            currentState = BossState.IDLE;
            sparkParticles.clear();
            System.out.println("[Boss] 镭射眼结束");
        }
    }

    /**
     * 生成火星粒子（沿镭射路径）
     */
    private void spawnSparkParticles(double cx, double cy) {
        double actualAngle = laserBaseAngle + laserDeviation;

        // 计算镭射与屏幕边缘的交点
        double[] intersection = getLaserIntersection(cx, cy, actualAngle, 1200);
        if (intersection == null)
            return;

        double endX = intersection[0];
        double endY = intersection[1];

        // 在镭射路径上随机生成火星粒子
        for (int i = 0; i < 3; i++) {
            double t = 0.3 + Math.random() * 0.7; // 路径30%~100%处
            double sparkX = cx + (endX - cx) * t + (Math.random() - 0.5) * 20;
            double sparkY = cy + (endY - cy) * t + (Math.random() - 0.5) * 20;

            // 随机速度（飞散方向）
            double speed = 30 + Math.random() * 50;
            double angle = actualAngle + Math.PI + (Math.random() - 0.5) * Math.PI;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;

            sparkParticles.add(new SparkParticle(sparkX, sparkY, vx, vy));
        }
    }

    /**
     * 计算镭射与屏幕边缘的交点
     * 
     * @param cx      Boss中心X
     * @param cy      Boss中心Y
     * @param angle   镭射角度
     * @param maxDist 最大延伸距离
     * @return 交点坐标 [x, y]，无交点返回null
     */
    public double[] getLaserIntersection(double cx, double cy, double angle, double maxDist) {
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);

        // 屏幕边界
        double screenWidth = 1024;
        double screenHeight = 650;

        double minT = 0;
        double closestT = maxDist;

        // 检测与四条边的交点
        if (Math.abs(dx) > 0.001) {
            // 与左边界 (x = 0)
            double tLeft = -cx / dx;
            if (tLeft > 0 && tLeft <= maxDist) {
                double y = cy + tLeft * dy;
                if (y >= 0 && y <= screenHeight) {
                    closestT = Math.min(closestT, tLeft);
                }
            }
            // 与右边界 (x = screenWidth)
            double tRight = (screenWidth - cx) / dx;
            if (tRight > 0 && tRight <= maxDist) {
                double y = cy + tRight * dy;
                if (y >= 0 && y <= screenHeight) {
                    closestT = Math.min(closestT, tRight);
                }
            }
        }

        if (Math.abs(dy) > 0.001) {
            // 与上边界 (y = 0)
            double tTop = -cy / dy;
            if (tTop > 0 && tTop <= maxDist) {
                double x = cx + tTop * dx;
                if (x >= 0 && x <= screenWidth) {
                    closestT = Math.min(closestT, tTop);
                }
            }
            // 与下边界 (y = screenHeight)
            double tBottom = (screenHeight - cy) / dy;
            if (tBottom > 0 && tBottom <= maxDist) {
                double x = cx + tBottom * dx;
                if (x >= 0 && x <= screenWidth) {
                    closestT = Math.min(closestT, tBottom);
                }
            }
        }

        if (closestT < maxDist) {
            return new double[] { cx + dx * closestT, cy + dy * closestT };
        }
        return new double[] { cx + dx * maxDist, cy + dy * maxDist };
    }

    /**
     * 更新火星粒子
     */
    private void updateSparkParticles(double deltaTime) {
        sparkParticles.removeIf(p -> {
            p.update(deltaTime);
            return p.isDead();
        });
    }

    /**
     * 火星粒子内部类
     */
    public static class SparkParticle {
        public double x, y;
        public double vx, vy;
        public double lifetime = 0;
        public double maxLifetime = 0.5 + Math.random() * 0.5; // 0.5~1秒
        public double size = 3 + Math.random() * 4;

        SparkParticle(double x, double y, double vx, double vy) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }

        void update(double deltaTime) {
            x += vx * deltaTime;
            y += vy * deltaTime;
            // 重力效果
            vy += 100 * deltaTime;
            lifetime += deltaTime;
        }

        boolean isDead() {
            return lifetime >= maxLifetime;
        }
    }

    /**
     * 镭射碰撞检测 - 线性碰撞箱，对所有玩家检测
     */
    private void checkLaserCollision() {
        if (allPlayers.isEmpty())
            return;

        double myCX = x + width / 2;
        double myCY = y + height / 2;
        double actualAngle = laserBaseAngle + laserDeviation;

        // 镭射终点（延伸到屏幕边缘）
        double laserEndX = myCX + Math.cos(actualAngle) * 1200;
        double laserEndY = myCY + Math.sin(actualAngle) * 1200;

        // 对所有玩家检测碰撞
        for (GameSceneEntityPlayer player : allPlayers) {
            if (player == null || !player.isAlive())
                continue;

            double playerCX = player.getX() + player.getWidth() / 2;
            double playerCY = player.getY() + player.getHeight() / 2;

            double dist = pointToSegmentDist(playerCX, playerCY, myCX, myCY, laserEndX, laserEndY);

            if (dist < 25) { // 镭射宽度约50px（±25px）
                player.setHealth(Math.max(0, player.getHealth() - 3));
                System.out.println("[Boss] 镭射命中玩家 " + player.getEntityName() + "！受到3点伤害");
            }
        }
    }

    /**
     * 点到线段距离
     */
    private double pointToSegmentDist(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double lenSq = dx * dx + dy * dy;
        if (lenSq == 0)
            return Math.sqrt((px - x1) * (px - x1) + (py - y1) * (py - y1));

        double t = Math.max(0, Math.min(1, ((px - x1) * dx + (py - y1) * dy) / lenSq));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return Math.sqrt((px - projX) * (px - projX) + (py - projY) * (py - projY));
    }

    // ====== 受伤 ======
    public void takeDamage(int damage) {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        if (hb != null) {
            int oldHealth = hb.getHealth();
            hb.takeDamage(damage);
            hitFlashTimer = 0.15;
            bossHP = hb.getHealth();

            // 检测死亡后停止震动
            if (hb.isDead() && screenShaking) {
                stopShake();
                System.out.println("[Boss] Boss死亡，震动效果已停止");
            }
        }
    }

    /**
     * 停止屏幕震动
     */
    public void stopShake() {
        screenShaking = false;
        shakeIntensity = 0;
        shakeTimer = 0;
    }

    public int getHealth() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getHealth() : 0;
    }

    public int getMaxHealth() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getMaxHealth() : bossMaxHP;
    }

    // ====== Getters ======
    public BossState getCurrentState() {
        return currentState;
    }

    public double getAttackDirX() {
        return attackDirX;
    }

    public double getAttackDirY() {
        return attackDirY;
    }

    public List<BossVenomBullet> getVenomBullets() {
        return venomBullets;
    }

    public boolean isScreenShaking() {
        return screenShaking;
    }

    public double getShakeIntensity() {
        return shakeIntensity;
    }

    public double getHitFlashTimer() {
        return hitFlashTimer;
    }

    // 镭射眼getters
    public double getLaserAngle() {
        return laserBaseAngle + laserDeviation;
    }

    public boolean isLaserActive() {
        return currentState == BossState.LASER_EYE;
    }

    public double getLaserProgress() {
        return laserDuration / laserMaxDuration;
    }

    public List<SparkParticle> getSparkParticles() {
        return sparkParticles;
    }

    /**
     * Boss毒液子弹 - 命中后附带中毒效果
     */
    public static class BossVenomBullet extends Bullet {
        private double distanceTraveled = 0;
        private final double maxRange = 500.0;

        public BossVenomBullet(double x, double y, double dx, double dy, double speed, int damage, String ownerName) {
            super(x, y, dx, dy, speed, damage, ownerName);
            this.width = 30;
            this.height = 15;
        }

        @Override
        public void update(double deltaTime) {
            if (!active || markedForRemoval)
                return;

            double moveX = getDx() * getSpeed() * deltaTime;
            double moveY = getDy() * getSpeed() * deltaTime;

            x += moveX;
            y += moveY;

            distanceTraveled += Math.sqrt(moveX * moveX + moveY * moveY);
            if (distanceTraveled >= maxRange || x < -100 || x > 1200 || y < -100 || y > 800) {
                markForRemoval();
            }
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        // 由 GameSceneRenderer 统一渲染
    }

    @Override
    public Color getColor() {
        return Color.rgb(80, 20, 100);
    }
}
