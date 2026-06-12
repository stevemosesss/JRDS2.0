/**
 * 行为组件接口 - 所有可插拔行为的统一契约
 * 实现了“组合优于继承”的设计模式
 */
public interface IBehavior {
    
    /**
     * 获取行为组件名称
     */
    String getName();
    
    /**
     * 挂载到实体时调用
     */
    void onAttach(Entity owner);
    
    /**
     * 从实体卸载时调用
     */
    void onDetach();
    
    /**
     * 每帧更新逻辑
     * @param deltaTime 帧时间差（秒）
     */
    void update1(double deltaTime);
    
    void update2(double deltaTime);
    
    /**
     * 渲染组件相关内容（可选）
     */
    void render(javafx.scene.canvas.GraphicsContext gc);
    
    /**
     * 检查组件是否活跃
     */
    boolean isActive();
    
    /**
     * 设置组件活跃状态
     */
    void setActive(boolean active);
}