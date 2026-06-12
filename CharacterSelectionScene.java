// package com.jrds.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

/**
 * 角色选择界面 - Canvas卡片式分列渲染
 * 支持ESC返回、Enter确认、上一步/下一步按钮
 * 预留精灵连续png图动画加载方法
 */
public class CharacterSelectionScene {

    // 字体风格：等线黑体加粗
    private static final String FONT_FAMILY = "Microsoft YaHei";

    // 按钮文字颜色常量
    private static final Color COLOR_NEXT_GREEN = Color.rgb(80, 220, 120);
    private static final Color COLOR_BACK_RED = Color.rgb(200, 80, 80);
    private static final Color COLOR_NORMAL_WHITE = Color.rgb(240, 240, 250);

    private static final int CANVAS_WIDTH = 1200;
    private static final int CANVAS_HEIGHT = 900;

    // 背景图片
    private Image backgroundImage = null;
    private static final String BACKGROUND_PATH = "file:images/UI/background.png";

    // 大按钮图片
    private Image bigButtonImage = null;
    private Image bigButtonHighlightedImage = null;
    private static final String BIG_BUTTON_PATH = "file:images/Button/bigbutton.png";
    private static final String BIG_BUTTON_HIGHLIGHTED_PATH = "file:images/Button/bigbuttonhighlight.png";
    private static final double BIG_BTN_WIDTH = 200;
    private static final double BIG_BTN_HEIGHT = 50;

    private int RecievedPlayerCount;
    private Stage primaryStage;

    private int player1Character = -1;
    private int player2Character = -1;
    private int selectedIndex = 0; // 当前选中卡片索引

    private final ObservableList<CharacterData> characters = FXCollections.observableArrayList(
            new CharacterData("战士 (Warrior)",
                    "高生命值(150)，中等攻击力(25)\n适合近距离作战，生存能力强\n按F键释放技能冲刺造成大量伤害",
                    Color.rgb(200, 60, 60),
                    "file:images\\warrior\\warrior_right.png"),
            new CharacterData("杀手 (Assassin)",
                    "低生命值(80)，低攻击力(10)\n远程攻击型，需要良好的走位\n默认持有自动瞄准，完美复刻元气骑士最优秀的特色",
                    Color.rgb(60, 60, 200),
                    "file:images\\assassin\\assassin_right.png")
    );

    public CharacterSelectionScene(Stage primaryStage, int RecievedPlayerCount) {
        this.primaryStage = primaryStage;
        this.RecievedPlayerCount = RecievedPlayerCount;
        // 预加载图片资源
        loadResources();
    }

    /**
     * 加载背景和按钮图片
     */
    private void loadResources() {
        try {
            backgroundImage = new Image(BACKGROUND_PATH);
            System.out.println("[CharSelect] 背景图片加载成功");
        } catch (Exception e) {
            System.err.println("[CharSelect] 背景图片加载失败");
            backgroundImage = null;
        }
        try {
            bigButtonImage = new Image(BIG_BUTTON_PATH);
            System.out.println("[CharSelect] 大按钮加载成功");
        } catch (Exception e) {
            System.err.println("[CharSelect] 大按钮加载失败");
            bigButtonImage = null;
        }
        try {
            bigButtonHighlightedImage = new Image(BIG_BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[CharSelect] 大按钮高亮图加载成功");
        } catch (Exception e) {
            System.err.println("[CharSelect] 大按钮高亮图加载失败");
            bigButtonHighlightedImage = null;
        }
    }

    public void show() {
        if (RecievedPlayerCount == 1) {
            showSinglePlayerSelection();
        } else {
            showPlayer1Selection();
        }
    }

    // ==================== 单人模式 ====================

    private void showSinglePlayerSelection() {
        selectedIndex = 0;

        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawSelectionScene(gc, "单人模式 - 选择你的角色", Color.rgb(224, 168, 0), -1);

        canvas.setOnMouseClicked(e -> handleCanvasClick(e, gc, "单人模式 - 选择你的角色", Color.rgb(224, 168, 0), -1, false));
        canvas.setOnMouseMoved(e -> handleCanvasHover(e, gc, "单人模式 - 选择你的角色", Color.rgb(224, 168, 0), -1, false));

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, CANVAS_WIDTH, CANVAS_HEIGHT);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                confirmSelection(false);
            } else if (event.getCode() == KeyCode.ESCAPE) {
                returnToPreviousScene();
            } else if (event.getCode() == KeyCode.LEFT) {
                selectedIndex = Math.max(0, selectedIndex - 1);
                drawSelectionScene(gc, "单人模式 - 选择你的角色", Color.rgb(224, 168, 0), -1);
            } else if (event.getCode() == KeyCode.RIGHT) {
                selectedIndex = Math.min(characters.size() - 1, selectedIndex + 1);
                drawSelectionScene(gc, "单人模式 - 选择你的角色", Color.rgb(224, 168, 0), -1);
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setTitle("角色选择 - 单人模式");
        primaryStage.show();
    }

    // ==================== 双人模式 - 玩家1 ====================

    private void showPlayer1Selection() {
        selectedIndex = 0;

        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawSelectionScene(gc, "双人模式 - 玩家1选择角色", Color.rgb(136, 204, 255), -1);

        canvas.setOnMouseClicked(e -> handleCanvasClick(e, gc, "双人模式 - 玩家1选择角色", Color.rgb(136, 204, 255), -1, true));
        canvas.setOnMouseMoved(e -> handleCanvasHover(e, gc, "双人模式 - 玩家1选择角色", Color.rgb(136, 204, 255), -1, true));

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, CANVAS_WIDTH, CANVAS_HEIGHT);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                confirmSelection(true);
            } else if (event.getCode() == KeyCode.ESCAPE) {
                returnToPreviousScene();
            } else if (event.getCode() == KeyCode.LEFT) {
                selectedIndex = Math.max(0, selectedIndex - 1);
                drawSelectionScene(gc, "双人模式 - 玩家1选择角色", Color.rgb(136, 204, 255), -1);
            } else if (event.getCode() == KeyCode.RIGHT) {
                selectedIndex = Math.min(characters.size() - 1, selectedIndex + 1);
                drawSelectionScene(gc, "双人模式 - 玩家1选择角色", Color.rgb(136, 204, 255), -1);
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setTitle("角色选择 - 双人模式 (玩家1)");
        primaryStage.show();
    }

    // ==================== 双人模式 - 玩家2 ====================

    private void showPlayer2Selection() {
        selectedIndex = 0;

        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawSelectionScene(gc, "双人模式 - 玩家2选择角色", Color.rgb(255, 136, 136), player1Character);

        canvas.setOnMouseClicked(e -> handleCanvasClick(e, gc, "双人模式 - 玩家2选择角色", Color.rgb(255, 136, 136), player1Character, true));
        canvas.setOnMouseMoved(e -> handleCanvasHover(e, gc, "双人模式 - 玩家2选择角色", Color.rgb(255, 136, 136), player1Character, true));

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, CANVAS_WIDTH, CANVAS_HEIGHT);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                confirmPlayer2Selection();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                showPlayer1Selection();
            } else if (event.getCode() == KeyCode.LEFT) {
                selectedIndex = Math.max(0, selectedIndex - 1);
                drawSelectionScene(gc, "双人模式 - 玩家2选择角色", Color.rgb(255, 136, 136), player1Character);
            } else if (event.getCode() == KeyCode.RIGHT) {
                selectedIndex = Math.min(characters.size() - 1, selectedIndex + 1);
                drawSelectionScene(gc, "双人模式 - 玩家2选择角色", Color.rgb(255, 136, 136), player1Character);
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setTitle("角色选择 - 双人模式 (玩家2)");
        primaryStage.show();
    }

    // ==================== Canvas 渲染 ====================

    /**
     * 绘制角色选择场景 - 卡片式分列布局
     * @param gc         图形上下文
     * @param title      标题文本
     * @param titleColor 标题颜色
     * @param p1Index    玩家1已选索引（-1表示不显示）
     */
    private void drawSelectionScene(GraphicsContext gc, String title, Color titleColor, int p1Index) {
        // 背景（图片铺满）
        if (backgroundImage != null && !backgroundImage.isError()) {
            gc.drawImage(backgroundImage, 0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        } else {
            gc.setFill(Color.rgb(20, 20, 35));
            gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        }

        // 暗紫色装饰边框
        gc.setStroke(Color.rgb(100, 60, 140));
        gc.setLineWidth(2);
        gc.strokeRect(15, 15, CANVAS_WIDTH - 30, CANVAS_HEIGHT - 30);

        // 四角符文装饰
        drawRuneCorners(gc);

        // 标题（等线加粗）
        gc.setFill(titleColor);
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 32));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(title, CANVAS_WIDTH / 2, 70);

        // 玩家1已选信息（双人模式玩家2选择时显示）
        if (p1Index >= 0) {
            gc.setFill(Color.rgb(136, 204, 255));
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 16));
            gc.fillText("玩家1已选: " + characters.get(p1Index).getName(), CANVAS_WIDTH / 2, 105);
        }

        // 绘制角色卡片
        int cardCount = characters.size();
        double cardW = 420;
        double cardH = 520;
        double gap = 40;
        double totalW = cardCount * cardW + (cardCount - 1) * gap;
        double startX = (CANVAS_WIDTH - totalW) / 2;
        double cardY = 140;

        for (int i = 0; i < cardCount; i++) {
            double cx = startX + i * (cardW + gap);
            boolean isSelected = (i == selectedIndex);
            drawCharacterCard(gc, cx, cardY, cardW, cardH, characters.get(i), isSelected);
        }

        // 底部按钮区域
        double btnY = cardY + cardH + 30;

        // "按 Enter 进入下一步" 按钮（绿色字体 = 下一步）
        drawBigButton(gc, CANVAS_WIDTH / 2 - 200, btnY, BIG_BTN_WIDTH, BIG_BTN_HEIGHT,
                "按 Enter 进入下一步", COLOR_NEXT_GREEN);

        // "上一步 (ESC)" 按钮（暗红色字体 = 上一步）
        drawBigButton(gc, CANVAS_WIDTH / 2 + 10, btnY, BIG_BTN_WIDTH, BIG_BTN_HEIGHT,
                "上一步 (ESC)", COLOR_BACK_RED);

        // 快捷键提示
        gc.setFill(Color.rgb(100, 100, 120));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 13));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("← → 选择角色 | Enter - 确认 | ESC - 返回", CANVAS_WIDTH / 2, btnY + 80);
    }

    /**
     * 绘制角色卡片
     */
    private void drawCharacterCard(GraphicsContext gc, double x, double y, double w, double h,
                                   CharacterData character, boolean selected) {
        gc.save();

        // 卡片背景
        Color bgColor = selected ? Color.rgb(50, 50, 75) : Color.rgb(35, 35, 50);
        gc.setFill(bgColor);
        gc.fillRoundRect(x, y, w, h, 15, 15);

        // 选中高亮边框
        if (selected) {
            gc.setStroke(character.getColor());
            gc.setLineWidth(4);
            gc.strokeRoundRect(x, y, w, h, 15, 15);

            // 发光效果
            gc.setStroke(Color.rgb(
                    (int) (character.getColor().getRed() * 255),
                    (int) (character.getColor().getGreen() * 255),
                    (int) (character.getColor().getBlue() * 255), 0.3f));
            gc.setLineWidth(8);
            gc.strokeRoundRect(x - 4, y - 4, w + 8, h + 8, 19, 19);
        } else {
            gc.setStroke(Color.rgb(80, 80, 100));
            gc.setLineWidth(2);
            gc.strokeRoundRect(x, y, w, h, 15, 15);
        }

        // 角色预览区域（中央）
        double previewSize = 160;
        double previewX = x + (w - previewSize) / 2;
        double previewY = y + 30;

        // 预览背景圆
        gc.setFill(Color.rgb(25, 25, 40));
        gc.fillOval(previewX, previewY, previewSize, previewSize);
        gc.setStroke(Color.rgb(60, 60, 80));
        gc.setLineWidth(2);
        gc.strokeOval(previewX, previewY, previewSize, previewSize);

        // 绘制角色图片或默认形状
        drawCharacterSprite(gc, character, previewX, previewY, previewSize);

        // 角色名称
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 22));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(character.getName(), x + w / 2, previewY + previewSize + 35);

        // 分隔线
        gc.setStroke(Color.rgb(80, 80, 100));
        gc.setLineWidth(1);
        gc.strokeLine(x + 30, previewY + previewSize + 50, x + w - 30, previewY + previewSize + 50);

        // 角色描述
        gc.setFill(Color.rgb(180, 180, 200));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 14));
        String[] lines = character.getDescription().split("\n");
        int lineY = (int) (previewY + previewSize + 75);
        for (String line : lines) {
            gc.fillText(line, x + w / 2, lineY);
            lineY += 22;
        }

        // 选中标记
        if (selected) {
            gc.setFill(Color.rgb(255, 255, 255, 0.9));
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 14));
            gc.fillText("▼ 当前选择 ▼", x + w / 2, y + h - 20);
        }

        gc.restore();
    }

    /**
     * 绘制角色精灵 - 支持图片加载和精灵动画帧
     * 预留精灵连续png图加载方法
     */
    private void drawCharacterSprite(GraphicsContext gc, CharacterData character,
                                     double x, double y, double size) {
        if (character.hasImage()) {
            try {
                Image characterImage = new Image(character.getImagePath());
                if (!characterImage.isError()) {
                    // 裁剪为圆形显示
                    gc.save();
                    gc.beginPath();
                    gc.arc(x + size / 2, y + size / 2, size / 2, size / 2, 0, 360);
                    gc.clip();
                    gc.drawImage(characterImage, x, y, size, size);
                    gc.restore();

                    // 主题色边框
                    gc.setStroke(character.getColor());
                    gc.setLineWidth(3);
                    gc.strokeOval(x, y, size, size);
                    return;
                }
            } catch (Exception e) {
                // 图片加载失败，使用默认形状
            }
        }

        // 默认：绘制主题色圆形
        gc.setFill(character.getColor());
        gc.fillOval(x + size * 0.2, y + size * 0.2, size * 0.6, size * 0.6);

        // 内部高光
        gc.setFill(Color.rgb(255, 255, 255, 0.2f));
        gc.fillOval(x + size * 0.3, y + size * 0.25, size * 0.25, size * 0.2);
    }

    /**
     * 预留：加载精灵连续png图动画帧
     * 使用方法：将角色动画帧命名为 character_walk_0.png, character_walk_1.png, ...
     * 调用此方法传入基础路径和帧数，返回Image数组
     *
     * @param basePath 基础路径，如 "file:warrior_walk_"
     * @param frameCount 帧数
     * @return Image数组
     */
    @SuppressWarnings("unused")
    private Image[] loadSpriteFrames(String basePath, int frameCount) {
        Image[] frames = new Image[frameCount];
        for (int i = 0; i < frameCount; i++) {
            try {
                frames[i] = new Image(basePath + i + ".png");
                if (frames[i].isError()) {
                    System.err.println("[Sprite] 帧加载失败: " + basePath + i + ".png");
                    frames[i] = null;
                }
            } catch (Exception e) {
                System.err.println("[Sprite] 帧加载异常: " + basePath + i + ".png");
                frames[i] = null;
            }
        }
        return frames;
    }

    /**
     * 绘制大按钮（bigbutton.png 图片 + 悬停高亮）
     */
    private void drawBigButton(GraphicsContext gc, double x, double y, double w, double h,
                               String text, Color textColor) {
        gc.save();
        // 绘制按钮图片
        Image btnImg = bigButtonImage;
        if (btnImg != null && !btnImg.isError()) {
            gc.drawImage(btnImg, x, y, w, h);
        } else {
            // 回退：纯色圆角矩形
            gc.setFill(Color.rgb(45, 45, 65));
            gc.fillRoundRect(x, y, w, h, 10, 10);
            gc.setStroke(Color.rgb(90, 90, 120));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(x, y, w, h, 10, 10);
        }
        // 文字
        gc.setFill(textColor);
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 15));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, x + w / 2, y + h / 2 + 5);
        gc.restore();
    }

    /**
     * 绘制四角符文装饰（暗紫色神秘风格）
     */
    private void drawRuneCorners(GraphicsContext gc) {
        double margin = 20;
        double runeLen = 60;
        double innerLen = 35;
        gc.setStroke(Color.rgb(130, 80, 180, 0.45));
        gc.setLineWidth(1.5);

        double[][] corners = {
            {margin, margin},
            {CANVAS_WIDTH - margin, margin},
            {margin, CANVAS_HEIGHT - margin},
            {CANVAS_WIDTH - margin, CANVAS_HEIGHT - margin}
        };

        for (int i = 0; i < 4; i++) {
            double cx = corners[i][0];
            double cy = corners[i][1];
            double dx = (i == 0 || i == 2) ? 1 : -1;
            double dy = (i < 2) ? 1 : -1;

            // 外层L形线
            gc.strokeLine(cx, cy + dy * runeLen, cx, cy);
            gc.strokeLine(cx, cy, cx + dx * runeLen, cy);

            // 内层短L形
            double off = 10;
            gc.setStroke(Color.rgb(160, 100, 200, 0.3));
            gc.setLineWidth(1);
            gc.strokeLine(cx + dx * off, cy + dy * (off + innerLen), cx + dx * off, cy + dy * off);
            gc.strokeLine(cx + dx * off, cy + dy * off, cx + dx * (off + innerLen), cy + dy * off);

            // 符文点
            gc.setFill(Color.rgb(150, 90, 190, 0.35));
            gc.fillOval(cx + dx * 3, cy + dy * 3, 5, 5);

            gc.setStroke(Color.rgb(130, 80, 180, 0.45));
            gc.setLineWidth(1.5);
        }
    }

    // ==================== 交互处理 ====================

    private void handleCanvasClick(MouseEvent e, GraphicsContext gc, String title, Color titleColor,
                                  int p1Index, boolean isDual) {
        int clicked = getCardIndexAt(e.getX(), e.getY());
        if (clicked >= 0) {
            selectedIndex = clicked;
            drawSelectionScene(gc, title, titleColor, p1Index);
        }

        // 检查按钮点击
        double btnY = 140 + 520 + 30;
        if (e.getY() >= btnY && e.getY() <= btnY + 50) {
            if (e.getX() >= CANVAS_WIDTH / 2 - 200 && e.getX() <= CANVAS_WIDTH / 2) {
                // "下一步"按钮
                if (isDual && p1Index >= 0) {
                    confirmPlayer2Selection();
                } else if (isDual) {
                    confirmSelection(true);
                } else {
                    confirmSelection(false);
                }
            } else if (e.getX() >= CANVAS_WIDTH / 2 + 10 && e.getX() <= CANVAS_WIDTH / 2 + 210) {
                // "上一步"按钮
                if (isDual && p1Index >= 0) {
                    showPlayer1Selection();
                } else {
                    returnToPreviousScene();
                }
            }
        }
    }

    private void handleCanvasHover(MouseEvent e, GraphicsContext gc, String title, Color titleColor,
                                   int p1Index, boolean isDual) {
        int hovered = getCardIndexAt(e.getX(), e.getY());
        if (hovered >= 0 && hovered != selectedIndex) {
            selectedIndex = hovered;
            drawSelectionScene(gc, title, titleColor, p1Index);
        }
    }

    private int getCardIndexAt(double mx, double my) {
        int cardCount = characters.size();
        double cardW = 420, cardH = 520, gap = 40;
        double totalW = cardCount * cardW + (cardCount - 1) * gap;
        double startX = (CANVAS_WIDTH - totalW) / 2;
        double cardY = 140;

        for (int i = 0; i < cardCount; i++) {
            double cx = startX + i * (cardW + gap);
            if (mx >= cx && mx <= cx + cardW && my >= cardY && my <= cardY + cardH) {
                return i;
            }
        }
        return -1;
    }

    private void confirmSelection(boolean isDual) {
        if (selectedIndex >= 0 && selectedIndex < characters.size()) {
            if (!isDual) {
                launchSinglePlayerGame(selectedIndex);
            } else {
                player1Character = selectedIndex;
                System.out.println("玩家1选择了: " + characters.get(selectedIndex).getName());
                showPlayer2Selection();
            }
        } else {
            showAlert("请先选择一个角色！");
        }
    }

    private void confirmPlayer2Selection() {
        if (selectedIndex >= 0 && selectedIndex < characters.size()) {
            player2Character = selectedIndex;
            System.out.println("玩家2选择了: " + characters.get(selectedIndex).getName());
            launchMultiPlayerGame(player1Character, player2Character);
        } else {
            showAlert("请先选择一个角色！");
        }
    }

    // ==================== 导航方法 ====================

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("提示");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void launchSinglePlayerGame(int characterType) {
        CharacterData selected = characters.get(characterType);
        PlayerCharacterManager.getInstance().setPlayer1Character(
                new PlayerCharacterManager.CharacterInfo(
                        selected.getName(), selected.getDescription(),
                        selected.getColor(), selected.getImagePath()));
        RecievedPlayerCount = 1;

        // 保存角色选择数据到存档
        CharacterSaveData charSave = new CharacterSaveData();
        charSave.captureFromManager();
        charSave.save();
        System.out.println("[CharacterSelection] 单人模式角色已保存: " + selected.getName());

        DungeonGraphPreviewply1 DungeonGraphPreviewply1 = new DungeonGraphPreviewply1(primaryStage);
        DungeonGraphPreviewply1.launch();
    }

    private void launchMultiPlayerGame(int player1Type, int player2Type) {
        CharacterData selected1 = characters.get(player1Type);
        CharacterData selected2 = characters.get(player2Type);
        PlayerCharacterManager.getInstance().setPlayer1Character(
                new PlayerCharacterManager.CharacterInfo(
                        selected1.getName(), selected1.getDescription(),
                        selected1.getColor(), selected1.getImagePath()));
        PlayerCharacterManager.getInstance().setPlayer2Character(
                new PlayerCharacterManager.CharacterInfo(
                        selected2.getName(), selected2.getDescription(),
                        selected2.getColor(), selected2.getImagePath()));
        RecievedPlayerCount = 2;

        // 保存角色选择数据到存档
        CharacterSaveData charSave = new CharacterSaveData();
        charSave.captureFromManager();
        charSave.save();
        System.out.println("[CharacterSelection] 双人模式角色已保存: P1=" + selected1.getName() + ", P2=" + selected2.getName());

        DungeonGraphPreviewply2 DungeonGraphPreviewply2 = new DungeonGraphPreviewply2(primaryStage);
        DungeonGraphPreviewply2.launch();
    }

    private void returnToPreviousScene() {
        Scene menuScene = Menu.getMainMenuScene(primaryStage);
        primaryStage.setScene(menuScene);
        primaryStage.setTitle("ROGUELIKE DUNGEON SHOOTER");
    }

    // ==================== 角色数据类 ====================

    private static class CharacterData {
        private final String name;
        private final String description;
        private final Color color;
        private final String imagePath;

        public CharacterData(String name, String description, Color color, String imagePath) {
            this.name = name;
            this.description = description;
            this.color = color;
            this.imagePath = imagePath;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public Color getColor() { return color; }
        public String getImagePath() { return imagePath; }
        public boolean hasImage() { return imagePath != null && !imagePath.isEmpty(); }

        @Override
        public String toString() { return name; }
    }
}
