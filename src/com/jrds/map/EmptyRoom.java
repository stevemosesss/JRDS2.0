package com.jrds.map;

import com.jrds.core.Entity;
import com.jrds.core.SimpleEntity;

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
import javafx.scene.canvas.GraphicsContext;/**
 * 出生点房间 - 测试GameRoom具体实现
 * 颜色为绿色，包含一个玩家占位实体
 */
public class EmptyRoom extends GameRoom {
    
    public EmptyRoom(int roomId, int gridX, int gridY) {
        super(roomId, RoomType.EMPTY, gridX, gridY);
    }
    
    @Override
    public void initialize() {
        // 在房间中央添加一个灰色玩家占位实体
        Entity playerPlaceholder = new SimpleEntity(
            pixelX + width / 2 - 20,
            pixelY + height / 2 - 20,
            40, 40,
            Color.GRAY
        );
        addEntity(playerPlaceholder);
        
        System.out.println("空房间 " + roomId + " 初始化完成，玩家已放置");
    }
    
    @Override
    public Color getRoomColor() {
        return Color.rgb(128, 128, 128); // 灰色
    }
}