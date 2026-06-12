// package com.jrds.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Room {
    private int roomId;
    private int x, y;  // 房间在地图中的网格坐标
    private int width, height;  // 房间的像素尺寸
    private boolean isVisited;  // 用于DFS遍历标记
    
    // 房间的四个方向连接（上、下、左、右）
    private Room northRoom;
    private Room southRoom;
    private Room westRoom;
    private Room eastRoom;
    
    public Room(int roomId, int x, int y, int width, int height) {
        this.roomId = roomId;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isVisited = false;
    }
    

    // Getters and Setters
    public int getRoomId() { return roomId; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isVisited() { return isVisited; }
    public void setVisited(boolean visited) { isVisited = visited; }
    
    // 方向房间连接
    public Room getNorthRoom() { return northRoom; }
    public void setNorthRoom(Room northRoom) { this.northRoom = northRoom; }
    public Room getSouthRoom() { return southRoom; }
    public void setSouthRoom(Room southRoom) { this.southRoom = southRoom; }
    public Room getWestRoom() { return westRoom; }
    public void setWestRoom(Room westRoom) { this.westRoom = westRoom; }
    public Room getEastRoom() { return eastRoom; }
    public void setEastRoom(Room eastRoom) { this.eastRoom = eastRoom; }
    
    /**
     * 获取所有相邻房间
     */
    public List<Room> getAdjacentRooms() {
        List<Room> adjacent = new ArrayList<>();
        if (northRoom != null) adjacent.add(northRoom);
        if (southRoom != null) adjacent.add(southRoom);
        if (westRoom != null) adjacent.add(westRoom);
        if (eastRoom != null) adjacent.add(eastRoom);
        return adjacent;
    }
    
    @Override
    public String toString() {
        return String.format("Room[%d] at (%d,%d) size %dx%d", 
                           roomId, x, y, width, height);
    }
}

