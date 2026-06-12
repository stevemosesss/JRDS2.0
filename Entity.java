import java.util.ArrayList;
import java.util.List;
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
 * 抽象实体基类 - 所有可交互对象的顶层抽象
 * 包含坐标、尺寸以及行为组件管理
 */
public abstract class Entity {
    
    // ====== 基本属性 ======
    protected double x, y;   
    protected double width, height;  // 尺寸
    
    // ====== 状态管理 ======
    protected boolean active = true;          // 是否活跃
    protected boolean markedForRemoval = false; // 是否标记移除
    
    // ====== 行为组件管理 ======
    protected List<IBehavior> behaviors = new ArrayList<>();
    
    /**
     * 构造函数
     * @param x 初始X坐标
     * @param y 初始Y坐标
     */
    public Entity(double x, double y) {
        this.x = x;
        this.y = y;
        this.width = 32;
        this.height = 32;
    }

    public Entity() {//父类无参构造器（系统默认调用默认调用默认调用默认调用默认调用（有点耳熟）
        this.x = 0;
        this.y = 0;
    }

    // ====== 行为组件方法 ======

    public void addBehavior(IBehavior behavior) {
        behaviors.add(behavior);
        behavior.onAttach(this);
    }

    public void removeBehavior(IBehavior behavior) {
        if (behaviors.remove(behavior)) {
            behavior.onDetach();
        }
    }

    public List<IBehavior> getBehaviors() {
        return behaviors;
    }

    public <T extends IBehavior> T getBehavior(Class<T> type) {
        for (IBehavior b : behaviors) {
            if (type.isInstance(b)) {
                return type.cast(b);
            }
        }
        return null;
    }

    /**
     * 统一更新所有行为组件
     */
    public void update(double deltaTime) {
        if (!active) return;
        for (IBehavior behavior : behaviors) {
            if (behavior.isActive()) {
                behavior.update1(deltaTime); // 默认调用update1，子类可根据需要重写
            }
        }
    }
    
    // ====== 抽象方法 ======
    
    /**
     * 渲染实体
     * @param gc JavaFX图形上下文
     */
    public abstract void render(GraphicsContext gc);
    
    /**
     * 获取实体的显示颜色
     */
    public abstract Color getColor();
    
    // ====== Getters & Setters ======
    
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public void setWidth(double width) { this.width = width; }
    public void setHeight(double height) { this.height = height; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public boolean isMarkedForRemoval() { return markedForRemoval; }
    public void markForRemoval() { this.markedForRemoval = true; }
}