import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * 游戏场景渲染器 - GameSceneRenderer
 * 目前实现：传入模型层数据，打印控制台信息并进行基本渲染
 * 后续可扩展：精灵动画、粒子特效、分层渲染等
 */
public class GameSceneRenderer {
    
    private GraphicsContext gc;
    private int frameCount = 0;
    
    public GameSceneRenderer(GraphicsContext gc) {
        this.gc = gc;
        System.out.println("[Renderer] 渲染器初始化完成");
    }
    
    /**
     * 增强版渲染方法 - 支持多玩家和怪物
     */
    public void render(List<GameSceneEntityPlayer> players, List<GameSceneEntityMonster> monsters) {
        render(players, monsters, GameRoom.RoomType.COMBAT, 0, 0, 1, null);
    }
    
    /**
     * 完整版渲染方法 - 支持房间类型、波次信息和操作提示
     */
    public void render(List<GameSceneEntityPlayer> players, List<GameSceneEntityMonster> monsters,
                       GameRoom.RoomType roomType, int currentWave, int maxWaves, int playerCount) {
        render(players, monsters, roomType, currentWave, maxWaves, playerCount, null);
    }

    /**
     * 完整版渲染方法 - 支持房间类型、波次信息、操作提示和宝箱实体
     * 
     * @param players       玩家列表
     * @param monsters      怪物列表
     * @param roomType      当前房间类型
     * @param currentWave   当前波次（战斗房间）
     * @param maxWaves      最大波次（战斗房间）
     * @param playerCount   玩家数量
     * @param treasureChest 宝箱实体（宝箱房间）
     */
    public void render(List<GameSceneEntityPlayer> players, List<GameSceneEntityMonster> monsters,
                       GameRoom.RoomType roomType, int currentWave, int maxWaves, int playerCount,
                       TreasureChest treasureChest) {
        render(players, monsters, roomType, currentWave, maxWaves, playerCount, treasureChest, null, null);
    }

    /**
     * 完整版渲染方法 - 支持Boss实体和传送门
     */
    public void render(List<GameSceneEntityPlayer> players, List<GameSceneEntityMonster> monsters,
                       GameRoom.RoomType roomType, int currentWave, int maxWaves, int playerCount,
                       TreasureChest treasureChest, BossEntity boss, Portal portal) {
        frameCount++;
        
        // Boss屏幕震动偏移
        double shakeX = 0, shakeY = 0;
        if (boss != null && boss.isScreenShaking()) {
            shakeX = (Math.random() - 0.5) * boss.getShakeIntensity() * 2;
            shakeY = (Math.random() - 0.5) * boss.getShakeIntensity() * 2;
        }
        
        // 1. 控制台数据打印
        printModelDataToConsole(players, monsters);
        
        // 2. 清空画布（带震动偏移）
        gc.save();
        gc.translate(shakeX, shakeY);
        
        gc.setFill(Color.rgb(20, 20, 30));
        gc.fillRect(-10, -10, 1044, 670);
        
        // 3. 绘制背景网格
        drawGridBackground();
        
        // 4. 绘制怪物
        for (GameSceneEntityMonster monster : monsters) {
            if (monster.isActive()) {
                renderMonster(monster);
                
                // 渲染怪物攻击特效
                for (IBehavior behavior : monster.getBehaviors()) {
                    if (behavior instanceof BiteAttackBehavior) {
                        renderBiteEffect((BiteAttackBehavior) behavior);
                    } else if (behavior instanceof SpitAttackBehavior) {
                        for (SpitAttackBehavior.VenomBullet b : ((SpitAttackBehavior) behavior).getBullets()) {
                            renderVenomBullet(b);
                        }
                    }
                }
            }
        }
        
        // 5. 绘制Boss实体（Boss房间）
        if (boss != null && boss.isActive()) {
            renderBoss(boss);
        }
        
        // 6. 绘制玩家实体及行为子弹
        for (GameSceneEntityPlayer player : players) {
            if (player.isAlive()) {
                renderPlayer(player);
                
                // 渲染玩家挂载的行为组件（如自动射击）
                for (IBehavior behavior : player.getBehaviors()) {
                    if (behavior.isActive()) {
                        // 如果是射击行为，单独渲染其子弹
                        if (behavior instanceof ShootingBehavior) {
                            for (Bullet b : ((ShootingBehavior) behavior).getBullets()) {
                                renderBullet(b);
                            }
                        } else if (behavior instanceof MeleeBehavior) {
                            renderMeleeEffects(player, (MeleeBehavior) behavior);
                        } else {
                            behavior.render(gc);
                        }
                    }
                }
            }
        }
        
        // 7. 绘制宝箱实体（宝箱房间）
        if (treasureChest != null) {
            treasureChest.render(gc);
        }
        
        // 8. 绘制传送门
        if (portal != null) {
            portal.render(gc);
        }
        
        // 9. 绘制HUD信息
        renderHUDs(players);
        
        // 10. Boss血量条（屏幕中央上方）
        if (boss != null) {
            renderBossHPBar(boss);
        }
        
        // 11. 根据房间类型绘制不同的目标指示和提示
        renderRoomTypeUI(roomType, currentWave, maxWaves, playerCount, treasureChest, boss, portal);
        
        gc.restore(); // 恢复震动偏移
    }

    /**
     * 渲染撕咬攻击特效
     */
    private void renderBiteEffect(BiteAttackBehavior bite) {
        if (!bite.isAttacking()) return;

        GameSceneEntityMonster owner = bite.getOwner();
        double cx = owner.getX() + owner.getWidth() / 2;
        double cy = owner.getY() + owner.getHeight() / 2;
        double r = bite.getRadius();
        double range = bite.getAngleRange();
        
        // 使用怪物的攻击方向向量
        double mdx = owner.getAttackDx();
        double mdy = owner.getAttackDy();
        double baseAngle = Math.toDegrees(Math.atan2(mdy, mdx));
        
        double startAngle = baseAngle - range / 2;

        gc.save();
        gc.setFill(Color.rgb(255, 0, 0, 0.3));
        gc.fillArc(cx - r, cy - r, r * 2, r * 2, -startAngle, -range, javafx.scene.shape.ArcType.ROUND);
        
        gc.setStroke(Color.rgb(255, 50, 50, 0.6));
        gc.setLineWidth(2);
        gc.strokeArc(cx - r, cy - r, r * 2, r * 2, -startAngle, -range, javafx.scene.shape.ArcType.ROUND);
        gc.restore();
    }

    /**
     * 渲染毒液子弹
     */
    private void renderVenomBullet(SpitAttackBehavior.VenomBullet bullet) {
        if (!bullet.isActive()) return;

        gc.save();
        double bx = bullet.getX();
        double by = bullet.getY();
        double bw = bullet.getWidth();
        double bh = bullet.getHeight();
        
        // 旋转矩形（使用实际的方向向量）
        double angle = Math.toDegrees(Math.atan2(bullet.getDy(), bullet.getDx()));
        
        gc.translate(bx + bw/2, by + bh/2);
        gc.rotate(angle);

        // 绘制 40*20 实心矩形
        gc.setFill(Color.LIMEGREEN);
        gc.fillRect(-bw/2, -bh/2, bw, bh);
        
        // 毒液核心
        gc.setFill(Color.GREENYELLOW);
        gc.fillRect(-bw/2 + 5, -bh/2 + 5, bw - 10, bh - 10);
        
        gc.restore();
    }

    /**
     * 渲染近战格斗效果
     */
    private void renderMeleeEffects(GameSceneEntityPlayer player, MeleeBehavior melee) {
        // 1. 渲染普通攻击（拳风扇形）
        if (melee.isAttacking()) {
            double cx = melee.getAttackCenterX();
            double cy = melee.getAttackCenterY();
            double radius = melee.getAttackRadius();
            
            // 使用玩家的攻击方向向量
            double adx = player.getAttackDx();
            double ady = player.getAttackDy();
            double baseAngle = Math.toDegrees(Math.atan2(ady, adx));
            double range = 120.0;
            
            gc.save();
            // 绘制白色半透明扇形
            gc.setFill(Color.rgb(255, 255, 255, 0.2));
            gc.fillArc(cx - radius, cy - radius, radius * 2, radius * 2, -baseAngle + range/2, -range, javafx.scene.shape.ArcType.ROUND);
            
            gc.setStroke(Color.rgb(255, 255, 255, 0.5));
            gc.setLineWidth(2);
            gc.strokeArc(cx - radius, cy - radius, radius * 2, radius * 2, -baseAngle + range/2, -range, javafx.scene.shape.ArcType.ROUND);
            gc.restore();
        }
        
        // 2. 渲染特殊技能（冲刺流线型尾迹）
        if (melee.isSkillActive()) {
            List<double[]> trail = melee.getDashTrail();
            if (trail.size() >= 2) {
                gc.save();
                double playerW = player.getWidth();
                double playerH = player.getHeight();

                // 绘制流线型尾迹：从尾到头逐渐变宽变亮
                for (int i = 1; i < trail.size(); i++) {
                    double[] prev = trail.get(i - 1);
                    double[] curr = trail.get(i);
                    float alpha = (float) curr[2];

                    // 宽度从尾部细到头部粗
                    double progress = (double) i / trail.size();
                    double width = 4 + progress * (Math.min(playerW, playerH) * 0.6);

                    // 颜色从深蓝到亮青
                    int r = (int) (60 + 140 * progress);
                    int g = (int) (180 + 75 * progress);
                    int b = 255;

                    gc.setStroke(Color.rgb(r, g, b, alpha * 0.8));
                    gc.setLineWidth(width);
                    gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
                    gc.strokeLine(prev[0], prev[1], curr[0], curr[1]);
                }

                // 头部光晕
                if (!trail.isEmpty()) {
                    double[] head = trail.get(trail.size() - 1);
                    float headAlpha = (float) head[2];
                    gc.setFill(Color.rgb(200, 240, 255, headAlpha * 0.5));
                    gc.fillOval(head[0] - 20, head[1] - 20, 40, 40);
                    gc.setFill(Color.rgb(255, 255, 255, headAlpha * 0.3));
                    gc.fillOval(head[0] - 10, head[1] - 10, 20, 20);
                }

                gc.restore();
            }
        }
    }

    /**
     * 渲染多个玩家的 HUD
     */
    private void renderHUDs(List<GameSceneEntityPlayer> players) {
        for (int i = 0; i < players.size(); i++) {
            renderHUD(players.get(i), i);
        }
    }

    private void renderHUD(GameSceneEntityPlayer player, int index) {
        double hudX = 20 + index * 250; // 每个玩家的HUD水平偏移
        double hudY = 30;
        
        gc.save();
        // 背景框
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(hudX, hudY, 200, 60, 10, 10);
        gc.setStroke(player.getThemeColor());
        gc.setLineWidth(2);
        gc.strokeRoundRect(hudX, hudY, 200, 60, 10, 10);
        
        // 角色名称 (包含选中的角色名)
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText(player.getEntityName(), hudX + 10, hudY + 20);
        
        // 血条背景
        gc.setFill(Color.GRAY);
        gc.fillRect(hudX + 10, hudY + 30, 180, 10);
        
        // 当前血条
        double ratio = (double) player.getHealth() / player.getMaxHealth();
        gc.setFill(ratio > 0.3 ? Color.LIME : Color.RED);
        gc.fillRect(hudX + 10, hudY + 30, 180 * ratio, 10);
        
        // HP 数值
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 10));
        gc.fillText(player.getHealth() + " / " + player.getMaxHealth(), hudX + 10, hudY + 52);
        
        gc.restore();
    }

    private void printModelDataToConsole(List<GameSceneEntityPlayer> players, List<GameSceneEntityMonster> monsters) {
        if (frameCount % 60 == 0) {
            System.out.println("--- Frame #" + frameCount + " Status ---");
            for (GameSceneEntityPlayer p : players) {
                System.out.println("[Player] " + p.getEntityName() + " HP:" + p.getHealth());
            }
            System.out.println("[Monsters] Count: " + monsters.size());
            System.out.println("---------------------------");
        }
    }

    /**
     * 旧版兼容方法
     */
    public void render(GameSceneEntityPlayer player1) {
        render(List.of(player1), List.of());
    }

    public void render(GameSceneEntityPlayer player1, GameSceneEntityPlayer player2) {
        render(List.of(player1, player2), List.of());
    }
    
    /**
     * 渲染怪物实体
     */
    private void renderMonster(GameSceneEntityMonster monster) {
        double mx = monster.getX();
        double my = monster.getY();
        double mw = monster.getWidth();
        double mh = monster.getHeight();

        // 基础颜色
        Color baseColor = Color.DARKRED;
        Color borderColor = Color.RED;

        // 受击闪烁效果
        if (monster.getHitFlashTimer() > 0) {
            baseColor = Color.WHITE; // 闪烁时变白
            borderColor = Color.LIGHTGRAY;
        }

        // 绘制怪物主体
        gc.setFill(baseColor);
        gc.fillRoundRect(mx, my, mw, mh, 8, 8);

        // 绘制边框
        gc.setStroke(borderColor);
        gc.setLineWidth(2);
        gc.strokeRoundRect(mx, my, mw, mh, 8, 8);

        // 绘制怪物名称
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(monster.getMonsterName(), mx + mw / 2, my - 15);

        // 绘制血条
        drawMonsterHealthBar(monster);

        // 绘制移动目标点 (调试模式或 AI 指示)
        MonsterMovementBehavior mmb = monster.getBehavior(MonsterMovementBehavior.class);
        if (mmb != null && mmb.isMoving()) {
            gc.setStroke(Color.rgb(255, 255, 255, 0.3));
            gc.setLineWidth(1);
            gc.strokeLine(mx + mw/2, my + mh/2, mmb.getTargetX(), mmb.getTargetY());
            gc.strokeOval(mmb.getTargetX() - 2, mmb.getTargetY() - 2, 4, 4);
        }
    }

    /**
     * 渲染子弹实体
     */
    private void renderBullet(Bullet bullet) {
        if (!bullet.isActive()) return;

        double bx = bullet.getX();
        double by = bullet.getY();
        double bw = bullet.getWidth();
        double bh = bullet.getHeight();

        gc.save();
        
        // 旋转子弹（使用实际的方向向量）
        double angle = Math.toDegrees(Math.atan2(bullet.getDy(), bullet.getDx()));
        
        gc.translate(bx + bw/2, by + bh/2);
        gc.rotate(angle);

        // 绘制子弹（发光的小球或长条）
        gc.setFill(Color.CYAN);
        gc.fillOval(-bw/2, -bh/2, bw, bh);
        
        // 子弹核心（亮白色）
        gc.setFill(Color.WHITE);
        gc.fillOval(-bw/4, -bh/4, bw/2, bh/2);
        
        // 尾迹效果
        gc.setStroke(Color.rgb(0, 255, 255, 0.5));
        gc.setLineWidth(2);
        gc.strokeLine(-bw, 0, -bw/2, 0);

        gc.restore();
    }

    private void drawMonsterHealthBar(GameSceneEntityMonster monster) {
        double mx = monster.getX();
        double my = monster.getY();
        double mw = monster.getWidth();
        
        double barWidth = mw * 1.2;
        double barHeight = 4;
        double barX = mx - (barWidth - mw) / 2;
        double barY = my - 8;

        // 背景
        gc.setFill(Color.rgb(50, 50, 50));
        gc.fillRect(barX, barY, barWidth, barHeight);

        // 当前血量
        double ratio = (double) monster.getHealth() / monster.getMaxHealth();
        gc.setFill(Color.RED);
        gc.fillRect(barX, barY, barWidth * ratio, barHeight);
    }

    /**
     * 绘制背景网格
     */
    private void drawGridBackground() {
        gc.setStroke(Color.rgb(40, 40, 50));
        gc.setLineWidth(1);
        
        // 绘制垂直线
        for (double x = 0; x < 1024; x += 50) {
            gc.strokeLine(x, 0, x, 650);
        }
        // 绘制水平线
        for (double y = 0; y < 650; y += 50) {
            gc.strokeLine(0, y, 1024, y);
        }
    }
    
    /**
     * 渲染玩家实体
     */
    private void renderPlayer(GameSceneEntityPlayer player1) {
        double px = player1.getX();
        double py = player1.getY();
        double pw = player1.getWidth();
        double ph = player1.getHeight();
        
        // 1. 绘制玩家主体
        if (player1.getPlayerImage() != null) {
            // 如果有角色图片，绘制图片
            gc.drawImage(player1.getPlayerImage(), px, py, pw, ph);
            
            // 绘制颜色边框以区分玩家
            gc.setStroke(player1.getThemeColor());
            gc.setLineWidth(2);
            gc.strokeRoundRect(px, py, pw, ph, 5, 5);
        } else {
            // 否则绘制默认矩形
            gc.setFill(player1.getThemeColor());
            gc.fillRoundRect(px, py, pw, ph, 10, 10);
            
            // 绘制边框
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2);
            gc.strokeRoundRect(px, py, pw, ph, 10, 10);
        }
        
        // 2. 绘制玩家名称
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(player1.getEntityName(), px + pw / 2, py - 10);
        
        // 3. 绘制生命值条
        double healthBarWidth = pw;
        double healthBarHeight = 5;
        double healthBarY = py - 5;
        
        // 背景
        gc.setFill(Color.rgb(80, 80, 80));
        gc.fillRect(px, healthBarY, healthBarWidth, healthBarHeight);
        
        // 生命值
        double healthRatio = (double) player1.getHealth() / player1.getMaxHealth();
        Color healthColor = healthRatio > 0.5 ? Color.GREEN : 
                           healthRatio > 0.25 ? Color.ORANGE : Color.RED;
        gc.setFill(healthColor);
        gc.fillRect(px, healthBarY, healthBarWidth * healthRatio, healthBarHeight);
    }

    /**
     * 根据房间类型渲染不同的UI元素
     * - SPAWN房间：显示胜利线 + 操作提示文字
     * - COMBAT/BOSS房间：显示波次进度 + 击杀目标
     */
    private void renderRoomTypeUI(GameRoom.RoomType roomType, int currentWave, int maxWaves, int playerCount, TreasureChest treasureChest) {
        renderRoomTypeUI(roomType, currentWave, maxWaves, playerCount, treasureChest, null, null);
    }

    private void renderRoomTypeUI(GameRoom.RoomType roomType, int currentWave, int maxWaves, int playerCount, TreasureChest treasureChest, BossEntity boss, Portal portal) {
        switch (roomType) {
            case SPAWN:
                renderSpawnRoomUI(playerCount);
                break;
            case COMBAT:
                renderCombatRoomUI(currentWave, maxWaves, playerCount);
                break;
            case BOSS:
                renderBossRoomUI(currentWave, maxWaves, playerCount, boss, portal);
                break;
            case TREASURE:
                renderTreasureRoomUI(playerCount, treasureChest);
                break;
            default:
                renderSpawnRoomUI(playerCount);
                break;
        }
    }
    
    /**
     * 初始房间UI：胜利线 + 操作提示
     */
    private void renderSpawnRoomUI(int playerCount) {
        // 右侧胜利线
        gc.setStroke(Color.rgb(255, 215, 0, 0.6));
        gc.setLineWidth(3);
        gc.setLineDashes(10, 5);
        gc.strokeLine(974, 0, 974, 650);
        gc.setLineDashes(null);
        
        // 胜利提示文字
        gc.setFill(Color.rgb(255, 215, 0, 0.8));
        gc.setFont(Font.font("Arial", 14));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("== 胜利线 ==", 970, 20);
        
        // 房间类型标签
        gc.setFill(Color.rgb(100, 255, 100, 0.8));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("[初始房间] 到达右方区域即可通关", 20, 630);
        
        // 操作提示文字
        gc.setFill(Color.rgb(200, 200, 200, 0.9));
        gc.setFont(Font.font("Arial", 13));
        gc.setTextAlign(TextAlignment.CENTER);
        
        if (playerCount == 1) {
            gc.fillText("玩家1: WASD移动, F键释放技能", 512, 610);
        } else {
            gc.fillText("玩家1: WASD移动, F键释放技能  |  玩家2: IJKL移动, ;键释放技能", 512, 610);
        }
    }
    
    /**
     * 战斗房间UI：波次进度 + 击杀目标
     */
    private void renderCombatRoomUI(int currentWave, int maxWaves, int playerCount) {
        // 波次进度条
        double barX = 512 - 100;
        double barY = 610;
        double barWidth = 200;
        double barHeight = 15;
        
        // 背景
        gc.setFill(Color.rgb(50, 50, 50, 0.8));
        gc.fillRoundRect(barX, barY, barWidth, barHeight, 5, 5);
        
        // 进度
        double progress = (double) currentWave / maxWaves;
        gc.setFill(Color.rgb(255, 80, 80));
        gc.fillRoundRect(barX, barY, barWidth * progress, barHeight, 5, 5);
        
        // 边框
        gc.setStroke(Color.rgb(200, 200, 200, 0.6));
        gc.setLineWidth(1);
        gc.strokeRoundRect(barX, barY, barWidth, barHeight, 5, 5);
        
        // 波次文字
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Wave " + currentWave + " / " + maxWaves, barX + barWidth / 2, barY + 12);
        
        // 房间类型标签
        gc.setFill(Color.rgb(255, 100, 100, 0.8));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("[战斗房间] 击杀所有怪物即可通关", 20, 630);
        
        // 操作提示文字
        gc.setFill(Color.rgb(200, 200, 200, 0.9));
        gc.setFont(Font.font("Arial", 13));
        gc.setTextAlign(TextAlignment.CENTER);
        
        if (playerCount == 1) {
            gc.fillText("玩家1: WASD移动, F键释放技能", 512, 595);
        } else {
            gc.fillText("玩家1: WASD移动, F键释放技能  |  玩家2: IJKL移动, ;键释放技能", 512, 595);
        }
    }
    
    /**
     * Boss房间UI：红色波次进度 + Boss标识
     */
    private void renderBossRoomUI(int currentWave, int maxWaves, int playerCount, BossEntity boss, Portal portal) {
        // 波次进度条
        double barX = 512 - 100;
        double barY = 610;
        double barWidth = 200;
        double barHeight = 15;
        
        // 背景
        gc.setFill(Color.rgb(50, 20, 20, 0.8));
        gc.fillRoundRect(barX, barY, barWidth, barHeight, 5, 5);
        
        // 进度（红色）
        double progress = (double) currentWave / maxWaves;
        gc.setFill(Color.rgb(200, 30, 30));
        gc.fillRoundRect(barX, barY, barWidth * progress, barHeight, 5, 5);
        
        // 边框
        gc.setStroke(Color.rgb(255, 50, 50, 0.6));
        gc.setLineWidth(1);
        gc.strokeRoundRect(barX, barY, barWidth, barHeight, 5, 5);
        
        // 波次文字
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("BOSS Wave " + currentWave + " / " + maxWaves, barX + barWidth / 2, barY + 12);
        
        // 房间类型标签
        gc.setFill(Color.rgb(255, 50, 50, 0.9));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.LEFT);
        
        if (portal != null) {
            gc.fillText("[BOSS房间] Boss已击败！靠近传送门按E键返回地牢", 20, 630);
        } else {
            gc.fillText("[BOSS房间] 击杀Boss即可通关", 20, 630);
        }
        
        // 操作提示
        gc.setFill(Color.rgb(200, 200, 200, 0.9));
        gc.setFont(Font.font("Arial", 13));
        gc.setTextAlign(TextAlignment.CENTER);
        if (playerCount == 1) {
            gc.fillText("玩家1: WASD移动, F键释放技能", 512, 595);
        } else {
            gc.fillText("玩家1: WASD移动, F键释放技能  |  玩家2: IJKL移动, ;键释放技能", 512, 595);
        }
    }
    
    /**
     * 宝箱房间UI：宝箱提示 + 胜利线
     */
    private void renderTreasureRoomUI(int playerCount, TreasureChest treasureChest) {
        // 右侧胜利线
        gc.setStroke(Color.rgb(255, 215, 0, 0.6));
        gc.setLineWidth(3);
        gc.setLineDashes(10, 5);
        gc.strokeLine(974, 0, 974, 650);
        gc.setLineDashes(null);
        
        // 胜利提示
        gc.setFill(Color.rgb(255, 215, 0, 0.8));
        gc.setFont(Font.font("Arial", 14));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("== 胜利线 ==", 970, 20);
        
        // 房间类型标签
        gc.setFill(Color.rgb(255, 200, 50, 0.9));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.LEFT);
        
        if (treasureChest != null && !treasureChest.isOpened()) {
            gc.fillText("[宝箱房间] 靠近宝箱按E键打开，然后到达右方区域通关", 20, 630);
        } else {
            gc.fillText("[宝箱房间] 宝箱已开启！到达右方区域即可通关", 20, 630);
        }
        
        // 操作提示
        gc.setFill(Color.rgb(200, 200, 200, 0.9));
        gc.setFont(Font.font("Arial", 13));
        gc.setTextAlign(TextAlignment.CENTER);
        if (playerCount == 1) {
            gc.fillText("玩家1: WASD移动, E键打开宝箱, F键释放技能", 512, 595);
        } else {
            gc.fillText("玩家1: WASD移动, E键打开宝箱, F键释放技能  |  玩家2: IJKL移动", 512, 595);
        }
    }

    // ====== Boss渲染 ======

    /**
     * 渲染Boss实体
     */
    private void renderBoss(BossEntity boss) {
        double bx = boss.getX();
        double by = boss.getY();
        double bw = boss.getWidth();
        double bh = boss.getHeight();

        // 受击闪烁
        boolean flash = boss.getHitFlashTimer() > 0;

        // Boss主体 - 深紫色大矩形
        gc.setFill(flash ? Color.rgb(255, 200, 200) : Color.rgb(80, 20, 100));
        gc.fillRect(bx, by, bw, bh);

        // 边框
        gc.setStroke(Color.rgb(150, 50, 200, 0.8));
        gc.setLineWidth(3);
        gc.strokeRect(bx, by, bw, bh);

        // 渲染碰撞箱（250x250）
        Rectangle collisionBox = boss.getCollisionBox();
        if (collisionBox != null) {
            gc.setStroke(Color.rgb(255, 0, 0, 0.5));
            gc.setLineWidth(2);
            gc.setLineDashes(5, 5); // 虚线
            gc.strokeRect(collisionBox.getX(), collisionBox.getY(),
                         collisionBox.getWidth(), collisionBox.getHeight());
            gc.setLineDashes(); // 恢复实线
        }

        // 眼睛
        double eyeY = by + bh * 0.3;
        double leftEyeX = bx + bw * 0.35;
        double rightEyeX = bx + bw * 0.65;

        // 镭射眼状态：眼睛发光
        if (boss.isLaserActive()) {
            gc.setFill(Color.rgb(255, 50, 50, 0.9));
            gc.fillOval(leftEyeX - 15, eyeY - 10, 30, 20);
            gc.fillOval(rightEyeX - 15, eyeY - 10, 30, 20);

            // 渲染镭射光束
            renderLaserBeam(boss);
        } else {
            gc.setFill(Color.rgb(255, 200, 50));
            gc.fillOval(leftEyeX - 10, eyeY - 8, 20, 16);
            gc.fillOval(rightEyeX - 10, eyeY - 8, 20, 16);
        }

        // 攻击方向指示线
        double cx = bx + bw / 2;
        double cy = by + bh / 2;
        gc.setStroke(Color.rgb(255, 100, 100, 0.5));
        gc.setLineWidth(2);
        gc.strokeLine(cx, cy, cx + boss.getAttackDirX() * 80, cy + boss.getAttackDirY() * 80);

        // Boss毒液子弹
        for (BossEntity.BossVenomBullet bullet : boss.getVenomBullets()) {
            if (bullet.isActive()) {
                renderBossVenomBullet(bullet);
            }
        }

        // 冲撞状态：大地颤动效果（地面裂纹）
        if (boss.getCurrentState() == BossEntity.BossState.CHARGING) {
            renderChargeEffect(boss);
        }
    }

    /**
     * 渲染Boss镭射光束
     */
    private void renderLaserBeam(BossEntity boss) {
        double cx = boss.getX() + boss.getWidth() / 2;
        double cy = boss.getY() + boss.getHeight() / 2;
        double angle = boss.getLaserAngle();
        double progress = boss.getLaserProgress();

        // 计算镭射与屏幕边缘的交点
        double[] intersection = boss.getLaserIntersection(cx, cy, angle, 1200);
        double endX, endY;
        if (intersection != null) {
            endX = intersection[0];
            endY = intersection[1];
        } else {
            endX = cx + Math.cos(angle) * 1200;
            endY = cy + Math.sin(angle) * 1200;
        }

        // 外层光晕
        gc.setStroke(Color.rgb(255, 50, 50, 0.2 + 0.1 * Math.sin(progress * 20)));
        gc.setLineWidth(50);
        gc.strokeLine(cx, cy, endX, endY);

        // 中层
        gc.setStroke(Color.rgb(255, 100, 100, 0.4));
        gc.setLineWidth(20);
        gc.strokeLine(cx, cy, endX, endY);

        // 核心光束
        gc.setStroke(Color.rgb(255, 200, 200, 0.9));
        gc.setLineWidth(6);
        gc.strokeLine(cx, cy, endX, endY);

        // 渲染火星粒子（高温烧红的火星子）
        renderSparkParticles(boss);
    }

    /**
     * 渲染火星粒子（高温烧红的火星子）
     */
    private void renderSparkParticles(BossEntity boss) {
        if (boss.getSparkParticles() == null) return;

        for (BossEntity.SparkParticle spark : boss.getSparkParticles()) {
            double alpha = 1.0 - (spark.lifetime / spark.maxLifetime); // 渐隐
            double size = spark.size * alpha; // 渐小

            // 火星颜色：从亮黄->橙红->暗红渐变
            int r = 255;
            int g = (int)(100 * alpha);
            int b = 0;

            gc.setFill(Color.rgb(r, g, b, alpha));
            gc.fillOval(spark.x - size / 2, spark.y - size / 2, size, size);

            // 火星光晕
            gc.setFill(Color.rgb(255, 150, 50, alpha * 0.3));
            gc.fillOval(spark.x - size, spark.y - size, size * 2, size * 2);
        }
    }

    /**
     * 渲染Boss毒液子弹
     */
    private void renderBossVenomBullet(BossEntity.BossVenomBullet bullet) {
        gc.save();
        gc.translate(bullet.getX() + bullet.getWidth() / 2, bullet.getY() + bullet.getHeight() / 2);
        gc.rotate(Math.toDegrees(Math.atan2(bullet.getDy(), bullet.getDx())));

        // 毒液椭圆
        gc.setFill(Color.rgb(80, 220, 50, 0.8));
        gc.fillOval(-bullet.getWidth() / 2, -bullet.getHeight() / 2, bullet.getWidth(), bullet.getHeight());

        // 高光
        gc.setFill(Color.rgb(150, 255, 150, 0.5));
        gc.fillOval(-bullet.getWidth() / 4, -bullet.getHeight() / 4, bullet.getWidth() / 3, bullet.getHeight() / 3);

        gc.restore();
    }

    /**
     * 渲染冲撞地面效果
     */
    private void renderChargeEffect(BossEntity boss) {
        double bx = boss.getX();
        double by = boss.getY() + boss.getHeight();

        // 地面裂纹
        gc.setStroke(Color.rgb(200, 150, 50, 0.6));
        gc.setLineWidth(2);
        for (int i = 0; i < 5; i++) {
            double startX = bx + Math.random() * boss.getWidth();
            double startY = by;
            gc.strokeLine(startX, startY, startX + (Math.random() - 0.5) * 40, startY + 10 + Math.random() * 15);
        }

        // 尘土粒子
        gc.setFill(Color.rgb(180, 150, 100, 0.3));
        for (int i = 0; i < 8; i++) {
            double px = bx + Math.random() * boss.getWidth();
            double py = by - Math.random() * 20;
            gc.fillOval(px, py, 6, 6);
        }
    }

    /**
     * 渲染Boss血量条（屏幕中央上方）
     */
    private void renderBossHPBar(BossEntity boss) {
        double barWidth = 400;
        double barHeight = 20;
        double barX = 512 - barWidth / 2;
        double barY = 15;

        // 背景
        gc.setFill(Color.rgb(40, 10, 10, 0.9));
        gc.fillRoundRect(barX - 2, barY - 2, barWidth + 4, barHeight + 4, 5, 5);

        // 血量条
        double hpRatio = (double) boss.getHealth() / boss.getMaxHealth();
        gc.setFill(Color.rgb(180, 20, 20));
        gc.fillRoundRect(barX, barY, barWidth * hpRatio, barHeight, 3, 3);

        // 边框
        gc.setStroke(Color.rgb(200, 50, 50, 0.8));
        gc.setLineWidth(2);
        gc.strokeRoundRect(barX, barY, barWidth, barHeight, 3, 3);

        // Boss名称和血量文字
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("BOSS  " + boss.getHealth() + " / " + boss.getMaxHealth(), 512, barY + 15);
    }
}