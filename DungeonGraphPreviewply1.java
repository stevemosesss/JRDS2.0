// package com.jrds.view;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * 单人游戏场景 - 初始化并显示随机生成的地牢
 */
public class DungeonGraphPreviewply1 {

    private static final int CANVAS_WIDTH = 1000;
    private static final int CANVAS_HEIGHT = 900;

    // 背景图片
    private static final String BACKGROUND_PATH = "file:images/UI/background.png";
    // 大按钮图片
    private static final String BIG_BUTTON_PATH = "file:images/Button/bigbutton.png";
    private static final String BIG_BTN_HIGHLIGHT_PATH = "file:images/Button/bigbuttonhighlight.png";

    private DungeonGenerator dungeonGenerator;
    private DungeonRenderer dungeonRenderer;
    private Canvas canvas;
    private GraphicsContext gc;
    private Stage primaryStage;
    private Label statusLabel;
    private Spinner<Integer> roomCountSpinner;
    private int RecievedPlayerCount = 1;

    // 动画定时器
    private AnimationTimer animationTimer;
    private long tickCounter = 0;

    public DungeonGraphPreviewply1(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.dungeonGenerator = new DungeonGenerator();
        this.dungeonRenderer = new DungeonRenderer();
    }

    /**
     * 启动单人游戏场景
     */
    public void launch() {
        // 生成地牢
        generateDungeon();

        // 创建UI
        BorderPane root = new BorderPane();

        // 创建画布
        canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        // 渲染地牢地图
        dungeonRenderer.renderDungeon(gc, dungeonGenerator, CANVAS_WIDTH, CANVAS_HEIGHT);

        // 创建右侧信息面板
        VBox infoPanel = createInfoPanel();

        // 设置布局
        root.setCenter(canvas);
        root.setRight(infoPanel);

        // 创建场景
        Scene scene = new Scene(root, CANVAS_WIDTH + 220, CANVAS_HEIGHT);
        // 设置背景图片
        try {
            Image bgImg = new Image(BACKGROUND_PATH);
            if (!bgImg.isError()) {
                root.setStyle("-fx-background-image: url('" + BACKGROUND_PATH + "'); " +
                        "-fx-background-size: cover; -fx-background-position: center;");
            } else {
                root.setStyle("-fx-background-color: #14141e;");
            }
        } catch (Exception e) {
            root.setStyle("-fx-background-color: #14141e;");
        }

        // 设置窗口
        primaryStage.setTitle("JavaFX Roguelike Dungeon Shooter - 单人模式");
        primaryStage.setScene(scene);
        primaryStage.show();

        // 添加键盘事件
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case R:
                    regenerateDungeon();
                    break;
                case D:
                    dungeonGenerator.printDungeonMap();
                    break;
                case ENTER:
                    navigateToDungeonSelection();
                    break;
                case ESCAPE:
                    showExitConfirmDialog();
                    break;
                default:
                    break;
            }
        });
    }

    /**
     * ESC退出确认弹窗
     */
    private void showExitConfirmDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("返回主菜单");
        alert.setHeaderText("确认返回主菜单？");
        alert.setContentText("当前地牢配置将不会保存。\n按 Enter 或点击「确认」返回。");

        // 自定义按钮
        ButtonType confirmBtn = new ButtonType("确认返回");
        ButtonType cancelBtn = new ButtonType("继续编辑", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(confirmBtn, cancelBtn);

        alert.showAndWait().ifPresent(response -> {
            if (response == confirmBtn) {
                returnToMenu();
            }
        });
    }

    /**
     * 生成地牢并打印到控制台
     */
    private void generateDungeon() {
        int roomCount = getRoomCount();
        System.out.println("\n================================");
        System.out.println("开始生成随机地牢（房间数: " + roomCount + "）...");

        dungeonGenerator.generateDungeon(roomCount);
        dungeonGenerator.printDungeonMap();

        System.out.println("地牢生成完成！");
        System.out.println("================================\n");
    }

    /**
     * 获取房间数量配置
     */
    private int getRoomCount() {
        if (roomCountSpinner != null) {
            return roomCountSpinner.getValue();
        }
        return 15;
    }

    /**
     * 重新生成地牢
     */
    private void regenerateDungeon() {
        System.out.println("\n--- 重新生成地牢（房间数: " + getRoomCount() + "）---");
        generateDungeon();

        // 重新渲染
        dungeonRenderer.renderDungeon(gc, dungeonGenerator, CANVAS_WIDTH, CANVAS_HEIGHT);

        // 更新状态标签
        statusLabel.setText("房间数量: " + dungeonGenerator.getRooms().size());
    }

    /**
     * 创建右侧信息面板
     */
    private VBox createInfoPanel() {
        VBox panel = new VBox(12);
        panel.setStyle("-fx-background-color: rgba(20, 18, 32, 0.88); -fx-padding: 20px; " +
                "-fx-border-color: #8040a0; -fx-border-width: 1px; -fx-border-radius: 8px;");
        panel.setPrefWidth(220);

        // ====== 标题区（暗紫金） ======
        Label titleLabel = new Label("地牢配置");
        titleLabel.setStyle("-fx-text-fill: #c090e0; -fx-font-size: 20px; " +
                "-fx-font-weight: bold; -fx-font-family: 'Microsoft YaHei';");

        // ====== 房间数量配置 ======
        Label roomCountLabel = new Label("房间数量:");
        roomCountLabel.setStyle("-fx-text-fill: #d0d0e0; -fx-font-size: 14px; -fx-font-family: 'Microsoft YaHei';");

        roomCountSpinner = new Spinner<>(5, 30, 15, 1);
        roomCountSpinner.setStyle("-fx-font-size: 14px;");
        roomCountSpinner.setPrefWidth(120);
        roomCountSpinner.setEditable(true);

        // ====== 状态信息 ======
        statusLabel = new Label("房间数量: " + dungeonGenerator.getRooms().size());
        statusLabel.setStyle("-fx-text-fill: #88cc88; -fx-font-size: 13px; -fx-font-family: 'Microsoft YaHei';");

        // ====== 分隔线 ======
        Separator sep1 = new Separator();
        Separator sep2 = new Separator();

        // ====== 操作按钮（大按钮图片背景） ======
        String baseBtnStyle = "-fx-background-image: url('" + BIG_BUTTON_PATH + "'); " +
                "-fx-background-size: cover; -fx-background-repeat: no-repeat; " +
                "-fx-text-fill: #f0f0fa; -fx-font-size: 13px; -fx-padding: 8px 16px; " +
                "-fx-font-family: 'Microsoft YaHei'; -fx-cursor: hand;";

        String baseBtnHover = "-fx-background-image: url('" + BIG_BTN_HIGHLIGHT_PATH + "'); ";

        Button regenerateBtn = new Button("重新生成 (R)");
        regenerateBtn.setStyle(baseBtnStyle);
        regenerateBtn.setOnMouseEntered(e -> regenerateBtn.setStyle(baseBtnStyle + baseBtnHover));
        regenerateBtn.setOnMouseExited(e -> regenerateBtn.setStyle(baseBtnStyle));
        regenerateBtn.setOnAction(e -> regenerateDungeon());

        Button printMapBtn = new Button("打印地图 (D)");
        printMapBtn.setStyle(baseBtnStyle);
        printMapBtn.setOnMouseEntered(e -> printMapBtn.setStyle(baseBtnStyle + baseBtnHover));
        printMapBtn.setOnMouseExited(e -> printMapBtn.setStyle(baseBtnStyle));
        printMapBtn.setOnAction(e -> dungeonGenerator.printDungeonMap());

        // ====== 下一步按钮（绿色字体） ======
        Button nextStepBtn = new Button("> 进入地牢选择 <");
        nextStepBtn.setStyle(baseBtnStyle + "-fx-text-fill: #50dc78; -fx-font-size: 14px; " +
                "-fx-padding: 12px 20px; -fx-font-weight: bold;");
        nextStepBtn.setOnMouseEntered(e -> nextStepBtn.setStyle(baseBtnStyle + baseBtnHover +
                "-fx-text-fill: #50dc78; -fx-font-size: 14px; -fx-padding: 12px 20px; -fx-font-weight: bold;"));
        nextStepBtn.setOnMouseExited(e -> nextStepBtn.setStyle(baseBtnStyle +
                "-fx-text-fill: #50dc78; -fx-font-size: 14px; -fx-padding: 12px 20px; -fx-font-weight: bold;"));
        nextStepBtn.setOnAction(e -> navigateToDungeonSelection());

        // ====== 返回按钮（暗红色字体） ======
        Button backBtn = new Button("返回菜单 (ESC)");
        backBtn.setStyle(baseBtnStyle + "-fx-text-fill: #c85050;");
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(baseBtnStyle + baseBtnHover + "-fx-text-fill: #c85050;"));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(baseBtnStyle + "-fx-text-fill: #c85050;"));
        backBtn.setOnAction(e -> showExitConfirmDialog());

        // ====== 操作提示 ======
        Label hintLabel = new Label("快捷键:\nR - 重新生成\nD - 打印地图\nEnter - 下一步\nESC - 返回菜单");
        hintLabel.setStyle("-fx-text-fill: #888898; -fx-font-size: 11px; -fx-font-family: 'Microsoft YaHei';");

        panel.getChildren().addAll(
                titleLabel,
                roomCountLabel, roomCountSpinner,
                sep1,
                statusLabel,
                regenerateBtn, printMapBtn,
                sep2,
                nextStepBtn, backBtn,
                hintLabel
        );

        return panel;
    }

    private void navigateToDungeonSelection() {
        System.out.println("当前模式: " + (RecievedPlayerCount == 1 ? "单人模式" : "双人模式"));

        // 保存当前生成的地牢地图数据
        DungeonMapSaveData mapSave = new DungeonMapSaveData();
        mapSave.captureFromGenerator(dungeonGenerator);
        mapSave.save();

        int roomCount = getRoomCount();
        System.out.println("[Preview] 保存地牢地图: 房间数=" + roomCount);

        // 加载角色存档，恢复角色选择
        CharacterSaveData charSave = new CharacterSaveData();
        if (charSave.load()) {
            charSave.applyToManager();
            System.out.println("[Preview] 角色数据已加载并恢复");
        }

        // 使用单例并传递房间数（内部会初始化房间解锁状态）
        DungeonTestApp app = DungeonTestApp.getInstance();
        app.startDungeon(primaryStage, RecievedPlayerCount, roomCount);
    }

    /**
     * 返回主菜单
     */
    private void returnToMenu() {
        System.out.println("返回主菜单...");
        new Menu().start(primaryStage);
    }
}
