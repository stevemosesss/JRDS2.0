// package com.jrds.view;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.net.URI;

public class Menu extends Application {

    // 字体风格：等线黑体加粗
    private static final String FONT_FAMILY = "Microsoft YaHei";

    // 菜单选项数组
    private String[] menuOptions = { "单人模式", "双人模式", "设置", "退出游戏" };

    // 当前选中的菜单索引
    private int selectedIndex = 0;

    // 画布尺寸
    private static final int CANVAS_WIDTH = 1200;
    private static final int CANVAS_HEIGHT = 900;

    // 菜单项的基本Y坐标起始位置
    private static final int MENU_START_Y = 320;
    private static final int MENU_ITEM_HEIGHT = 80; // 增大按钮间距

    // 标题图片（透明背景PNG）
    private Image titleImage = null;
    private static final String TITLE_IMAGE_PATH = "file:images/UI/Main.png";
    private static final double TITLE_IMAGE_WIDTH = 600;
    private static final double TITLE_IMAGE_HEIGHT = 150;

    // 按钮图片（ESC暂停菜单 + 主菜单共用）
    private Image buttonImage = null;
    private Image buttonHighlightedImage = null;
    private static final String BUTTON_IMAGE_PATH = "file:images/Button/button.png";
    private static final String BUTTON_HIGHLIGHTED_PATH = "file:images/Button/button_highlighted.png";
    private static final double BUTTON_WIDTH = 320; // 增大按钮宽度
    private static final double BUTTON_HEIGHT = 70; // 增大按钮高度

    // 方形功能按钮（左下角社交链接）
    private Image squareButtonImage = null;
    private Image squareButtonHighlightedImage = null;
    private static final String SQUARE_BUTTON_PATH = "file:images/UI/Button_Square.png";
    private static final String SQUARE_BUTTON_HIGHLIGHTED_PATH = "file:images/UI/Button_Square_Highlighted.png";
    private static final double SOCIAL_BUTTON_SIZE = 60;
    private static final double SOCIAL_BUTTON_SPACING = 10;

    // 功能图标
    private Image iconGithub = null;
    private Image iconBilibili = null;
    private Image iconLink = null;
    private static final String ICON_GITHUB_PATH = "file:images/UI/Icon_Github.png";
    private static final String ICON_BILIBILI_PATH = "file:images/UI/bilibilw.png";
    private static final String ICON_LINK_PATH = "file:images/UI/Icon_Link.png";
    private static final double ICON_SIZE = 36; // 图标缩放尺寸

    // 模态框状态
    private boolean showModalDialog = false;
    private static final double MODAL_BOX_WIDTH = 600;
    private static final double MODAL_BOX_HEIGHT = 400;
    private static final double CLOSE_BTN_SIZE = 24;

    // 设置面板状态
    private boolean showSettingsPanel = false;
    private int volumeIndex = 2; // 音量档位索引 (0-5: 0,20,40,60,80,100)
    private int particleIndex = 1; // 粒子特效档位索引 (0-2)
    private static final String[] VOLUME_OPTIONS = { "0%", "20%", "40%", "60%", "80%", "100%" };
    private static final String[] PARTICLE_OPTIONS = {
            "安全的量", "不会卡顿的量", "绝对不会造成卡顿的量"
    };

    // 背景图片
    private Image backgroundImage = null;
    private static final String BACKGROUND_PATH = "file:images/UI/background.png";

    // 大按钮图片（全局按钮样式）
    private Image bigButtonImage = null;
    private Image bigButtonHighlightedImage = null;
    private static final String BIG_BUTTON_PATH = "file:images/Button/bigbutton.png";
    private static final String BIG_BUTTON_HIGHLIGHTED_PATH = "file:images/Button/bigbuttonhighlight.png";
    private static final double BIG_BUTTON_WIDTH = 320;
    private static final double BIG_BUTTON_HEIGHT = 70;

    // 鼠标位置
    private double mouseX = -1;
    private double mouseY = -1;

    // 静态单例：保存场景和实例，供外部切换使用
    private static Scene mainMenuScene = null;
    private static Menu mainMenuInstance = null;
    private static Canvas menuCanvas = null; // 保存Canvas引用，用于重新获取焦点

    // 游戏窗口引用
    private Stage primaryStage;

    /**
     * 获取主菜单Scene（供外部场景切换使用）
     * 首次调用时构建场景，后续复用
     */
    public static Scene getMainMenuScene(Stage stage) {
        if (mainMenuScene == null || mainMenuInstance == null) {
            mainMenuInstance = new Menu();
            mainMenuInstance.primaryStage = stage;
            mainMenuInstance.buildScene();
        } else {
            mainMenuInstance.primaryStage = stage;
            // 重置菜单状态，避免残留高亮
            mainMenuInstance.selectedIndex = 0;
            mainMenuInstance.mouseX = -1;
            mainMenuInstance.mouseY = -1;
            // 场景已存在，重新请求焦点
            if (menuCanvas != null) {
                menuCanvas.requestFocus();
            }
        }
        return mainMenuScene;
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("ROGUELIKE DUNGEON SHOOTER");
        primaryStage.setResizable(false);
        buildScene();
        primaryStage.setScene(mainMenuScene);
        primaryStage.show();
    }

    /**
     * 构建主菜单场景（从start中提取，供外部复用）
     */
    private void buildScene() {
        // 创建画布
        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        menuCanvas = canvas; // 保存引用，供getMainMenuScene重新获取焦点
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // 加载标题图片
        try {
            titleImage = new Image(TITLE_IMAGE_PATH);
            System.out.println("[Menu] 标题图片加载成功: " + TITLE_IMAGE_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 标题图片加载失败: " + TITLE_IMAGE_PATH);
            e.printStackTrace();
        }

        // 加载按钮图片
        try {
            buttonImage = new Image(BUTTON_IMAGE_PATH);
            System.out.println("[Menu] 按钮图片加载成功: " + BUTTON_IMAGE_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 按钮图片加载失败: " + BUTTON_IMAGE_PATH);
            buttonImage = null;
        }

        try {
            buttonHighlightedImage = new Image(BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[Menu] 按钮高亮图片加载成功: " + BUTTON_HIGHLIGHTED_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 按钮高亮图片加载失败: " + BUTTON_HIGHLIGHTED_PATH);
            buttonHighlightedImage = null;
        }

        // 加载方形功能按钮
        try {
            squareButtonImage = new Image(SQUARE_BUTTON_PATH);
            System.out.println("[Menu] 方形按钮图片加载成功: " + SQUARE_BUTTON_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 方形按钮图片加载失败: " + SQUARE_BUTTON_PATH);
            squareButtonImage = null;
        }

        try {
            squareButtonHighlightedImage = new Image(SQUARE_BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[Menu] 方形按钮高亮图片加载成功: " + SQUARE_BUTTON_HIGHLIGHTED_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 方形按钮高亮图片加载失败: " + SQUARE_BUTTON_HIGHLIGHTED_PATH);
            squareButtonHighlightedImage = null;
        }

        // 加载社交图标
        try {
            iconGithub = new Image(ICON_GITHUB_PATH);
            System.out.println("[Menu] Github图标加载成功");
        } catch (Exception e) {
            System.err.println("[Menu] Github图标加载失败");
        }

        try {
            iconBilibili = new Image(ICON_BILIBILI_PATH);
            System.out.println("[Menu] B站图标加载成功");
        } catch (Exception e) {
            System.err.println("[Menu] B站图标加载失败");
        }

        try {
            iconLink = new Image(ICON_LINK_PATH);
            System.out.println("[Menu] Link图标加载成功");
        } catch (Exception e) {
            System.err.println("[Menu] Link图标加载失败");
        }

        // 加载背景图片
        try {
            backgroundImage = new Image(BACKGROUND_PATH);
            System.out.println("[Menu] 背景图片加载成功: " + BACKGROUND_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 背景图片加载失败: " + BACKGROUND_PATH);
            backgroundImage = null;
        }

        // 加载大按钮图片（全局按钮样式）
        try {
            bigButtonImage = new Image(BIG_BUTTON_PATH);
            System.out.println("[Menu] 大按钮图片加载成功: " + BIG_BUTTON_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 大按钮图片加载失败: " + BIG_BUTTON_PATH);
            bigButtonImage = null;
        }

        try {
            bigButtonHighlightedImage = new Image(BIG_BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[Menu] 大按钮高亮图片加载成功: " + BIG_BUTTON_HIGHLIGHTED_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] 大按钮高亮图片加载失败: " + BIG_BUTTON_HIGHLIGHTED_PATH);
            bigButtonHighlightedImage = null;
        }

        // 动画时间
        final long[] lastTime = { System.nanoTime() };

        // 使用AnimationTimer实现标题图片脉动动画
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double deltaTime = (now - lastTime[0]) / 1_000_000_000.0;
                lastTime[0] = now;

                // 绘制菜单（包含动画效果）
                drawMenu(gc, deltaTime);
            }
        };
        timer.start();

        // 设置鼠标移动事件处理（用于悬停检测）
        canvas.setOnMouseMoved((MouseEvent e) -> {
            mouseX = e.getX();
            mouseY = e.getY();
            // 检测是否悬停在某个菜单项上
            int hoveredIndex = getHoveredMenuIndex(mouseX, mouseY);
            if (hoveredIndex != selectedIndex) {
                selectedIndex = hoveredIndex;
            }
        });

        // 设置鼠标点击事件处理
        canvas.setOnMouseClicked((MouseEvent e) -> {
            // 优先检测模态框关闭按钮
            if (showModalDialog) {
                if (isClickOnModalClose(e.getX(), e.getY())) {
                    showModalDialog = false;
                }
                return;
            }

            // 检测设置面板交互
            if (showSettingsPanel) {
                handleSettingsPanelClick(e.getX(), e.getY());
                return;
            }

            // 检测社交按钮点击
            int socialIndex = getHoveredSocialButtonIndex(e.getX(), e.getY());
            if (socialIndex >= 0) {
                handleSocialButtonClick(socialIndex);
                return;
            }

            int clickedIndex = getHoveredMenuIndex(e.getX(), e.getY());
            if (clickedIndex >= 0) {
                timer.stop();
                handleMenuSelection(clickedIndex);
                timer.start();
            }
        });

        // 设置键盘事件处理
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(event -> {
            KeyCode keyCode = event.getCode();

            // ESC 关闭模态框
            if (keyCode == KeyCode.ESCAPE && showModalDialog) {
                showModalDialog = false;
                return;
            }

            // ESC 关闭设置面板
            if (keyCode == KeyCode.ESCAPE && showSettingsPanel) {
                showSettingsPanel = false;
                return;
            }

            switch (keyCode) {
                case UP:
                    selectedIndex = (selectedIndex - 1 + menuOptions.length) % menuOptions.length;
                    break;
                case DOWN:
                    selectedIndex = (selectedIndex + 1) % menuOptions.length;
                    break;
                case ENTER:
                    timer.stop();
                    handleMenuSelection(selectedIndex);
                    break;
                default:
                    break;
            }
        });

        // 布局设置
        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: black;");

        mainMenuScene = new Scene(root, CANVAS_WIDTH, CANVAS_HEIGHT);

        // 确保画布获得焦点以接收键盘事件
        canvas.requestFocus();
    }

    // 动画时间累积
    private double animationTime = 0;

    /**
     * 绘制菜单界面
     * 
     * @param gc        图形上下文
     * @param deltaTime 帧时间差（秒）
     */
    private void drawMenu(GraphicsContext gc, double deltaTime) {
        // 累积动画时间
        animationTime += deltaTime;

        // 清空画布
        gc.clearRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // 绘制背景图片（铺满全屏）
        if (backgroundImage != null && !backgroundImage.isError()) {
            gc.drawImage(backgroundImage, 0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        } else {
            gc.setFill(Color.rgb(20, 20, 30));
            gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        }

        // 绘制蛛网氛围装饰（标题上方）
        drawSpiderWeb(gc, CANVAS_WIDTH / 2, 0, 200);

        // 绘制装饰边框（暗紫色）
        gc.setStroke(Color.rgb(100, 60, 140));
        gc.setLineWidth(2);
        gc.strokeRect(20, 20, CANVAS_WIDTH - 40, CANVAS_HEIGHT - 40);

        // 四角符文装饰线条（增强神秘感）
        drawRuneCorners(gc);

        // 绘制标题图片（带缩放脉动动画）
        drawTitleImage(gc);

        // 绘制副标题
        gc.setFill(Color.rgb(150, 150, 150));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 18));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("JavaFX 肉鸽地牢射击游戏", CANVAS_WIDTH / 2, 180);

        // 绘制版本信息
        gc.setFill(Color.rgb(100, 100, 100));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 12));
        gc.fillText("v1.0.0", CANVAS_WIDTH - 80, CANVAS_HEIGHT - 30);

        // ====== 蛛网氛围装饰（菜单区域） ======
        // 单人模式右侧250px处：大蛛网(360度, ring=6, r=150)
        double singlePlayerCenterX = CANVAS_WIDTH / 2;
        double spWebX = singlePlayerCenterX + BUTTON_WIDTH / 2 + 250;
        double spWebY = MENU_START_Y + MENU_ITEM_HEIGHT / 2; // 单人按钮中心高度
        drawFullSpiderWeb(gc, spWebX, spWebY, 150, 6);

        // 退出游戏按钮左下方：两个蛛网(ring=5)
        double exitBtnY = MENU_START_Y + 3 * MENU_ITEM_HEIGHT;
        double exitWebY = exitBtnY + 150;
        // 左侧300px：较大蛛网
        drawFullSpiderWeb(gc, CANVAS_WIDTH / 2 - BUTTON_WIDTH / 2 - 300,
                exitWebY, 110, 6);
        // 左侧200px：较小蛛网（略旋转效果通过偏移实现）
        drawFullSpiderWeb(gc, CANVAS_WIDTH / 2 - BUTTON_WIDTH / 2 - 200,
                exitWebY + 60, 75, 5);

        // 绘制菜单选项
        for (int i = 0; i < menuOptions.length; i++) {
            double y = MENU_START_Y + i * MENU_ITEM_HEIGHT;
            boolean isHovered = (i == selectedIndex);
            drawMenuItem(gc, CANVAS_WIDTH / 2, y, menuOptions[i], isHovered);
        }

        // 绘制底部提示
        gc.setFill(Color.rgb(150, 150, 150));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("使用 ↑↓ 选择，按 ENTER 确认", CANVAS_WIDTH / 2, CANVAS_HEIGHT - 50);

        // 绘制左下角社交功能按钮
        drawSocialButtons(gc);

        // 如果模态框激活，绘制模态框（最上层）
        if (showModalDialog) {
            drawModalDialog(gc);
        }

        // 如果设置面板激活，绘制设置面板（最上层）
        if (showSettingsPanel) {
            drawSettingsPanel(gc);
        }

        // 绘制装饰性线条（暗紫色）
        gc.setStroke(Color.rgb(100, 60, 140, 0.4));
        gc.setLineWidth(1);
        gc.strokeLine(CANVAS_WIDTH / 2 - 200, MENU_START_Y - 40,
                CANVAS_WIDTH / 2 + 200, MENU_START_Y - 40);
    }

    /**
     * 绘制标题图片（带缩放脉动动画）
     */
    private void drawTitleImage(GraphicsContext gc) {
        if (titleImage != null && !titleImage.isError()) {
            double centerX = CANVAS_WIDTH / 2;
            double baseY = 70;

            // 脉动动画：缩放比例在0.95-1.03之间
            double pulseScale = 1.0 + 0.03 * Math.sin(animationTime * 3.0);

            // 计算缩放后的尺寸
            double scaledWidth = TITLE_IMAGE_WIDTH * pulseScale;
            double scaledHeight = TITLE_IMAGE_HEIGHT * pulseScale;

            // 计算绘制起点（左上角）
            double drawX = centerX - scaledWidth / 2;
            double drawY = baseY - scaledHeight / 2;

            // 保存当前状态
            gc.save();

            // 绘制图片（使用preserveRatio保持宽高比）
            gc.drawImage(titleImage, drawX, drawY, scaledWidth, scaledHeight);

            gc.restore();
        } else {
            // 图片加载失败时使用文字回退
            gc.setFill(Color.rgb(200, 180, 100));
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 42));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("ROGUELIKE DUNGEON SHOOTER", CANVAS_WIDTH / 2, 120);
        }
    }

    /**
     * 绘制菜单项（按钮图片 + 文字）
     */
    private void drawMenuItem(GraphicsContext gc, double centerX, double y, String text, boolean isHovered) {
        double buttonX = centerX - BUTTON_WIDTH / 2;
        double buttonY = y - BUTTON_HEIGHT / 2;

        // 根据是否悬停选择按钮图片
        Image buttonImg = (isHovered && buttonHighlightedImage != null) ? buttonHighlightedImage : buttonImage;

        if (buttonImg != null && !buttonImg.isError()) {
            // 绘制按钮图片
            gc.drawImage(buttonImg, buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        } else {
            // 回退：绘制纯色按钮背景
            if (isHovered) {
                gc.setFill(Color.rgb(60, 80, 120, 0.8));
                gc.fillRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 10, 10);
                gc.setStroke(Color.rgb(100, 150, 200));
                gc.setLineWidth(2);
                gc.strokeRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 10, 10);
            } else {
                gc.setFill(Color.rgb(40, 40, 60, 0.8));
                gc.fillRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 10, 10);
                gc.setStroke(Color.rgb(80, 80, 100));
                gc.setLineWidth(2);
                gc.strokeRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 10, 10);
            }
        }

        // 绘制文字（始终在按钮上层）
        if (isHovered) {
            gc.setFill(Color.rgb(255, 220, 100)); // 高亮金色
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 22));
        } else {
            gc.setFill(Color.rgb(220, 220, 240)); // 普通白色
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 20));
        }
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, centerX, y + 7);
    }

    /**
     * 获取鼠标悬停所在的菜单项索引
     */
    private int getHoveredMenuIndex(double mouseX, double mouseY) {
        for (int i = 0; i < menuOptions.length; i++) {
            double y = MENU_START_Y + i * MENU_ITEM_HEIGHT;
            double buttonX = CANVAS_WIDTH / 2.0 - BUTTON_WIDTH / 2;
            double buttonY = y - BUTTON_HEIGHT / 2;

            if (mouseX >= buttonX && mouseX <= buttonX + BUTTON_WIDTH &&
                    mouseY >= buttonY && mouseY <= buttonY + BUTTON_HEIGHT) {
                return i;
            }
        }
        return -1; // 未悬停在任何菜单项上
    }

    /**
     * 处理菜单选择
     */
    private void handleMenuSelection(int index) {
        String selectedOption = menuOptions[index];
        System.out.println("已选择: " + selectedOption);

        switch (index) {
            case 0:
                System.out.println("启动单人模式...");
                CharacterSelectionScene(1);
                break;
            case 1:
                System.out.println("启动双人模式...");
                CharacterSelectionScene(2);
                break;
            case 2:
                System.out.println("打开设置界面...");
                showSettingsPanel = true;
                // timer.start(); // 保持动画运行以渲染设置面板
                break;
            case 3:
                System.out.println("退出游戏...");
                primaryStage.close();
                break;
            default:
                break;
        }
    }

    private void CharacterSelectionScene(int PlayerCount) {
        CharacterSelectionScene CharacterSelectionScene = new CharacterSelectionScene(primaryStage, PlayerCount);
        CharacterSelectionScene.show();
    }

    /**
     * 绘制四角符文装饰线条（增强神秘感）
     * 每个角落绘制几何符文图案
     */
    private void drawRuneCorners(GraphicsContext gc) {
        double margin = 25;
        double runeLen = 70;
        double innerLen = 40;
        gc.setStroke(Color.rgb(130, 80, 180, 0.5));
        gc.setLineWidth(1.5);

        // 左上角
        double[][] corners = {
                { margin, margin }, // 左上
                { CANVAS_WIDTH - margin, margin }, // 右上
                { margin, CANVAS_HEIGHT - margin }, // 左下
                { CANVAS_WIDTH - margin, CANVAS_HEIGHT - margin } // 右下
        };

        for (int i = 0; i < 4; i++) {
            double cx = corners[i][0];
            double cy = corners[i][1];
            double dx = (i == 0 || i == 2) ? 1 : -1;
            double dy = (i < 2) ? 1 : -1;

            // 外层L形线
            gc.strokeLine(cx, cy + dy * runeLen, cx, cy);
            gc.strokeLine(cx, cy, cx + dx * runeLen, cy);

            // 内层短L形线（反向偏移）
            double off = 12;
            gc.setStroke(Color.rgb(160, 100, 200, 0.35));
            gc.setLineWidth(1);
            gc.strokeLine(cx + dx * off, cy + dy * (off + innerLen), cx + dx * off, cy + dy * off);
            gc.strokeLine(cx + dx * off, cy + dy * off, cx + dx * (off + innerLen), cy + dy * off);

            // 角落小圆点/符文点
            gc.setFill(Color.rgb(150, 90, 190, 0.4));
            gc.fillOval(cx + dx * 3, cy + dy * 3, 6, 6);

            // 恢复颜色
            gc.setStroke(Color.rgb(130, 80, 180, 0.5));
            gc.setLineWidth(1.5);
        }
    }

    /**
     * 绘制蛛网氛围装饰
     */
    private void drawSpiderWeb(GraphicsContext gc, double cx, double cy, double radius) {
        int spokes = 18;
        int rings = 6;

        gc.setStroke(Color.rgb(140, 100, 170, 0.3));
        gc.setLineWidth(2);

        // 放射状丝线（从中心向下扇形展开）
        for (int i = 0; i < spokes; i++) {
            double angle = Math.PI * (0.15 + 0.7 * i / (spokes - 1));
            double endX = cx + radius * Math.cos(angle);
            double endY = cy + radius * Math.sin(angle);
            gc.strokeLine(cx, cy, endX, endY);
        }

        // 同心环（带微小偏移模拟自然蛛网）
        for (int r = 1; r <= rings; r++) {
            double ringRadius = radius * r / rings;
            gc.beginPath();
            for (int i = 0; i <= spokes; i++) {
                double angle = Math.PI * (0.15 + 0.7 * i / (spokes - 1));
                double wobble = (i % 2 == 0) ? 3 : -3;
                double px = cx + (ringRadius + wobble) * Math.cos(angle);
                double py = cy + (ringRadius + wobble) * Math.sin(angle);
                if (i == 0) {
                    gc.moveTo(px, py);
                } else {
                    gc.lineTo(px, py);
                }
            }
            gc.stroke();
        }

        // 小蜘蛛装饰
        drawSpider(gc, cx + 15, cy + radius * 0.25);
    }

    /**
     * 绘制360度圆形蛛网（可配置环数，不画蜘蛛）
     * 
     * @param cx     中心X
     * @param cy     中心Y
     * @param radius 半径
     * @param rings  同心环数
     */
    private void drawFullSpiderWeb(GraphicsContext gc, double cx, double cy, double radius, int rings) {
        int spokes = 18;

        gc.setStroke(Color.rgb(140, 100, 170, 0.3));
        gc.setLineWidth(2);

        // 放射状丝线（0~360度）
        for (int i = 0; i < spokes; i++) {
            double angle = 2 * Math.PI * i / spokes;
            double endX = cx + radius * Math.cos(angle);
            double endY = cy + radius * Math.sin(angle);
            gc.strokeLine(cx, cy, endX, endY);
        }

        // 同心环（带微小偏移模拟自然感）
        for (int r = 1; r <= rings; r++) { // rings: 环的数量
            double ringRadius = radius * r / rings; // radius: 最大半径
            gc.beginPath();
            for (int i = 0; i <= spokes; i++) { // spokes: 辐条/分段数量
                double angle = 2 * Math.PI * i / spokes; // 当前角度
                double wobble = (i % 5 == 0) ? 5 : -5; // wobble: 当前偏移量
                double px = cx + (ringRadius + wobble) * Math.cos(angle); // 计算X坐标
                double py = cy + (ringRadius + wobble) * Math.sin(angle); // 计算Y坐标
                if (i == 0)
                    gc.moveTo(px, py);
                else
                    gc.lineTo(px, py);
            }
        }
        gc.closePath();
        gc.stroke();
    
    }

    /**
     * 绘制小蜘蛛
     */
    private void drawSpider(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.rgb(160, 120, 190, 0.25));

        // 身体
        gc.fillOval(x - 3, y - 4, 6, 8);
        // 头部
        gc.fillOval(x - 3, y - 4 - 5, 6, 5);

        // 腿（4对）
        gc.setStroke(Color.rgb(160, 120, 190, 0.2));
        gc.setLineWidth(2);
        for (int i = 0; i < 4; i++) {
            double legOffset = (i - 1.5) * 3;
            gc.strokeLine(x - 3, y + legOffset, x - 3 - 10, y + legOffset - 5);
            gc.strokeLine(x + 3, y + legOffset, x + 3 + 10, y + legOffset - 5);
        }
    }

    /**
     * 绘制左下角社交功能按钮（Github / B站 / 官网链接）
     */
    private void drawSocialButtons(GraphicsContext gc) {
        double startX = 20;
        double startY = CANVAS_HEIGHT - SOCIAL_BUTTON_SIZE - 30;
        Image[] icons = { iconGithub, iconBilibili, iconLink };

        for (int i = 0; i < 3; i++) {
            double bx = startX + i * (SOCIAL_BUTTON_SIZE + SOCIAL_BUTTON_SPACING);
            boolean isHovered = (getHoveredSocialButtonIndex(mouseX, mouseY) == i);

            // 绘制方形按钮（悬停时高亮）
            Image btnImg = (isHovered && squareButtonHighlightedImage != null)
                    ? squareButtonHighlightedImage
                    : squareButtonImage;
            if (btnImg != null && !btnImg.isError()) {
                gc.drawImage(btnImg, bx, startY, SOCIAL_BUTTON_SIZE, SOCIAL_BUTTON_SIZE);
            } else {
                // 回退：纯色方形
                gc.setFill(isHovered ? Color.rgb(80, 100, 140) : Color.rgb(50, 50, 70));
                gc.fillRoundRect(bx, startY, SOCIAL_BUTTON_SIZE, SOCIAL_BUTTON_SIZE, 8, 8);
                gc.setStroke(isHovered ? Color.rgb(120, 160, 200) : Color.rgb(80, 80, 100));
                gc.setLineWidth(1.5);
                gc.strokeRoundRect(bx, startY, SOCIAL_BUTTON_SIZE, SOCIAL_BUTTON_SIZE, 8, 8);
            }

            // 绘制图标（居中缩放）
            Image icon = icons[i];
            if (icon != null && !icon.isError()) {
                double iconX = bx + (SOCIAL_BUTTON_SIZE - ICON_SIZE) / 2;
                double iconY = startY + (SOCIAL_BUTTON_SIZE - ICON_SIZE) / 2;
                gc.drawImage(icon, iconX, iconY, ICON_SIZE, ICON_SIZE);
            }
        }
    }

    /**
     * 绘制模态文本框（屏幕中央）
     */
    private void drawModalDialog(GraphicsContext gc) {
        // 半透明遮罩
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // 文本框背景
        double boxX = (CANVAS_WIDTH - MODAL_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - MODAL_BOX_HEIGHT) / 2;

        gc.setFill(Color.rgb(25, 28, 38));
        gc.fillRoundRect(boxX, boxY, MODAL_BOX_WIDTH, MODAL_BOX_HEIGHT, 15, 15);

        // 边框
        gc.setStroke(Color.rgb(80, 130, 180));
        gc.setLineWidth(2);
        gc.strokeRoundRect(boxX, boxY, MODAL_BOX_WIDTH, MODAL_BOX_HEIGHT, 15, 15);

        // 关闭按钮（右上角红叉）
        double closeX = boxX + MODAL_BOX_WIDTH - CLOSE_BTN_SIZE - 10;
        double closeY = boxY + 10;

        // 关闭按钮背景
        gc.setFill(Color.rgb(220, 60, 60));
        gc.fillOval(closeX, closeY, CLOSE_BTN_SIZE, CLOSE_BTN_SIZE);
        boolean closeHovered = isClickOnModalClose(mouseX, mouseY);
        if (closeHovered) {
            gc.setFill(Color.rgb(255, 90, 90));
            gc.fillOval(closeX, closeY, CLOSE_BTN_SIZE, CLOSE_BTN_SIZE);
        }
        // X 符号
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeLine(closeX + 6, closeY + 6, closeX + CLOSE_BTN_SIZE - 6, closeY + CLOSE_BTN_SIZE - 6);
        gc.strokeLine(closeX + CLOSE_BTN_SIZE - 6, closeY + 6, closeX + 6, closeY + CLOSE_BTN_SIZE - 6);

        // 标题
        gc.setFill(Color.rgb(100, 150, 200));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 24));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("提示", CANVAS_WIDTH / 2, boxY + 50);

        // 分隔线
        gc.setStroke(Color.rgb(60, 80, 110));
        gc.setLineWidth(1);
        gc.strokeLine(boxX + 40, boxY + 65, boxX + MODAL_BOX_WIDTH - 40, boxY + 65);

        // 内容文字
        gc.setFill(Color.rgb(210, 215, 225));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 22));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("官网功能暂未上线，敬请期待！", CANVAS_WIDTH / 2, boxY + MODAL_BOX_HEIGHT / 2);

        // 底部提示
        gc.setFill(Color.rgb(130, 135, 145));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 14));
        gc.fillText("按 ESC 或点击右上角 X 关闭", CANVAS_WIDTH / 2, boxY + MODAL_BOX_HEIGHT - 35);
    }

    /**
     * 获取鼠标悬停的社交按钮索引（0=Github, 1=B站, 2=Link）
     */
    private int getHoveredSocialButtonIndex(double mx, double my) {
        double startX = 20;
        double startY = CANVAS_HEIGHT - SOCIAL_BUTTON_SIZE - 30;

        for (int i = 0; i < 3; i++) {
            double bx = startX + i * (SOCIAL_BUTTON_SIZE + SOCIAL_BUTTON_SPACING);
            if (mx >= bx && mx <= bx + SOCIAL_BUTTON_SIZE &&
                    my >= startY && my <= startY + SOCIAL_BUTTON_SIZE) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 检测点击是否在模态框关闭按钮上
     */
    private boolean isClickOnModalClose(double mx, double my) {
        double boxX = (CANVAS_WIDTH - MODAL_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - MODAL_BOX_HEIGHT) / 2;
        double closeX = boxX + MODAL_BOX_WIDTH - CLOSE_BTN_SIZE - 10;
        double closeY = boxY + 10;

        return (mx >= closeX && mx <= closeX + CLOSE_BTN_SIZE &&
                my >= closeY && my <= closeY + CLOSE_BTN_SIZE);
    }

    /**
     * 处理社交按钮点击
     */
    private void handleSocialButtonClick(int index) {
        switch (index) {
            case 0: // Github
                openUrl("https://github.com/stevemosesss");
                break;
            case 1: // B站
                openUrl("https://space.bilibili.com/99769909");
                break;
            case 2: // 官网链接 -> 显示模态框
                showModalDialog = true;
                break;
        }
    }

    /**
     * 打开URL（跨平台）
     */
    private void openUrl(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            System.err.println("[Menu] 打开浏览器失败: " + url);
            try {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
            } catch (Exception e2) {
                System.err.println("[Menu] 回退打开也失败: " + url);
            }
        }
    }

    // ==================== 设置面板 ====================

    private static final double SETTINGS_BOX_WIDTH = 680;
    private static final double SETTINGS_BOX_HEIGHT = 420;
    private static final double SETTINGS_CLOSE_SIZE = 26;
    private static final double ARROW_BTN_W = 28;
    private static final double ARROW_BTN_H = 32;

    // 箭头按钮实时坐标（绘制与碰撞检测共用，确保一致）
    private double volArrowL_X, volArrowL_Y; // 音量左箭头
    private double volArrowR_X, volArrowR_Y; // 音量右箭头
    private double partArrowL_X, partArrowL_Y; // 粒子左箭头
    private double partArrowR_X, partArrowR_Y; // 粒子右箭头

    /**
     * 绘制设置面板（屏幕中央）
     * 布局：每行 [标签] [<] [>] ---------- [值文本(靠右)]
     */
    private void drawSettingsPanel(GraphicsContext gc) {
        // 半透明遮罩
        gc.setFill(Color.rgb(0, 0, 0, 0.72));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // 面板背景
        double boxX = (CANVAS_WIDTH - SETTINGS_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - SETTINGS_BOX_HEIGHT) / 2;

        gc.setFill(Color.rgb(22, 20, 35));
        gc.fillRoundRect(boxX, boxY, SETTINGS_BOX_WIDTH, SETTINGS_BOX_HEIGHT, 16, 16);

        // 边框（暗紫）
        gc.setStroke(Color.rgb(110, 65, 160));
        gc.setLineWidth(2);
        gc.strokeRoundRect(boxX, boxY, SETTINGS_BOX_WIDTH, SETTINGS_BOX_HEIGHT, 16, 16);

        // 内部边框装饰
        gc.setStroke(Color.rgb(90, 55, 140, 0.4));
        gc.setLineWidth(1);
        gc.strokeRoundRect(boxX + 8, boxY + 8, SETTINGS_BOX_WIDTH - 16, SETTINGS_BOX_HEIGHT - 16, 12, 12);

        // ====== 关闭按钮（右上角） ======
        double closeX = boxX + SETTINGS_BOX_WIDTH - SETTINGS_CLOSE_SIZE - 12;
        double closeY = boxY + 12;
        boolean closeHovered = isClickOnSettingsClose(mouseX, mouseY);

        gc.setFill(closeHovered ? Color.rgb(240, 70, 70) : Color.rgb(210, 55, 55));
        gc.fillOval(closeX, closeY, SETTINGS_CLOSE_SIZE, SETTINGS_CLOSE_SIZE);
        gc.setStroke(Color.rgb(255, 255, 255, 0.7));
        gc.setLineWidth(1.5);
        gc.strokeOval(closeX, closeY, SETTINGS_CLOSE_SIZE, SETTINGS_CLOSE_SIZE);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeLine(closeX + 7, closeY + 7,
                closeX + SETTINGS_CLOSE_SIZE - 7, closeY + SETTINGS_CLOSE_SIZE - 7);
        gc.strokeLine(closeX + SETTINGS_CLOSE_SIZE - 7, closeY + 7,
                closeX + 7, closeY + SETTINGS_CLOSE_SIZE - 7);

        // ====== 标题 ======
        gc.setFill(Color.rgb(180, 140, 220));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 26));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("设 置", CANVAS_WIDTH / 2, boxY + 52);

        // 分隔线
        gc.setStroke(Color.rgb(75, 50, 115));
        gc.setLineWidth(1);
        gc.strokeLine(boxX + 40, boxY + 68, boxX + SETTINGS_BOX_WIDTH - 40, boxY + 68);

        // ---- 行布局常量 ----
        final double labelX = boxX + 50;
        final double arrowGroupX = boxX + 170;
        final double arrowGap = ARROW_BTN_W + 6;
        final double valueRightX = boxX + SETTINGS_BOX_WIDTH - 60;
        final double rowH = 44;

        // ====== 音量设置行 ======
        double row1Y = boxY + 110;

        // 标签
        gc.setFill(Color.rgb(200, 195, 215));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("音  量", labelX, row1Y + rowH / 2 + 6);

        // 左箭头 < （靠左按钮组）
        volArrowL_X = arrowGroupX;
        volArrowL_Y = row1Y + 4;
        drawArrowButton(gc, volArrowL_X, volArrowL_Y, true,
                isPointInRect(mouseX, mouseY, volArrowL_X, volArrowL_Y));

        // 右箭头 > （紧挨左箭头）
        volArrowR_X = arrowGroupX + arrowGap;
        volArrowR_Y = row1Y + 4;
        drawArrowButton(gc, volArrowR_X, volArrowR_Y, false,
                isPointInRect(mouseX, mouseY, volArrowR_X, volArrowR_Y));

        // 值文本（靠右对齐）
        gc.setFill(Color.rgb(100, 230, 150));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 19));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText(VOLUME_OPTIONS[volumeIndex], valueRightX, row1Y + rowH / 2 + 6);

        // 音量进度条（填充中间空白）
        double barX = arrowGroupX + arrowGap + ARROW_BTN_W + 15;
        double barW = valueRightX - getTextWidth(VOLUME_OPTIONS[volumeIndex]) - 10 - barX;
        if (barW > 40) {
            double barH = 8, barCY = row1Y + rowH / 2 - barH / 2;
            gc.setFill(Color.rgb(45, 42, 62));
            gc.fillRoundRect(barX, barCY, barW, barH, 4, 4);
            gc.setFill(Color.rgb(80, 190, 130));
            gc.fillRoundRect(barX, barCY, barW * (volumeIndex / 5.0), barH, 4, 4);
        }

        // 分隔线
        gc.setStroke(Color.rgb(60, 42, 95, 0.5));
        gc.setLineWidth(1);
        gc.strokeLine(labelX, row1Y + rowH + 8, boxX + SETTINGS_BOX_WIDTH - 50, row1Y + rowH + 8);

        // ====== 粒子特效设置行 ======
        double row2Y = row1Y + rowH + 24;

        // 标签
        gc.setFill(Color.rgb(200, 195, 215));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("粒子特效", labelX, row2Y + rowH / 2 + 6);

        // 左箭头 <
        partArrowL_X = arrowGroupX;
        partArrowL_Y = row2Y + 4;
        drawArrowButton(gc, partArrowL_X, partArrowL_Y, true,
                isPointInRect(mouseX, mouseY, partArrowL_X, partArrowL_Y));

        // 右箭头 >
        partArrowR_X = arrowGroupX + arrowGap;
        partArrowR_Y = row2Y + 4;
        drawArrowButton(gc, partArrowR_X, partArrowR_Y, false,
                isPointInRect(mouseX, mouseY, partArrowR_X, partArrowR_Y));

        // 值文本（靠右对齐）
        gc.setFill(Color.rgb(120, 195, 245));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 17));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText(PARTICLE_OPTIONS[particleIndex], valueRightX, row2Y + rowH / 2 + 6);

        // 底部提示
        gc.setFill(Color.rgb(110, 108, 128));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 13));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("点击左右三角调节 | 按 ESC 或点击右上角 X 退出",
                CANVAS_WIDTH / 2, boxY + SETTINGS_BOX_HEIGHT - 28);
    }

    /**
     * 绘制三角箭头按钮
     */
    private void drawArrowButton(GraphicsContext gc, double x, double y,
            boolean isLeft, boolean hovered) {
        gc.save();
        if (hovered) {
            gc.setFill(Color.rgb(100, 65, 155));
            gc.fillRoundRect(x, y, ARROW_BTN_W, ARROW_BTN_H, 6, 6);
            gc.setStroke(Color.rgb(160, 120, 220));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(x, y, ARROW_BTN_W, ARROW_BTN_H, 6, 6);
        } else {
            gc.setFill(Color.rgb(55, 48, 78));
            gc.fillRoundRect(x, y, ARROW_BTN_W, ARROW_BTN_H, 6, 6);
            gc.setStroke(Color.rgb(85, 72, 118));
            gc.setLineWidth(1);
            gc.strokeRoundRect(x, y, ARROW_BTN_W, ARROW_BTN_H, 6, 6);
        }
        // 三角符号
        gc.setFill(hovered ? Color.rgb(220, 190, 255) : Color.rgb(170, 158, 200));
        double cx = x + ARROW_BTN_W / 2;
        double cy = y + ARROW_BTN_H / 2;
        double triSize = 7;

        if (isLeft) {
            // < 三角
            gc.fillPolygon(
                    new double[] { cx + triSize, cx - triSize, cx + triSize }, // X坐标数组
                    new double[] { cy - triSize, cy, cy + triSize }, // Y坐标数组
                    3 // 顶点数量
            );
        } else {
            // > 三角
            gc.fillPolygon(
                    new double[] { cx - triSize, cx + triSize, cx - triSize }, // X坐标数组
                    new double[] { cy - triSize, cy, cy + triSize }, // Y坐标数组
                    3 // 顶点数量
            );
        }
        gc.restore();
    }

    /**
     * 处理设置面板内的鼠标点击（使用共享坐标变量，确保点击区域=渲染矩形）
     */
    private void handleSettingsPanelClick(double mx, double my) {
        // 关闭按钮
        if (isClickOnSettingsClose(mx, my)) {
            showSettingsPanel = false;
            return;
        }
        // 音量左箭头
        if (isPointInRect(mx, my, volArrowL_X, volArrowL_Y)) {
            volumeIndex = Math.max(0, volumeIndex - 1);
            System.out.println("[Settings] 音量: " + VOLUME_OPTIONS[volumeIndex]);
            return;
        }
        // 音量右箭头
        if (isPointInRect(mx, my, volArrowR_X, volArrowR_Y)) {
            volumeIndex = Math.min(VOLUME_OPTIONS.length - 1, volumeIndex + 1);
            System.out.println("[Settings] 音量: " + VOLUME_OPTIONS[volumeIndex]);
            return;
        }
        // 粒子左箭头
        if (isPointInRect(mx, my, partArrowL_X, partArrowL_Y)) {
            particleIndex = Math.max(0, particleIndex - 1);
            System.out.println("[Settings] 粒子特效: " + PARTICLE_OPTIONS[particleIndex]);
            return;
        }
        // 粒子右箭头
        if (isPointInRect(mx, my, partArrowR_X, partArrowR_Y)) {
            particleIndex = Math.min(PARTICLE_OPTIONS.length - 1, particleIndex + 1);
            System.out.println("[Settings] 粒子特效: " + PARTICLE_OPTIONS[particleIndex]);
            return;
        }
    }

    /** 通用点在矩形内检测（与 drawArrowButton 渲染的 ARROW_BTN_W x ARROW_BTN_H 矩形完全一致） */
    private boolean isPointInRect(double px, double py, double rectX, double rectY) {
        return px >= rectX && px <= rectX + ARROW_BTN_W &&
                py >= rectY && py <= rectY + ARROW_BTN_H;
    }

    /** 设置面板关闭按钮区域 */
    private boolean isClickOnSettingsClose(double mx, double my) {
        double boxX = (CANVAS_WIDTH - SETTINGS_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - SETTINGS_BOX_HEIGHT) / 2;
        double closeX = boxX + SETTINGS_BOX_WIDTH - SETTINGS_CLOSE_SIZE - 12;
        double closeY = boxY + 12;
        return mx >= closeX && mx <= closeX + SETTINGS_CLOSE_SIZE &&
                my >= closeY && my <= closeY + SETTINGS_CLOSE_SIZE;
    }

    /** 估算文字宽度 */
    private double getTextWidth(String text) {
        // 中文约每字15px，英文/数字约9px
        int chineseCount = 0, otherCount = 0;
        for (char c : text.toCharArray()) {
            if (c > 127)
                chineseCount++;
            else
                otherCount++;
        }
        return chineseCount * 15.0 + otherCount * 9.0;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
