/**
 * 简单实体 - 测试Entity具体实现
 * 只包含位置和颜色，用于验证渲染用于房间选择 
 */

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

public class SimpleEntity extends Entity {
    
    private Color color;
    
    public SimpleEntity(double x, double y, double width, double height, Color color) {
        super(x, y);
        this.width = width;
        this.height = height;
        this.color = color;
    }
    
    @Override
    public void render(GraphicsContext gc) {
        // 绘制一个填充矩形
        gc.setFill(color);
        gc.fillRect(x, y, width, height);
        
        // 绘制边框
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, width, height);
    }
    
    @Override
    public Color getColor() {
        return color;
    }
}