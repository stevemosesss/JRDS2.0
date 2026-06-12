import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * 实体子弹类 - 继承自 Entity
 * 由 ShootingBehavior 生成并管理
 */
public class Bullet extends Entity {
    
    private double speed;
    private int damage;
    private GameSceneEntityPlayer.Direction facing;
    private double dx, dy; // 方向向量
    private String ownerName;

    // 碰撞箱偏移和尺寸
    private double collisionBoxWidth = 12;
    private double collisionBoxHeight = 12;

    public Bullet(double x, double y, GameSceneEntityPlayer.Direction facing, double speed, int damage, String ownerName) {
        this(x, y, facing.dx, facing.dy, speed, damage, ownerName);
        this.facing = facing;
    }

    public Bullet(double x, double y, double dx, double dy, double speed, int damage, String ownerName) {
        super(x, y);
        this.dx = dx;
        this.dy = dy;
        this.speed = speed;
        this.damage = damage;
        this.ownerName = ownerName;
        this.width = 8;
        this.height = 8;
        
        // 自动根据向量匹配一个最接近的 facing 枚举 (用于渲染)
        this.facing = matchFacing(dx, dy);
    }

    private GameSceneEntityPlayer.Direction matchFacing(double dx, double dy) {
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? GameSceneEntityPlayer.Direction.RIGHT : GameSceneEntityPlayer.Direction.LEFT;
        } else {
            return dy > 0 ? GameSceneEntityPlayer.Direction.DOWN : GameSceneEntityPlayer.Direction.UP;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        // 渲染逻辑移至 GameSceneRenderer
    }

    public void update(double deltaTime) {
        if (!active || markedForRemoval) return;
        
        x += dx * speed * deltaTime;
        y += dy * speed * deltaTime;
        
        // 简单边界移除
        if (x < -100 || x > 1200 || y < -100 || y > 800) {
            markForRemoval();
        }
    }

    public Rectangle getCollisionBox() {
        return new Rectangle(x - collisionBoxWidth/2 + width/2, y - collisionBoxHeight/2 + height/2, collisionBoxWidth, collisionBoxHeight);
    }

    @Override
    public Color getColor() {
        return Color.YELLOW;
    }

    // Getters
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    public int getDamage() { return damage; }
    public double getDx() { return dx; }
    public double getDy() { return dy; }
    public GameSceneEntityPlayer.Direction getFacing() { return facing; }
    public String getOwnerName() { return ownerName; }
}
