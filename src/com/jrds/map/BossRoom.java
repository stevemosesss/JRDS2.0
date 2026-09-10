package com.jrds.map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * Boss房间 - 带有红色警戒标识和波次怪物配置
 * 解锁后渲染红色三角形感叹号和水波纹特效
 * 怪物波次: 6, 8, 10
 */
public class BossRoom extends GameRoom {

    // Boss房间怪物波次配置
    // private static final int[] BOSS_WAVES = {6, 8, 10};

    public BossRoom(int roomId, int gridX, int gridY) {
        super(roomId, RoomType.BOSS, gridX, gridY);
    }

    @Override
    public void initialize() {
        // Boss房间中央添加红色占位实体
        // Entity bossPlaceholder = new SimpleEntity(
        //     pixelX + width / 2 - 20,
        //     pixelY + height / 2 - 20,
        //     40, 40,
        //     Color.rgb(200, 30, 30)
        // );
        // addEntity(bossPlaceholder);

        System.out.println("Boss房间 " + roomId + " 初始化完成");
    }

    @Override
    public Color getRoomColor() {
        return Color.rgb(180, 30, 180); // 紫色（Boss专属）
    }
}

//     /**  游戏场景设计暂不考虑
//      * 获取Boss波次配置
//      */
//     public int[] getBossWaves() {
//         return BOSS_WAVES;
//     }

//     /**
//      * 获取波次描述字符串
//      */
//     public String getWaveDescription() {
//         StringBuilder sb = new StringBuilder();
//         for (int i = 0; i < BOSS_WAVES.length; i++) {
//             if (i > 0) sb.append(" -> ");
//             sb.append("第").append(i + 1).append("波:").append(BOSS_WAVES[i]).append("只");
//         }
//         return sb.toString();
//     }
// }
