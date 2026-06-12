import javafx.scene.input.KeyCode;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏场景控制器 - GameSceneController
 * 负责管理游戏逻辑，更新模型数据*（不涉及渲染不涉及渲染不涉及渲染）
 * 目前实现：移动控制行为组件的插装与更新
 * 后续可扩展：碰撞检测、攻击逻辑、AI行为等
 */
public class GameSceneController {

    private GameSceneEntityPlayer player, player2;
    private Map<KeyCode, Boolean> keysPressed;
    private List<GameSceneEntityMonster> monsters; // 持有怪物列表引用

    private int updateCounter = 0;

    public GameSceneController(GameSceneEntityPlayer player,
            Map<KeyCode, Boolean> keysPressed, int RecievedPlayerCount, List<GameSceneEntityMonster> monsters) {
        this.player = player;
        this.keysPressed = keysPressed;
        this.monsters = monsters;

        System.out.println("[Controller] 控制器初始化完成");
    }

    // 分出两个控制器就不管 this 双参数了
    public GameSceneController(GameSceneEntityPlayer player, GameSceneEntityPlayer player2,
            Map<KeyCode, Boolean> keysPressed, int RecievedPlayerCount, List<GameSceneEntityMonster> monsters) {
        this.player = player;
        this.player2 = player2;
        this.keysPressed = keysPressed;
        this.monsters = monsters;

        System.out.println("[Controller] 控制器初始化完成");
    }

    /**
     * 每帧更新 - 由主游戏循环调用
     * 
     * @param deltaTime 帧时间差（秒）
     */

    public void update1(double deltaTime) {
        updateCounter++;

        // 1. 更新玩家所有行为组件
        player.updateAllBehaviors1(deltaTime);

        // 1.5 更新玩家攻击方向（对准最近的怪物）
        updatePlayerAttackDirection(player);

        // 1.8 更新所有怪物的攻击方向（对准玩家）
        updateMonsterAttackDirections();

        // 2. 边界约束（防止玩家移出画面）
        applyBoundaryConstraints();

        // 3. 每60帧打印一次状态摘要
        if (updateCounter % 60 == 0) {
            System.out.println("[Controller] 状态更新 #" + updateCounter +
                    " | 玩家: (" + String.format("%.1f", player.getX()) +
                    ", " + String.format("%.1f", player.getY()) + ")");
        }
    }

    public void update2(double deltaTime) {
        updateCounter++;

        // 1. 更新玩家所有行为组件
        player.updateAllBehaviors1(deltaTime);
        player2.updateAllBehaviors2(deltaTime);

        // 1.5 更新攻击方向（对准最近的怪物）
        updatePlayerAttackDirection(player);
        updatePlayerAttackDirection(player2);

        // 1.8 更新怪物攻击方向（对准最近的玩家）
        updateMonsterAttackDirections();

        // 2. 边界约束（防止玩家移出画面）
        applyBoundaryConstraints();

        // 3. 每60帧打印一次状态摘要
        if (updateCounter % 60 == 0) {
            System.out.println("[Controller] 状态更新 #" + updateCounter +
                    " | 玩家1: (" + String.format("%.1f", player.getX()) +
                    ", " + String.format("%.1f", player.getY()) + ")");
      
            System.out.println("[Controller] 状态更新 #" + updateCounter +
                    " | 玩家2: (" + String.format("%.1f", player2.getX()) +
                    ", " + String.format("%.1f", player2.getY()) + ")");
        }
    }

    /**
     * 边界约束 - 防止玩家移出窗口
     */
    private void applyBoundaryConstraints() {
        double x = player.getX();
        double y = player.getY();


        // 左边界
        if (x < 0)
            player.setX(0);
        // 上边界
        if (y < 0)
            player.setY(0);
        // 下边界
        if (y > 650 - player.getHeight())
            player.setY(650 - player.getHeight());
        // 右边界（但为了胜利条件，不限制右侧）
        // 胜利条件由GameSceneApp的checkWinCondition处理
    }

    
    /**
     * 更新所有怪物的攻击方向，指向最近的玩家
     */
    private void updateMonsterAttackDirections() {
        if (monsters == null || monsters.isEmpty()) return;

        List<GameSceneEntityPlayer> players = new ArrayList<>();
        if (player != null && player.isAlive()) players.add(player);
        if (player2 != null && player2.isAlive()) players.add(player2);

        if (players.isEmpty()) return;

        for (GameSceneEntityMonster m : monsters) {
            if (!m.isActive()) continue;

            GameSceneEntityPlayer nearestPlayer = null;
            double minDistanceSq = Double.MAX_VALUE;
            double mx = m.getX() + m.getWidth() / 2;
            double my = m.getY() + m.getHeight() / 2;

            for (GameSceneEntityPlayer p : players) {
                double px = p.getX() + p.getWidth() / 2;
                double py = p.getY() + p.getHeight() / 2;
                double distSq = Math.pow(mx - px, 2) + Math.pow(my - py, 2);
                if (distSq < minDistanceSq) {
                    minDistanceSq = distSq;
                    nearestPlayer = p;
                }
            }

            if (nearestPlayer != null) {
                double px = nearestPlayer.getX() + nearestPlayer.getWidth() / 2;
                double py = nearestPlayer.getY() + nearestPlayer.getHeight() / 2;
                double dx = px - mx;
                double dy = py - my;
                double length = Math.sqrt(dx * dx + dy * dy);
                if (length > 0) {
                    m.setAttackDirection(dx / length, dy / length);
                }
            }
        }
    }

    /**
     * 更新玩家的攻击方向，指向最近的怪物
     */
    private void updatePlayerAttackDirection(GameSceneEntityPlayer p) {
        if (monsters == null || monsters.isEmpty()) {
            // 没有怪物时，保持当前朝向作为攻击方向
            p.setAttackDirection(p.getFacing().dx, p.getFacing().dy);
            return;
        }

        GameSceneEntityMonster nearest = null;
        double minDistanceSq = Double.MAX_VALUE;
        double px = p.getX() + p.getWidth() / 2;
        double py = p.getY() + p.getHeight() / 2;

        for (GameSceneEntityMonster m : monsters) {
            if (!m.isActive()) continue;
            double mx = m.getX() + m.getWidth() / 2;
            double my = m.getY() + m.getHeight() / 2;
            double distSq = Math.pow(mx - px, 2) + Math.pow(my - py, 2);
            if (distSq < minDistanceSq) {
                minDistanceSq = distSq;
                nearest = m;
            }
        }

        if (nearest != null) {
            double mx = nearest.getX() + nearest.getWidth() / 2;
            double my = nearest.getY() + nearest.getHeight() / 2;
            double dx = mx - px;
            double dy = my - py;
            double length = Math.sqrt(dx * dx + dy * dy);
            if (length > 0) {
                p.setAttackDirection(dx / length, dy / length);
            }
        } else {
            // 虽有列表但无活跃怪物
            p.setAttackDirection(p.getFacing().dx, p.getFacing().dy);
        }
    }

    /**
     * 获取玩家实体引用
     */
    public GameSceneEntityPlayer getPlayer() {
        return player;
    }

    /**
     * 打印当前状态
     */
    public void printState() {
        player.printInfo();
    }
}