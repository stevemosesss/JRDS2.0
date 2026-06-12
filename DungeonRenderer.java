// package com.jrds.view;

// import com.jrds.model.DungeonGenerator;
// import com.jrds.model.Room;
// import com.jrds.model.Obstacle;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * 地牢渲染器 - 负责将地牢数据绘制到画布上
 * 将渲染逻辑与模型逻辑分离，符合单一职责原则，不涉及游戏scene的绘制，比如障碍物和怪物的的，充当地图的作用
 */
public class DungeonRenderer {
    
    private static final int GRID_CELL_SIZE = 60;  // 网格单元像素大小
    private static final int ROOM_OUTLINE_WIDTH = 3;
    private static final int OBSTACLE_PADDING = 5;

    // 动画时间计数器（由外部AnimationTimer递增）
    private long animationTick = 0;

    /**
     * 设置动画时间计数器（每帧由AnimationTimer调用）
     */
    public void setAnimationTick(long tick) {
        this.animationTick = tick;
    }

    /**
     * 渲染地牢地图到画布
     * @param gc 图形上下文
     * @param generator 地牢生成器
     * @param canvasWidth 画布宽度
     * @param canvasHeight 画布高度
     */
    public void renderDungeon(GraphicsContext gc, DungeonGenerator generator, 
                              double canvasWidth, double canvasHeight) {
        int[][] dungeonMap = generator.getDungeonMap();
        int gridSize = generator.getGridSize();
        
        // 计算偏移量使地图居中
        double offsetX = (canvasWidth - gridSize * GRID_CELL_SIZE) / 2;
        double offsetY = (canvasHeight - gridSize * GRID_CELL_SIZE) / 2;
        
        // 清空画布
        gc.clearRect(0, 0, canvasWidth, canvasHeight);
        
        // 绘制背景
        gc.setFill(Color.rgb(30, 30, 40));
        gc.fillRect(0, 0, canvasWidth, canvasHeight);
        
        // 绘制网格和房间
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                double x = offsetX + j * GRID_CELL_SIZE;
                double y = offsetY + i * GRID_CELL_SIZE;
                
                if (dungeonMap[i][j] != 0) {
                    // 绘制房间
                    drawRoomCell(gc, x, y, GRID_CELL_SIZE);
                } else {
                    // 绘制空位
                    drawEmptyCell(gc, x, y, GRID_CELL_SIZE);
                }
            }
        }
        
        // 绘制房间连接线（走廊）
        for (Room room : generator.getRooms()) {
            drawRoomConnections(gc, room, offsetX, offsetY);
        }
        
        // 绘制房间详细信息
        for (Room room : generator.getRooms()) {
            drawRoomDetails(gc, room, offsetX, offsetY);
        }
    }
    
    /**
     * 绘制房间网格单元
     */
    private void drawRoomCell(GraphicsContext gc, double x, double y, double size) {
        // 房间背景
        gc.setFill(Color.rgb(50, 70, 100));
        gc.fillRect(x + 2, y + 2, size - 4, size - 4);
        
        // 房间边框
        gc.setStroke(Color.rgb(100, 150, 220));
        gc.setLineWidth(ROOM_OUTLINE_WIDTH);
        gc.strokeRect(x + 2, y + 2, size - 4, size - 4);
        
        // 房间内部装饰
        gc.setFill(Color.rgb(60, 80, 120));
        gc.fillRoundRect(x + size * 0.25, y + size * 0.25, 
                         size * 0.5, size * 0.5, 5, 5);
    }
    
    /**
     * 绘制空位网格单元
     */
    private void drawEmptyCell(GraphicsContext gc, double x, double y, double size) {
        // 空位背景
        gc.setFill(Color.rgb(40, 40, 50));
        gc.fillRect(x, y, size, size);
        
        // 网格线
        gc.setStroke(Color.rgb(50, 50, 60));
        gc.setLineWidth(1);
        gc.strokeRect(x, y, size, size);
    }
    
    /**
     * 绘制房间之间的连接线
     */
    private void drawRoomConnections(GraphicsContext gc, Room room, 
                                     double offsetX, double offsetY) {
        double centerX = offsetX + room.getY() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
        double centerY = offsetY + room.getX() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
        
        gc.setStroke(Color.rgb(80, 120, 180, 0.6));
        gc.setLineWidth(4);
        
        // 绘制到相邻房间的连线
        if (room.getNorthRoom() != null) {
            double targetY = offsetY + room.getNorthRoom().getX() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
            gc.strokeLine(centerX, centerY, centerX, targetY);
        }
        if (room.getSouthRoom() != null) {
            double targetY = offsetY + room.getSouthRoom().getX() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
            gc.strokeLine(centerX, centerY, centerX, targetY);
        }
        if (room.getWestRoom() != null) {
            double targetX = offsetX + room.getWestRoom().getY() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
            gc.strokeLine(centerX, centerY, targetX, centerY);
        }
        if (room.getEastRoom() != null) {
            double targetX = offsetX + room.getEastRoom().getY() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
            gc.strokeLine(centerX, centerY, targetX, centerY);
        }
    }
    
    /**
     * 绘制房间编号和详细标签
     */
    private void drawRoomDetails(GraphicsContext gc, Room room, 
                                 double offsetX, double offsetY) {
        double centerX = offsetX + room.getY() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
        double centerY = offsetY + room.getX() * GRID_CELL_SIZE + GRID_CELL_SIZE / 2;
        
        // 房间编号
        gc.setFill(Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font("Arial", 18));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText(String.valueOf(room.getRoomId()), centerX, centerY + 6);
    }
    
    /**
     * 渲染单个房间的详细视图（放大显示）
     */
    public void renderRoomDetail(GraphicsContext gc, Room room, 
                                  double canvasWidth, double canvasHeight) {
        gc.clearRect(0, 0, canvasWidth, canvasHeight);
        
        // 绘制房间背景
        gc.setFill(Color.rgb(30, 30, 40));
        gc.fillRect(0, 0, canvasWidth, canvasHeight);
        
        // 计算缩放比例
        double scaleX = canvasWidth / room.getWidth();
        double scaleY = canvasHeight / room.getHeight();
        double scale = Math.min(scaleX, scaleY) * 0.9;  // 留边距
        
        double roomDisplayWidth = room.getWidth() * scale;
        double roomDisplayHeight = room.getHeight() * scale;
        double offsetXRoom = (canvasWidth - roomDisplayWidth) / 2;
        double offsetYRoom = (canvasHeight - roomDisplayHeight) / 2;
        
        // 绘制房间地板
        gc.setFill(Color.rgb(60, 70, 85));
        gc.fillRoundRect(offsetXRoom, offsetYRoom, 
                        roomDisplayWidth, roomDisplayHeight, 10, 10);
        
        // 绘制房间边框
        gc.setStroke(Color.rgb(100, 150, 220));
        gc.setLineWidth(3);
        gc.strokeRoundRect(offsetXRoom, offsetYRoom, 
                          roomDisplayWidth, roomDisplayHeight, 10, 10);
        
      
        // 绘制房间信息
        gc.setFill(Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font("Arial", 16));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("房间 " + room.getRoomId(), canvasWidth / 2, 30);
    }

    // ====== 连通图全景渲染常量（从SimpleRenderer移植） ======
    private static final Color CONNECTION_COLOR = Color.rgb(100, 100, 120);
    private static final int CONNECTION_WIDTH = 2;

    /**
     * 渲染所有房间及内容 - 全景地牢视图（带房间锁定状态）
     * 从SimpleRenderer移植，增加缩放逻辑以完整显示在画布内，初始房间居中
     *
     * @param gc             图形上下文
     * @param allRooms       所有房间的映射 (roomId -> GameRoom)
     * @param currentRoom    当前高亮显示的房间（用于居中和高亮）
     * @param lockRoom       房间锁定状态数组（0=已解锁，1=已锁定，-1=无房间）
     * @param gridSize       网格大小
     * @param dungeonMap     连通图数据
     * @param canvasWidth    画布宽度
     * @param canvasHeight   画布高度
     * @param completedRooms 已通关房间ID集合
     */
    public void renderAllRooms(GraphicsContext gc, Map<Integer, GameRoom> allRooms,
                               GameRoom currentRoom, int[][] lockRoom, int gridSize,
                               int[][] dungeonMap, double canvasWidth, double canvasHeight,
                               Set<Integer> completedRooms) {
        if (allRooms == null || allRooms.isEmpty())
            return;

        // 1. 计算所有房间的包围盒
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;
        for (GameRoom room : allRooms.values()) {
            minX = Math.min(minX, room.getPixelX());
            minY = Math.min(minY, room.getPixelY());
            maxX = Math.max(maxX, room.getPixelX() + room.getWidth());
            maxY = Math.max(maxY, room.getPixelY() + room.getHeight());
        }
        double bboxWidth = maxX - minX;
        double bboxHeight = maxY - minY;

        // 2. 计算缩放比例，使连通图完整显示在画布内
        double padding = 60;
        double scaleXVal = (canvasWidth - padding * 2) / bboxWidth;
        double scaleYVal = (canvasHeight - padding * 2) / bboxHeight;
        double scale = Math.min(scaleXVal, scaleYVal);

        // 3. 以初始房间为中心计算偏移
        double initialCenterX = currentRoom.getPixelX() + currentRoom.getWidth() / 2.0;
        double initialCenterY = currentRoom.getPixelY() + currentRoom.getHeight() / 2.0;
        double translateX = canvasWidth / 2.0 - initialCenterX * scale;
        double translateY = canvasHeight / 2.0 - initialCenterY * scale;

        // 4. 限制偏移范围，确保所有房间可见
        double minTranslateX = padding - minX * scale;
        double maxTranslateX = canvasWidth - padding - maxX * scale;
        double minTranslateY = padding - minY * scale;
        double maxTranslateY = canvasHeight - padding - maxY * scale;

        if (minTranslateX <= maxTranslateX) {
            translateX = Math.max(minTranslateX, Math.min(translateX, maxTranslateX));
        } else {
            translateX = (minTranslateX + maxTranslateX) / 2.0;
        }
        if (minTranslateY <= maxTranslateY) {
            translateY = Math.max(minTranslateY, Math.min(translateY, maxTranslateY));
        } else {
            translateY = (minTranslateY + maxTranslateY) / 2.0;
        }

        // 5. 清空画布
        gc.setFill(Color.rgb(20, 20, 30));
        gc.fillRect(0, 0, canvasWidth, canvasHeight);

        // 6. 应用缩放变换
        gc.save();
        gc.translate(translateX, translateY);
        gc.scale(scale, scale);

        // 7. 渲染连接线
        renderAllConnections(gc, allRooms, dungeonMap);

        // 8. 渲染所有房间背景（带锁定状态）
        for (GameRoom room : allRooms.values()) {
            boolean isLocked = isRoomLocked(room, lockRoom, gridSize);
            renderRoomBackground(gc, room, room.equals(currentRoom), isLocked);
        }

        // 9. 渲染所有房间内的简单实体（颜色由房间状态决定）
        for (GameRoom room : allRooms.values()) {
            boolean isLocked = isRoomLocked(room, lockRoom, gridSize);
            boolean isCompleted = completedRooms != null && completedRooms.contains(room.getRoomId());
            renderRoomEntity(gc, room, isLocked, isCompleted);
        }

        // 10. 渲染Boss房间顶层特效（三角形感叹号 + 水波纹，在实体之上）
        for (GameRoom room : allRooms.values()) {
            boolean isLocked = isRoomLocked(room, lockRoom, gridSize);
            if (room.getType() == GameRoom.RoomType.BOSS && !isLocked) {
                renderBossWarningTriangle(gc, room);
                renderBossRippleEffect(gc, room);
            }
        }

        // 11. 恢复变换
        gc.restore();

        // 12. 渲染全局信息HUD（不受缩放影响）
        renderGlobalInfo(gc, allRooms, currentRoom, canvasWidth, canvasHeight);
    }

    /**
     * 渲染所有房间之间的连接线
     * 根据连通图绘制房间之间的走廊
     */
    private void renderAllConnections(GraphicsContext gc, Map<Integer, GameRoom> allRooms, int[][] dungeonMap) {
        gc.setStroke(CONNECTION_COLOR);//连接线路径与宽度
        gc.setLineWidth(CONNECTION_WIDTH);

        for (GameRoom room : allRooms.values()) {
            double centerX = room.getPixelX() + room.getWidth() / 2;
            double centerY = room.getPixelY() + room.getHeight() / 2;

            if (dungeonMap != null) {
                int gx = room.getGridX();//网格坐标
                int gy = room.getGridY();

                // 检查上方邻居：如果不在网格最上方(gx > 0) 且 上方格子有房间(dungeonMap[gx-1][gy] > 0)
                if (gx > 0 && dungeonMap[gx - 1][gy] > 0) {
                    GameRoom neighbor = findRoomByGrid(allRooms, gx - 1, gy);
                    if (neighbor != null) {
                        double nCenterX = neighbor.getPixelX() + neighbor.getWidth() / 2;
                        double nCenterY = neighbor.getPixelY() + neighbor.getHeight() / 2;
                        gc.strokeLine(centerX, centerY, nCenterX, nCenterY);
                    }
                }

                // 检查下方邻居
                if (gx < dungeonMap.length - 1 && dungeonMap[gx + 1][gy] > 0) {
                    GameRoom neighbor = findRoomByGrid(allRooms, gx + 1, gy);
                    if (neighbor != null) {
                        double nCenterX = neighbor.getPixelX() + neighbor.getWidth() / 2;
                        double nCenterY = neighbor.getPixelY() + neighbor.getHeight() / 2;
                        gc.strokeLine(centerX, centerY, nCenterX, nCenterY);
                    }
                }

                // 检查左方邻居
                if (gy > 0 && dungeonMap[gx][gy - 1] > 0) {
                    GameRoom neighbor = findRoomByGrid(allRooms, gx, gy - 1);
                    if (neighbor != null) {
                        double nCenterX = neighbor.getPixelX() + neighbor.getWidth() / 2;
                        double nCenterY = neighbor.getPixelY() + neighbor.getHeight() / 2;
                        gc.strokeLine(centerX, centerY, nCenterX, nCenterY);
                    }
                }

                // 检查右方邻居
                if (gy < dungeonMap[0].length - 1 && dungeonMap[gx][gy + 1] > 0) {
                    GameRoom neighbor = findRoomByGrid(allRooms, gx, gy + 1);
                    if (neighbor != null) {
                        double nCenterX = neighbor.getPixelX() + neighbor.getWidth() / 2;
                        double nCenterY = neighbor.getPixelY() + neighbor.getHeight() / 2;
                        gc.strokeLine(centerX, centerY, nCenterX, nCenterY);
                    }
                }
            }
        }
    }

    /**
     * 渲染房间背景（带当前房间高亮和锁定状态）
     * @param gc        图形上下文
     * @param room      要渲染的房间
     * @param isCurrent 是否为当前房间（高亮显示）
     * @param isLocked  是否为锁定房间
     */
    private void renderRoomBackground(GraphicsContext gc, GameRoom room, boolean isCurrent, boolean isLocked) {
        boolean isBossRoom = room.getType() == GameRoom.RoomType.BOSS;
        boolean isTreasureRoom = room.getType() == GameRoom.RoomType.TREASURE;

        // 绘制房间区域
        if (isLocked) {
            gc.setFill(Color.rgb(25, 25, 35));
        } else if (isBossRoom) {
            gc.setFill(Color.rgb(50, 25, 30));
        } else if (isTreasureRoom) {
            gc.setFill(Color.rgb(45, 40, 20));
        } else {
            gc.setFill(Color.rgb(40, 40, 50));
        }
        gc.fillRoundRect(
                room.getPixelX(), room.getPixelY(),
                room.getWidth(), room.getHeight(),
                10, 10);

        // 绘制房间边框
        if (isCurrent) {
            gc.setStroke(Color.rgb(255, 215, 0)); // 金色高亮
            gc.setLineWidth(4);
        } else if (isLocked) {
            gc.setStroke(Color.rgb(100, 50, 50));
            gc.setLineWidth(2);
        } else if (isBossRoom) {
            double pulse = 0.6 + 0.4 * Math.sin(animationTick * 0.05);
            gc.setStroke(Color.rgb(220, (int)(30 * pulse), (int)(30 * pulse)));
            gc.setLineWidth(3);
        } else if (isTreasureRoom) {
            gc.setStroke(Color.rgb(218, 165, 32));
            gc.setLineWidth(2);
        } else {
            gc.setStroke(room.getRoomColor());
            gc.setLineWidth(2);
        }
        gc.strokeRoundRect(
                room.getPixelX(), room.getPixelY(),
                room.getWidth(), room.getHeight(),
                10, 10);

        // 绘制房间ID标签
        String roomLabel = "R" + room.getRoomId();
        if (isLocked) {
            roomLabel += " [?]";
        } else if (isBossRoom) {
            roomLabel += " [BOSS]";
        } else if (isTreasureRoom) {
            roomLabel += " [TREASURE]";
        }
        Color labelColor;
        if (isCurrent) {
            labelColor = Color.rgb(255, 215, 0);
        } else if (isLocked) {
            labelColor = Color.rgb(150, 150, 150);
        } else if (isBossRoom) {
            labelColor = Color.rgb(255, 80, 80);
        } else if (isTreasureRoom) {
            labelColor = Color.rgb(255, 215, 0);
        } else {
            labelColor = Color.WHITE;
        }
        gc.setFill(labelColor);
        gc.setFont(Font.font("Arial", isCurrent ? 16 : 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(roomLabel,
                room.getPixelX() + room.getWidth() / 2,
                room.getPixelY() + 20);

        // 当前房间额外标记
        if (isCurrent) {
            gc.setFill(Color.rgb(255, 215, 0, 0.3));
            gc.fillRoundRect(
                    room.getPixelX(), room.getPixelY(),
                    room.getWidth(), room.getHeight(),
                    10, 10);

            gc.setFill(Color.rgb(255, 215, 0));
            gc.setFont(Font.font("Arial", 10));
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.fillText("[CURRENT]",
                    room.getPixelX() + room.getWidth() - 10,
                    room.getPixelY() + room.getHeight() - 10);
        }

        // 锁定房间暗色遮罩
        if (isLocked) {
            gc.setFill(Color.rgb(0, 0, 0, 0.4));
            gc.fillRoundRect(
                    room.getPixelX() + 5, room.getPixelY() + 5,
                    room.getWidth() - 10, room.getHeight() - 10,
                    8, 8);
        }
    }

    /**
     * 渲染房间内的简单实体（颜色由房间状态和类型决定）
     * 锁定=灰色, 通关=绿色, 战斗=橙色, 宝箱=金色, Boss=红色
     */
    private void renderRoomEntity(GraphicsContext gc, GameRoom room, boolean isLocked, boolean isCompleted) {
        // 确定实体颜色
        Color entityColor;
        if (isLocked) {
            entityColor = Color.rgb(120, 120, 120); // 灰色
        } else if (isCompleted) {
            entityColor = Color.rgb(50, 200, 80);   // 绿色（已通关）
        } else {
            // 未通关但已解锁，按房间类型着色
            switch (room.getType()) {
                case COMBAT:
                    entityColor = Color.rgb(230, 130, 30); // 橙色
                    break;
                case TREASURE:
                    entityColor = Color.rgb(255, 215, 0);  // 金色
                    break;
                case BOSS:
                    entityColor = Color.rgb(220, 30, 30);  // 红色
                    break;
                case SPAWN:
                    entityColor = Color.rgb(50, 200, 100); // 绿色
                    break;
                default:
                    entityColor = Color.rgb(150, 150, 150); // 灰色
                    break;
            }
        }

        // 绘制简单矩形实体（居中于房间）
        double entityW = 32;
        double entityH = 32;
        double ex = room.getPixelX() + room.getWidth() / 2 - entityW / 2;
        double ey = room.getPixelY() + room.getHeight() / 2 - entityH / 2 + 8;

        gc.setFill(entityColor);
        gc.fillRect(ex, ey, entityW, entityH);

        // 绘制边框
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRect(ex, ey, entityW, entityH);
    }

    /**
     * 渲染Boss房间红色警戒三角形感叹号
     */
    private void renderBossWarningTriangle(GraphicsContext gc, GameRoom room) {
        double cx = room.getPixelX() + room.getWidth() / 2;
        double cy = room.getPixelY() + room.getHeight() / 2 + 8;

        // 三角形尺寸
        double triSize = 22;
        double halfBase = triSize * 0.6;

        // 绘制三角形（顶点朝上）
        double topY = cy - triSize / 2;
        double bottomY = cy + triSize / 2;

        gc.beginPath();
        gc.moveTo(cx, topY);                    // 顶点
        gc.lineTo(cx - halfBase, bottomY);      // 左下
        gc.lineTo(cx + halfBase, bottomY);      // 右下
        gc.closePath();

        // // 三角形填充（半透明红色，带脉动）
        // double pulse = 0.5 + 0.5 * Math.sin(animationTick * 0.08);
        // gc.setFill(Color.rgb(220, 30, 30, 0.6 + 0.4 * pulse));
        // gc.fill();

        // // 三角形边框
        // gc.setStroke(Color.rgb(255, 60, 60));
        // gc.setLineWidth(2);
        // gc.stroke();

        // 感叹号
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("!", cx, bottomY - 3);
    }

    /**
     * 渲染Boss房间红色水波纹动画特效
     * 从房间边缘向外扩散的红色同心波纹
     */
    private void renderBossRippleEffect(GraphicsContext gc, GameRoom room) {
        double cx = room.getPixelX() + room.getWidth() / 2;
        double cy = room.getPixelY() + room.getHeight() / 2;

        // 3层波纹，相位错开
        int rippleCount = 3;
        double 波长 = 1.2;
        double maxRadius = Math.max(room.getWidth(), room.getHeight()) * 波长;

        for (int i = 0; i < rippleCount; i++) {
            // 每层波纹的相位偏移
            double 波速 =   0.01;//系数越大速度越快
            // 原理：animationTick 每帧增加1，乘以系数后得到相位增量。系数越小，相位增长越慢，波纹扩散速度越慢。
            double phase = (animationTick * 波速 + i * (1.0 / rippleCount)) % 1.0;
            double radius = phase * maxRadius;

            // 透明度随扩散递减
            double alpha = (1.0 - phase) * 0.5;
            if (alpha <= 0.02) continue;

            gc.setStroke(Color.rgb(220, 30, 30, alpha));
            gc.setLineWidth(2.5 - phase * 1.5);
            gc.strokeOval(
                    cx - radius, cy - radius,
                    radius * 2, radius * 2);
        }
    }

    /**
     * 渲染实体列表
     */
    private void renderEntities(GraphicsContext gc, List<Entity> entities) {
        for (Entity entity : entities) {
            if (entity.isActive() && !entity.isMarkedForRemoval()) {
                entity.render(gc);
            }
        }
    }

    /**
     * 检查房间是否被锁定
     */
    private boolean isRoomLocked(GameRoom room, int[][] lockRoom, int gridSize) {
        if (lockRoom == null || gridSize <= 0) {
            return false;
        }
        int gx = room.getGridX();
        int gy = room.getGridY();
        if (gx >= 0 && gx < gridSize && gy >= 0 && gy < gridSize) {
            return lockRoom[gx][gy] == 1;
        }
        return false;
    }

    /**
     * 通过网格坐标查找房间
     */
    private GameRoom findRoomByGrid(Map<Integer, GameRoom> rooms, int gridX, int gridY) {
        for (GameRoom room : rooms.values()) {
            if (room.getGridX() == gridX && room.getGridY() == gridY) {
                return room;
            }
        }
        return null;
    }

    /**
     * 渲染全局信息HUD（不受缩放影响）
     */
    private void renderGlobalInfo(GraphicsContext gc, Map<Integer, GameRoom> allRooms,
                                  GameRoom currentRoom, double canvasWidth, double canvasHeight) {
        double infoX = 10;
        double infoY = 10;

        gc.setFill(Color.rgb(30, 30, 40, 0.9));
        gc.fillRoundRect(infoX, infoY, 220, 150, 10, 10);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 14));
        gc.setTextAlign(TextAlignment.LEFT);

        int totalEntities = 0;
        for (GameRoom room : allRooms.values()) {
            totalEntities += room.getEntities().size();
        }

        gc.fillText("=== 地牢全景 ===", infoX + 10, infoY + 25);
        gc.fillText("房间总数: " + allRooms.size(), infoX + 10, infoY + 50);
        gc.fillText("实体总数: " + totalEntities, infoX + 10, infoY + 75);

        if (currentRoom != null) {
            gc.fillText("当前房间: R" + currentRoom.getRoomId(), infoX + 10, infoY + 100);
            gc.fillText("当前类型: " + currentRoom.getType(), infoX + 10, infoY + 125);
        }
    }
}