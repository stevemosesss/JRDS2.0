

import javafx.scene.paint.Color;


/**
 * 战斗房间 - 测试GameRoom具体实现
 * 颜色为红色，包含一个占位实体
 */
public class CombatRoom extends GameRoom {
    
    public CombatRoom(int roomId, int gridX, int gridY) {
        super(roomId, RoomType.COMBAT, gridX, gridY);
    }
    
    @Override
    public void initialize() {
        System.out.println("战斗房间 " + roomId + " 初始化完成");
    }
    
    @Override
    public Color getRoomColor() {
        return Color.rgb(150, 50, 50); // 红色
    }
}