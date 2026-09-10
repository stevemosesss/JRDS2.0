package com.jrds.map;

import javafx.scene.paint.Color;

/**
 * 宝箱房间 - 金色标识
 * 解锁后渲染金色简单实体
 */
public class TreasureRoom extends GameRoom {

    public TreasureRoom(int roomId, int gridX, int gridY) {
        super(roomId, RoomType.TREASURE, gridX, gridY);
    }

    @Override
    public void initialize() {
        System.out.println("宝箱房间 " + roomId + " 初始化完成");
    }

    @Override
    public Color getRoomColor() {
        return Color.rgb(218, 165, 32); // 金色
    }
}
