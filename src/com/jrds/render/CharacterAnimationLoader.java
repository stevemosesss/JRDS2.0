package com.jrds.render;

import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

/**
 * 角色动画加载器
 * 管理战士、刺客等角色的多帧动画
 * 行走状态: warrior/01.png ~ 06.png 循环播放
 * 待机状态: warrior/warrior_stand_1.png
 */
public class CharacterAnimationLoader {

    // 动画类型枚举
    public enum AnimationState {
        IDLE,    // 待机
        WALK     // 行走
    }

    // 行走方向枚举
    public enum Facing {
        LEFT, RIGHT
    }

    // 角色类型
    public enum Character {
        WARRIOR, ASSASSIN
    }

    // 战士行走帧（01~06循环）
    private static final String WARRIOR_WALK_PATH = "file:images/warrior/";
    private static final int WARRIOR_WALK_FRAME_COUNT = 6;
    private static final String WARRIOR_STAND_FILE = "warrior_stand_1.png";

    // 动画帧缓存 [角色][方向][状态][帧索引] -> Image
    private Map<Character, Map<Facing, Map<AnimationState, Image[]>>> animationCache;

    // 帧间隔（秒）- 控制动画速度
    private static final double FRAME_INTERVAL = 0.1; // 每0.1秒切换一帧

    // 当前播放状态
    private AnimationState currentState = AnimationState.IDLE;
    private Facing currentFacing = Facing.RIGHT;
    private int currentFrame = 0;
    private double frameTimer = 0;

    public CharacterAnimationLoader() {
        animationCache = new HashMap<>();
        loadAllAnimations();
    }

    /**
     * 加载所有角色的所有动画
     */
    private void loadAllAnimations() {
        // 加载战士动画
        loadCharacterAnimation(Character.WARRIOR, WARRIOR_WALK_PATH, WARRIOR_WALK_FRAME_COUNT, WARRIOR_STAND_FILE);
    }

    /**
     * 加载指定角色的动画
     */
    private void loadCharacterAnimation(Character character, String pathPrefix, int walkFrameCount, String standFile) {
        Map<Facing, Map<AnimationState, Image[]>> facingMap = new HashMap<>();

        for (Facing facing : Facing.values()) {
            Map<AnimationState, Image[]> stateMap = new HashMap<>();

            // 加载行走动画
            Image[] walkFrames = new Image[walkFrameCount];
            for (int i = 0; i < walkFrameCount; i++) {
                String frameNum = String.format("%02d", i + 1); // 01, 02, ..., 06
                String fullPath = pathPrefix + frameNum + ".png";
                try {
                    walkFrames[i] = new Image(fullPath);
                    System.out.println("[AnimLoader] " + character + " " + facing + " WALK frame " + frameNum + " 加载成功");
                } catch (Exception e) {
                    System.err.println("[AnimLoader] " + character + " " + facing + " WALK frame " + frameNum + " 加载失败: " + fullPath);
                }
            }
            stateMap.put(AnimationState.WALK, walkFrames);

            // 加载待机动画（使用单帧）
            Image[] idleFrames = new Image[1];
            try {
                idleFrames[0] = new Image(pathPrefix + standFile);
                System.out.println("[AnimLoader] " + character + " " + facing + " IDLE 加载成功");
            } catch (Exception e) {
                System.err.println("[AnimLoader] " + character + " " + facing + " IDLE 加载失败");
            }
            stateMap.put(AnimationState.IDLE, idleFrames);

            facingMap.put(facing, stateMap);
        }

        animationCache.put(character, facingMap);
    }

    /**
     * 更新动画帧（每帧调用）
     * @param deltaTime 帧间隔时间（秒）
     * @param character 角色类型
     * @param isMoving 是否在移动
     * @param dx X方向移动距离（正数=右，负数=左）
     */
    public void update(double deltaTime, Character character, boolean isMoving, double dx) {
        // 根据移动方向更新朝向
        if (isMoving && dx != 0) {
            currentFacing = (dx > 0) ? Facing.RIGHT : Facing.LEFT;
        }

        // 更新动画状态
        AnimationState newState = isMoving ? AnimationState.WALK : AnimationState.IDLE;
        if (newState != currentState) {
            currentState = newState;
            currentFrame = 0;
            frameTimer = 0;
        }

        // 帧计时
        frameTimer += deltaTime;
        if (frameTimer >= FRAME_INTERVAL) {
            frameTimer = 0;
            Image[] frames = getFrames(character, currentFacing, currentState);
            if (frames != null && frames.length > 0) {
                currentFrame = (currentFrame + 1) % frames.length;
            }
        }
    }

    /**
     * 获取当前应该显示的帧
     */
    public Image getCurrentFrame(Character character) {
        Image[] frames = getFrames(character, currentFacing, currentState);
        if (frames != null && frames.length > 0 && currentFrame < frames.length) {
            return frames[currentFrame];
        }
        return null;
    }

    /**
     * 获取指定角色、方向、状态的动画帧数组
     */
    private Image[] getFrames(Character character, Facing facing, AnimationState state) {
        Map<Facing, Map<AnimationState, Image[]>> charMap = animationCache.get(character);
        if (charMap == null) return null;

        Map<AnimationState, Image[]> stateMap = charMap.get(facing);
        if (stateMap == null) return null;

        return stateMap.get(state);
    }

    /**
     * 获取当前朝向
     */
    public Facing getCurrentFacing() {
        return currentFacing;
    }

    /**
     * 获取当前动画状态
     */
    public AnimationState getCurrentState() {
        return currentState;
    }

    /**
     * 重置动画到第一帧
     */
    public void reset() {
        currentFrame = 0;
        frameTimer = 0;
    }
}
