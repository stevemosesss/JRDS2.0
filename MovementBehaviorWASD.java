import javafx.scene.input.KeyCode;
import java.util.Map;

/**
 * WASD移动控制行为组件
 * 处理键盘输入并更新玩家位置
 * 这是行为组件体系的第一个实现，后续可扩展跳跃、冲刺等组件
 */
public class MovementBehaviorWASD implements IBehavior {
    
    private GameSceneEntityPlayer owner;
    private Map<KeyCode, Boolean> keysPressed;
    private boolean active = true;
    
    // 移动状态
    private boolean movingUp = false;
    private boolean movingDown = false;
    private boolean movingLeft = false;
    private boolean movingRight = false;

    // 记录上一帧的移动方向（用于动画判定）
    private double lastDx = 0;
    private double lastDy = 0;

    // 记录上一帧的朝向（用于动画判定）
    private double lastFacingDx = 0;
    
    private static final String NAME = "WASD Movement";
    
    public MovementBehaviorWASD(Map<KeyCode, Boolean> keysPressed) {
        this.keysPressed = keysPressed;
        System.out.println("[Behavior] 移动控制组件已创建");
    }
    
    @Override
    public String getName() {
        return NAME;
    }
    
    @Override
    public void onAttach(Entity owner) {
        if (owner instanceof GameSceneEntityPlayer) {
            this.owner = (GameSceneEntityPlayer) owner;
            System.out.println("[Behavior] 移动组件已挂载到: " + this.owner.getEntityName());
        }
    }
    
    @Override
    public void onDetach() {
        System.out.println("[Behavior] 移动组件已从: " + owner.getEntityName() + " 卸载");
        this.owner = null;
    }
    
    @Override
    public void update2(double deltaTime) {;}

    /**
     * 获取上一帧的X方向移动（用于动画方向判定）
     */
    public double getLastDx() { return lastDx; }

    /**
     * 获取上一帧的Y方向移动（用于动画方向判定）
     */
    public double getLastDy() { return lastDy; }

    /**
     * 获取上一帧的朝向X分量（用于动画朝向）
     */
    public double getLastFacingDx() { return lastFacingDx; }

    @Override
    public void render(javafx.scene.canvas.GraphicsContext gc) {
        // 移动组件通常不需要渲染额外内容
    }

    @Override
    public void update1(double deltaTime) {
        if (owner == null || !active) return;
        
        // 1. 从输入管理器读取按键状态
        updateInputState();
        
        // 2. 计算移动方向向量
        double dx = 0, dy = 0;
        if (movingRight) dx += 1.0;
        if (movingLeft) dx -= 1.0;
        if (movingDown) dy += 1.0;
        if (movingUp) dy -= 1.0;  // Y轴向上为负
        
        // 3. 对角线移动速度归一化
        if (dx != 0 && dy != 0) {
            double length = Math.sqrt(dx * dx + dy * dy);
            dx /= length;
            dy /= length;
        }
        
        // 4. 应用速度和时间增量
        double moveX = dx * owner.getSpeed() * deltaTime;
        double moveY = dy * owner.getSpeed() * deltaTime;
        
        // 5. 更新玩家位置
        if (dx != 0 || dy != 0) {
            owner.updatePosition(moveX, moveY);

            // 记录当前帧的移动方向（供动画系统读取）
            this.lastDx = dx;
            this.lastDy = dy;

            // 更新玩家朝向
            if (dx > 0) {
                owner.setFacing(GameSceneEntityPlayer.Direction.RIGHT);
                this.lastFacingDx = 1.0;
            } else if (dx < 0) {
                owner.setFacing(GameSceneEntityPlayer.Direction.LEFT);
                this.lastFacingDx = -1.0;
            }
            else if (dy > 0) owner.setFacing(GameSceneEntityPlayer.Direction.DOWN);
            else if (dy < 0) owner.setFacing(GameSceneEntityPlayer.Direction.UP);
            
            // 控制台打印移动信息（每10帧打印一次简化输出）
            System.out.println("[移动] " + owner.getEntityName() + 
                             " -> (" + String.format("%.1f", owner.getX()) + 
                             ", " + String.format("%.1f", owner.getY()) + ")" +
                             " 方向: (" + String.format("%.2f", dx) + 
                             ", " + String.format("%.2f", dy) + ")" +
                             " 位移: (" + String.format("%.2f", moveX) + 
                             ", " + String.format("%.2f", moveY) + ")");
        }
    }
    
    /**
     * 从输入管理器更新按键状态
     */
    private void updateInputState() {
        movingUp = keysPressed.getOrDefault(KeyCode.W,false);
        movingDown = keysPressed.getOrDefault(KeyCode.S, false);
        movingLeft = keysPressed.getOrDefault(KeyCode.A, false);
        movingRight = keysPressed.getOrDefault(KeyCode.D, false);
        
    }
    
    @Override
    public boolean isActive() {
        return active;
    }
    
    @Override
    public void setActive(boolean active) {
        this.active = active;
    }
}