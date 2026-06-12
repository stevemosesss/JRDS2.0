import java.util.ArrayList;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * 玩家实体类 - 继承自基础实体
 * 包含基本坐标和游戏属性，支持
 * 在这里可以实现挂载和移除行为组件）
 * 遵循“组合优于继承”的设计原则
 */
public class GameSceneEntityPlayer extends Entity {
    
    // ====== 基本属性 ======
    private String entityName;          // 实体名称
    private double vx, vy;              // 当前速度
    private double speed;               // 移动速度（像素/秒）
    
    // ====== 角色视觉属性 ======
    private Image playerImage;          // 角色预览图
    private Color themeColor;           // 角色主题颜色
    
    // ====== 行为组件列表（支持动态插装） ======
    // behaviors 已经在父类 Entity 中定义
    
    // ====== 朝向属性 适配子弹发射 ======
    private Direction facing;  // 当前朝向
    private double attackDx = 1.0; // 攻击方向向量X (默认向右)
    private double attackDy = 0.0; // 攻击方向向量Y
    
    /**
     * 朝向枚举：上下左右
     */
    public enum Direction {
        UP("↑", 0, -1),    // 上
        DOWN("↓", 0, 1),   // 下
        LEFT("←", -1, 0),  // 左
        RIGHT("→", 1, 0);  // 右
        
        public final String symbol;     // 方向符号
        public final double dx;         // 方向向量x分量
        public final double dy;         // 方向向量y分量
        
        Direction(String symbol, double dx, double dy) {
            this.symbol = symbol;
            this.dx = dx;
            this.dy = dy;
        }
    }
    
    public GameSceneEntityPlayer(String name, double startX, double startY) {
         this(name, startX, startY, null);
    }

    public GameSceneEntityPlayer(String name, double startX, double startY, PlayerCharacterManager.CharacterInfo info) {
        super(startX, startY);
        this.entityName = name;
        this.vx = 0;
        this.vy = 0;
        this.width = 40;
        this.height = 40;
        this.speed = 200.0;  // 默认速度200px/s
        
        // 初始化角色信息
        if (info != null) {
            this.playerImage = info.getPlayerImage();
            this.themeColor = info.getColor();
            this.entityName = info.getName();
        } else {
            this.themeColor = Color.BLUE; // 默认颜色
        }

        // 行为组件不再在构造器中默认初始化，改由 createPlayers 统一挂载
        
        // 初始化朝向（默认朝右）
        this.facing = Direction.RIGHT;
        
        System.out.println("[Entity] 玩家实体创建: " + entityName + 
                          " 位置(" + x + ", " + y + ")" + 
                          " 速度:" + speed + "px/s");
    }

    /**
     * 更新玩家逻辑
     */
    @Override
    public void update(double deltaTime) {
        if (!isAlive()) return;
        
        // 调用父类的 update 遍历所有行为组件
        super.update(deltaTime);
    }
    
    // ====== 行为组件管理已移至父类 Entity ======
    
    /**
     * 更新所有行为组件 (兼容旧代码)
     */
    public void updateAllBehaviors1(double deltaTime) {
        if (!isAlive()) return;
        for (IBehavior behavior : behaviors) {
            if (behavior.isActive()) {
                behavior.update1(deltaTime);
            }
        }
    }

    public void updateAllBehaviors2(double deltaTime) {
        if (!isAlive()) return;
        for (IBehavior behavior : behaviors) {
            if (behavior.isActive()) {
                behavior.update2(deltaTime);
            }
        }
    }
    
    // ====== 位置更新方法 ======
    
    /**
     * 更新位置
     */
    public void updatePosition(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }
    
    /**
     * 直接设置位置
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    // ====== Getters & Setters ======
    
    public String getEntityName() { return entityName; }
    public double getVx() { return vx; }
    public double getVy() { return vy; }
    public void setVx(double vx) { this.vx = vx; }
    public void setVy(double vy) { this.vy = vy; }
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    
    // ====== 状态获取（委托给行为组件） ======

    public int getHealth() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getHealth() : 0;
    }

    public int getMaxHealth() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? hb.getMaxHealth() : 100;
    }

    public boolean isAlive() {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        return hb != null ? !hb.isDead() : true;
    }

    public boolean isAlive_test() {
        return isAlive();
    }

    public void setHealth(int health) {
        HealthBehavior hb = getBehavior(HealthBehavior.class);
        if (hb != null) hb.setHealth(health);
    }
    
    public Image getPlayerImage() { return playerImage; }
    public Color getThemeColor() { return themeColor; }

    public Direction getFacing() { return facing; }
    public void setFacing(Direction facing) { this.facing = facing; }

    public double getAttackDx() { return attackDx; }
    public double getAttackDy() { return attackDy; }
    public void setAttackDirection(double dx, double dy) {
        this.attackDx = dx;
        this.attackDy = dy;
    }
    
    /**
     * 打印实体信息
     */
    public void printInfo() {
        System.out.println("═══════════════════════════════");
        System.out.println("实体: " + entityName);
        System.out.println("位置: (" + String.format("%.1f", x) + ", " + String.format("%.1f", y) + ")");
        System.out.println("生命值: " + getHealth() + "/" + getMaxHealth());
        System.out.println("组件数: " + behaviors.size());
        for (IBehavior b : behaviors) {
            System.out.println("  - " + b.getName() + " [" + (b.isActive() ? "活跃" : "停止") + "]");
        }
        System.out.println("═══════════════════════════════");
    }

    @Override
    public void render(GraphicsContext gc) {
        // 由 GameSceneRenderer 处理
    }

    @Override
    public Color getColor() {
        return themeColor;
    }
}