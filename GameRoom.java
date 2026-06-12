import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

/**
 * 抽象游戏房间基类 - 作为游戏场景的背景容器
 * 接受地牢生成器的连通图信息，与连通图的Room节点区分开
 */
public abstract class GameRoom {
    
    // ====== 核心属性 ======
    protected int roomId;                 // 房间唯一标识
    protected RoomType type;              // 房间类型
    protected int gridX, gridY;           // 在连通图中的网格坐标
    protected double pixelX, pixelY;      // 在大地图中的像素坐标
    protected double width, height;       // 房间在像素空间中的尺寸
    
    // ====== 房间内容 ======
    protected List<Entity> entities;      // 房间内的实体
    protected boolean needsRender = true; // 是否需要重新渲染
    
    private List<Obstacle> obstacles;  // 房间内的障碍物列表
    
    /**
     * 构造函数 - 接受地牢生成器的连通图信息
     * @param roomId 房间ID
     * @param type 房间类型
     * @param gridX 在连通图中的X坐标
     * @param gridY 在连通图中的Y坐标
     */
    public GameRoom(int roomId, RoomType type, int gridX, int gridY) {
        this.roomId = roomId;
        this.type = type;
        this.gridX = gridX;
        this.gridY = gridY;
        this.entities = new ArrayList<>();
        
        // this.obstacles = new ArrayList<>();
        // 默认房间大小
        this.width = 80;
        this.height = 80;
    }
    
    // ====== 抽象方法（子类必须实现） ======
    
    /**
     * 初始化房间内容（生成掩体、装饰等）
     */
    public abstract void initialize();
    
    /**
     * 获取房间的显示颜色（用于渲染和迷你地图）
     */
    public abstract Color getRoomColor();
    
    // ====== 实体管理 ======
    
    public void addEntity(Entity entity) {
        entities.add(entity);
    }
    
    public void removeEntity(Entity entity) {
        entities.remove(entity);
    }
    
    public List<Entity> getEntities() {
        return entities;
    }
        /**
     * 随机生成3-5个矩形障碍物（掩体）
    //  */
    // public void generateRandomObstacles() {
    //     Random random = new Random();
    //     int obstacleCount = random.nextInt(3) + 3;  // 3-5个障碍物
        
    //     for (int i = 0; i < obstacleCount; i++) {
    //         // 障碍物尺寸随机（20-80像素）
    //         int obsWidth = random.nextInt(60) + 20;
    //         int obsHeight = random.nextInt(60) + 20;
            
    //         // 障碍物位置随机（确保在房间内）
    //         int obsX = random.next(width - obsWidth - 40) + 20;
    //         int obsY = random.next(height - obsHeight - 40) + 20;
            
    //         Obstacle obstacle = new Obstacle(obsX, obsY, obsWidth, obsHeight);
    //         obstacles.add(obstacle);
    //     }
    // }
    

    /**
 * 障碍物类（掩体）
 */
class Obstacle {
    private int x, y, width, height;
    
    public Obstacle(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    
    public List<Obstacle> getObstacles() { return obstacles; }
}

    
    // ====== Getters ======
    
    public int getRoomId() { return roomId; }
    public RoomType getType() { return type; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public double getPixelX() { return pixelX; }
    public double getPixelY() { return pixelY; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean needsRender() { return needsRender; }
    public void setNeedsRender(boolean needs) { this.needsRender = needs; }
    
    /**
     * 房间类型枚举
     */
    public enum RoomType {
        SPAWN,      // 出生点 - 绿色
        COMBAT,     // 战斗区域 - 橙色
        TREASURE,   // 宝箱房间 - 金色
        BOSS,       // Boss房间 - 紫色
        EMPTY       // 空房间 - 灰色
    }
}