package com.jrds;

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

    // �����񣺵��ߺ���Ӵ�
    private static final String FONT_FAMILY = "Microsoft YaHei";

    // �˵�ѡ������
    private String[] menuOptions = { "����ģʽ", "˫��ģʽ", "����", "�˳���Ϸ" };

    // ��ǰѡ�еĲ˵�����
    private int selectedIndex = 0;

    // �����ߴ�
    private static final int CANVAS_WIDTH = 1200;
    private static final int CANVAS_HEIGHT = 900;

    // �˵���Ļ���Y������ʼλ��
    private static final int MENU_START_Y = 320;
    private static final int MENU_ITEM_HEIGHT = 80; // ����ť���

    // ����ͼƬ��͸������PNG��
    private Image titleImage = null;
    private static final String TITLE_IMAGE_PATH = "file:images/UI/Main.png";
    private static final double TITLE_IMAGE_WIDTH = 600;
    private static final double TITLE_IMAGE_HEIGHT = 150;

    // ��ťͼƬ��ESC��ͣ�˵� + ���˵����ã�
    private Image buttonImage = null;
    private Image buttonHighlightedImage = null;
    private static final String BUTTON_IMAGE_PATH = "file:images/Button/button.png";
    private static final String BUTTON_HIGHLIGHTED_PATH = "file:images/Button/button_highlighted.png";
    private static final double BUTTON_WIDTH = 320; // ����ť����
    private static final double BUTTON_HEIGHT = 70; // ����ť�߶�

    // ���ι��ܰ�ť�����½��罻���ӣ�
    private Image squareButtonImage = null;
    private Image squareButtonHighlightedImage = null;
    private static final String SQUARE_BUTTON_PATH = "file:images/UI/Button_Square.png";
    private static final String SQUARE_BUTTON_HIGHLIGHTED_PATH = "file:images/UI/Button_Square_Highlighted.png";
    private static final double SOCIAL_BUTTON_SIZE = 60;
    private static final double SOCIAL_BUTTON_SPACING = 10;

    // ����ͼ��
    private Image iconGithub = null;
    private Image iconBilibili = null;
    private Image iconLink = null;
    private static final String ICON_GITHUB_PATH = "file:images/UI/Icon_Github.png";
    private static final String ICON_BILIBILI_PATH = "file:images/UI/bilibilw.png";
    private static final String ICON_LINK_PATH = "file:images/UI/Icon_Link.png";
    private static final double ICON_SIZE = 36; // ͼ�����ųߴ�

    // ģ̬��״̬
    private boolean showModalDialog = false;
    private static final double MODAL_BOX_WIDTH = 600;
    private static final double MODAL_BOX_HEIGHT = 400;
    private static final double CLOSE_BTN_SIZE = 24;

    // �������״̬
    private boolean showSettingsPanel = false;
    private int volumeIndex = 2; // ������λ���� (0-5: 0,20,40,60,80,100)
    private int particleIndex = 1; // ������Ч��λ���� (0-2)
    private static final String[] VOLUME_OPTIONS = { "0%", "20%", "40%", "60%", "80%", "100%" };
    private static final String[] PARTICLE_OPTIONS = {
            "��ȫ����", "���Ῠ�ٵ���", "���Բ�����ɿ��ٵ���"
    };

    // ����ͼƬ
    private Image backgroundImage = null;
    private static final String BACKGROUND_PATH = "file:images/UI/background.png";

    // ��ťͼƬ��ȫ�ְ�ť��ʽ��
    private Image bigButtonImage = null;
    private Image bigButtonHighlightedImage = null;
    private static final String BIG_BUTTON_PATH = "file:images/Button/bigbutton.png";
    private static final String BIG_BUTTON_HIGHLIGHTED_PATH = "file:images/Button/bigbuttonhighlight.png";
    private static final double BIG_BUTTON_WIDTH = 320;
    private static final double BIG_BUTTON_HEIGHT = 70;

    // ���λ��
    private double mouseX = -1;
    private double mouseY = -1;

    // ��̬���������泡����ʵ�������ⲿ�л�ʹ��
    private static Scene mainMenuScene = null;
    private static Menu mainMenuInstance = null;
    private static Canvas menuCanvas = null; // ����Canvas���ã��������»�ȡ����

    // ��Ϸ��������
    private Stage primaryStage;

    /**
     * ��ȡ���˵�Scene�����ⲿ�����л�ʹ�ã�
     * �״ε���ʱ������������������
     */
    public static Scene getMainMenuScene(Stage stage) {
        if (mainMenuScene == null || mainMenuInstance == null) {
            mainMenuInstance = new Menu();
            mainMenuInstance.primaryStage = stage;
            mainMenuInstance.buildScene();
        } else {
            mainMenuInstance.primaryStage = stage;
            // ���ò˵�״̬�������������
            mainMenuInstance.selectedIndex = 0;
            mainMenuInstance.mouseX = -1;
            mainMenuInstance.mouseY = -1;
            // �����Ѵ��ڣ��������󽹵�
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
     * �������˵���������start����ȡ�����ⲿ���ã�
     */
    private void buildScene() {
        // ��������
        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        menuCanvas = canvas; // �������ã���getMainMenuScene���»�ȡ����
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // ���ر���ͼƬ
        try {
            titleImage = new Image(TITLE_IMAGE_PATH);
            System.out.println("[Menu] ����ͼƬ���سɹ�: " + TITLE_IMAGE_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ����ͼƬ����ʧ��: " + TITLE_IMAGE_PATH);
            e.printStackTrace();
        }

        // ���ذ�ťͼƬ
        try {
            buttonImage = new Image(BUTTON_IMAGE_PATH);
            System.out.println("[Menu] ��ťͼƬ���سɹ�: " + BUTTON_IMAGE_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ��ťͼƬ����ʧ��: " + BUTTON_IMAGE_PATH);
            buttonImage = null;
        }

        try {
            buttonHighlightedImage = new Image(BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[Menu] ��ť����ͼƬ���سɹ�: " + BUTTON_HIGHLIGHTED_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ��ť����ͼƬ����ʧ��: " + BUTTON_HIGHLIGHTED_PATH);
            buttonHighlightedImage = null;
        }

        // ���ط��ι��ܰ�ť
        try {
            squareButtonImage = new Image(SQUARE_BUTTON_PATH);
            System.out.println("[Menu] ���ΰ�ťͼƬ���سɹ�: " + SQUARE_BUTTON_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ���ΰ�ťͼƬ����ʧ��: " + SQUARE_BUTTON_PATH);
            squareButtonImage = null;
        }

        try {
            squareButtonHighlightedImage = new Image(SQUARE_BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[Menu] ���ΰ�ť����ͼƬ���سɹ�: " + SQUARE_BUTTON_HIGHLIGHTED_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ���ΰ�ť����ͼƬ����ʧ��: " + SQUARE_BUTTON_HIGHLIGHTED_PATH);
            squareButtonHighlightedImage = null;
        }

        // �����罻ͼ��
        try {
            iconGithub = new Image(ICON_GITHUB_PATH);
            System.out.println("[Menu] Githubͼ����سɹ�");
        } catch (Exception e) {
            System.err.println("[Menu] Githubͼ�����ʧ��");
        }

        try {
            iconBilibili = new Image(ICON_BILIBILI_PATH);
            System.out.println("[Menu] Bվͼ����سɹ�");
        } catch (Exception e) {
            System.err.println("[Menu] Bվͼ�����ʧ��");
        }

        try {
            iconLink = new Image(ICON_LINK_PATH);
            System.out.println("[Menu] Linkͼ����سɹ�");
        } catch (Exception e) {
            System.err.println("[Menu] Linkͼ�����ʧ��");
        }

        // ���ر���ͼƬ
        try {
            backgroundImage = new Image(BACKGROUND_PATH);
            System.out.println("[Menu] ����ͼƬ���سɹ�: " + BACKGROUND_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ����ͼƬ����ʧ��: " + BACKGROUND_PATH);
            backgroundImage = null;
        }

        // ���ش�ťͼƬ��ȫ�ְ�ť��ʽ��
        try {
            bigButtonImage = new Image(BIG_BUTTON_PATH);
            System.out.println("[Menu] ��ťͼƬ���سɹ�: " + BIG_BUTTON_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ��ťͼƬ����ʧ��: " + BIG_BUTTON_PATH);
            bigButtonImage = null;
        }

        try {
            bigButtonHighlightedImage = new Image(BIG_BUTTON_HIGHLIGHTED_PATH);
            System.out.println("[Menu] ��ť����ͼƬ���سɹ�: " + BIG_BUTTON_HIGHLIGHTED_PATH);
        } catch (Exception e) {
            System.err.println("[Menu] ��ť����ͼƬ����ʧ��: " + BIG_BUTTON_HIGHLIGHTED_PATH);
            bigButtonHighlightedImage = null;
        }

        // ����ʱ��
        final long[] lastTime = { System.nanoTime() };

        // ʹ��AnimationTimerʵ�ֱ���ͼƬ��������
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double deltaTime = (now - lastTime[0]) / 1_000_000_000.0;
                lastTime[0] = now;

                // ���Ʋ˵�����������Ч����
                drawMenu(gc, deltaTime);
            }
        };
        timer.start();

        // ��������ƶ��¼�������������ͣ��⣩
        canvas.setOnMouseMoved((MouseEvent e) -> {
            mouseX = e.getX();
            mouseY = e.getY();
            // ����Ƿ���ͣ��ĳ���˵�����
            int hoveredIndex = getHoveredMenuIndex(mouseX, mouseY);
            if (hoveredIndex != selectedIndex) {
                selectedIndex = hoveredIndex;
            }
        });

        // ����������¼�����
        canvas.setOnMouseClicked((MouseEvent e) -> {
            // ���ȼ��ģ̬��رհ�ť
            if (showModalDialog) {
                if (isClickOnModalClose(e.getX(), e.getY())) {
                    showModalDialog = false;
                }
                return;
            }

            // ���������彻��
            if (showSettingsPanel) {
                handleSettingsPanelClick(e.getX(), e.getY());
                return;
            }

            // ����罻��ť���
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

        // ���ü����¼�����
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(event -> {
            KeyCode keyCode = event.getCode();

            // ESC �ر�ģ̬��
            if (keyCode == KeyCode.ESCAPE && showModalDialog) {
                showModalDialog = false;
                return;
            }

            // ESC �ر��������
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

        // ��������
        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: black;");

        mainMenuScene = new Scene(root, CANVAS_WIDTH, CANVAS_HEIGHT);

        // ȷ��������ý����Խ��ռ����¼�
        canvas.requestFocus();
    }

    // ����ʱ���ۻ�
    private double animationTime = 0;

    /**
     * ���Ʋ˵�����
     * 
     * @param gc        ͼ��������
     * @param deltaTime ֡ʱ���룩
     */
    private void drawMenu(GraphicsContext gc, double deltaTime) {
        // �ۻ�����ʱ��
        animationTime += deltaTime;

        // ��ջ���
        gc.clearRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // ���Ʊ���ͼƬ������ȫ����
        if (backgroundImage != null && !backgroundImage.isError()) {
            gc.drawImage(backgroundImage, 0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        } else {
            gc.setFill(Color.rgb(20, 20, 30));
            gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        }

        // ����������Χװ�Σ������Ϸ���
        drawSpiderWeb(gc, CANVAS_WIDTH / 2, 0, 200);

        // ����װ�α߿򣨰���ɫ��
        gc.setStroke(Color.rgb(100, 60, 140));
        gc.setLineWidth(2);
        gc.strokeRect(20, 20, CANVAS_WIDTH - 40, CANVAS_HEIGHT - 40);

        // �ĽǷ���װ����������ǿ���ظУ�
        drawRuneCorners(gc);

        // ���Ʊ���ͼƬ������������������
        drawTitleImage(gc);

        // ���Ƹ�����
        gc.setFill(Color.rgb(150, 150, 150));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 18));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("JavaFX �����������Ϸ", CANVAS_WIDTH / 2, 180);

        // ���ư汾��Ϣ
        gc.setFill(Color.rgb(100, 100, 100));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 12));
        gc.fillText("v1.0.0", CANVAS_WIDTH - 80, CANVAS_HEIGHT - 30);

        // ====== ������Χװ�Σ��˵����� ======
        // ����ģʽ�Ҳ�250px����������(360��, ring=6, r=150)
        double singlePlayerCenterX = CANVAS_WIDTH / 2;
        double spWebX = singlePlayerCenterX + BUTTON_WIDTH / 2 + 250;
        double spWebY = MENU_START_Y + MENU_ITEM_HEIGHT / 2; // ���˰�ť���ĸ߶�
        drawFullSpiderWeb(gc, spWebX, spWebY, 150, 6);

        // �˳���Ϸ��ť���·�����������(ring=5)
        double exitBtnY = MENU_START_Y + 3 * MENU_ITEM_HEIGHT;
        double exitWebY = exitBtnY + 150;
        // ���300px���ϴ�����
        drawFullSpiderWeb(gc, CANVAS_WIDTH / 2 - BUTTON_WIDTH / 2 - 300,
                exitWebY, 110, 6);
        // ���200px����С����������תЧ��ͨ��ƫ��ʵ�֣�
        drawFullSpiderWeb(gc, CANVAS_WIDTH / 2 - BUTTON_WIDTH / 2 - 200,
                exitWebY + 60, 75, 5);

        // ���Ʋ˵�ѡ��
        for (int i = 0; i < menuOptions.length; i++) {
            double y = MENU_START_Y + i * MENU_ITEM_HEIGHT;
            boolean isHovered = (i == selectedIndex);
            drawMenuItem(gc, CANVAS_WIDTH / 2, y, menuOptions[i], isHovered);
        }

        // ���Ƶײ���ʾ
        gc.setFill(Color.rgb(150, 150, 150));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("ʹ�� ���� ѡ�񣬰� ENTER ȷ��", CANVAS_WIDTH / 2, CANVAS_HEIGHT - 50);

        // �������½��罻���ܰ�ť
        drawSocialButtons(gc);

        // ���ģ̬�򼤻����ģ̬�����ϲ㣩
        if (showModalDialog) {
            drawModalDialog(gc);
        }

        // ���������弤�����������壨���ϲ㣩
        if (showSettingsPanel) {
            drawSettingsPanel(gc);
        }

        // ����װ��������������ɫ��
        gc.setStroke(Color.rgb(100, 60, 140, 0.4));
        gc.setLineWidth(1);
        gc.strokeLine(CANVAS_WIDTH / 2 - 200, MENU_START_Y - 40,
                CANVAS_WIDTH / 2 + 200, MENU_START_Y - 40);
    }

    /**
     * ���Ʊ���ͼƬ������������������
     */
    private void drawTitleImage(GraphicsContext gc) {
        if (titleImage != null && !titleImage.isError()) {
            double centerX = CANVAS_WIDTH / 2;
            double baseY = 70;

            // �������������ű�����0.95-1.03֮��
            double pulseScale = 1.0 + 0.03 * Math.sin(animationTime * 3.0);

            // �������ź�ĳߴ�
            double scaledWidth = TITLE_IMAGE_WIDTH * pulseScale;
            double scaledHeight = TITLE_IMAGE_HEIGHT * pulseScale;

            // ���������㣨���Ͻǣ�
            double drawX = centerX - scaledWidth / 2;
            double drawY = baseY - scaledHeight / 2;

            // ���浱ǰ״̬
            gc.save();

            // ����ͼƬ��ʹ��preserveRatio���ֿ��߱ȣ�
            gc.drawImage(titleImage, drawX, drawY, scaledWidth, scaledHeight);

            gc.restore();
        } else {
            // ͼƬ����ʧ��ʱʹ�����ֻ���
            gc.setFill(Color.rgb(200, 180, 100));
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 42));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("ROGUELIKE DUNGEON SHOOTER", CANVAS_WIDTH / 2, 120);
        }
    }

    /**
     * ���Ʋ˵����ťͼƬ + ���֣�
     */
    private void drawMenuItem(GraphicsContext gc, double centerX, double y, String text, boolean isHovered) {
        double buttonX = centerX - BUTTON_WIDTH / 2;
        double buttonY = y - BUTTON_HEIGHT / 2;

        // �����Ƿ���ͣѡ��ťͼƬ
        Image buttonImg = (isHovered && buttonHighlightedImage != null) ? buttonHighlightedImage : buttonImage;

        if (buttonImg != null && !buttonImg.isError()) {
            // ���ư�ťͼƬ
            gc.drawImage(buttonImg, buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        } else {
            // ���ˣ����ƴ�ɫ��ť����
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

        // �������֣�ʼ���ڰ�ť�ϲ㣩
        if (isHovered) {
            gc.setFill(Color.rgb(255, 220, 100)); // ������ɫ
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 22));
        } else {
            gc.setFill(Color.rgb(220, 220, 240)); // ��ͨ��ɫ
            gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 20));
        }
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, centerX, y + 7);
    }

    /**
     * ��ȡ�����ͣ���ڵĲ˵�������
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
        return -1; // δ��ͣ���κβ˵�����
    }

    /**
     * �����˵�ѡ��
     */
    private void handleMenuSelection(int index) {
        String selectedOption = menuOptions[index];
        System.out.println("��ѡ��: " + selectedOption);

        switch (index) {
            case 0:
                System.out.println("��������ģʽ...");
                CharacterSelectionScene(1);
                break;
            case 1:
                System.out.println("����˫��ģʽ...");
                CharacterSelectionScene(2);
                break;
            case 2:
                System.out.println("�����ý���...");
                showSettingsPanel = true;
                // timer.start(); // ���ֶ�����������Ⱦ�������
                break;
            case 3:
                System.out.println("�˳���Ϸ...");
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
     * �����ĽǷ���װ����������ǿ���ظУ�
     * ÿ��������Ƽ��η���ͼ��
     */
    private void drawRuneCorners(GraphicsContext gc) {
        double margin = 25;
        double runeLen = 70;
        double innerLen = 40;
        gc.setStroke(Color.rgb(130, 80, 180, 0.5));
        gc.setLineWidth(1.5);

        // ���Ͻ�
        double[][] corners = {
                { margin, margin }, // ����
                { CANVAS_WIDTH - margin, margin }, // ����
                { margin, CANVAS_HEIGHT - margin }, // ����
                { CANVAS_WIDTH - margin, CANVAS_HEIGHT - margin } // ����
        };

        for (int i = 0; i < 4; i++) {
            double cx = corners[i][0];
            double cy = corners[i][1];
            double dx = (i == 0 || i == 2) ? 1 : -1;
            double dy = (i < 2) ? 1 : -1;

            // ���L����
            gc.strokeLine(cx, cy + dy * runeLen, cx, cy);
            gc.strokeLine(cx, cy, cx + dx * runeLen, cy);

            // �ڲ��L���ߣ�����ƫ�ƣ�
            double off = 12;
            gc.setStroke(Color.rgb(160, 100, 200, 0.35));
            gc.setLineWidth(1);
            gc.strokeLine(cx + dx * off, cy + dy * (off + innerLen), cx + dx * off, cy + dy * off);
            gc.strokeLine(cx + dx * off, cy + dy * off, cx + dx * (off + innerLen), cy + dy * off);

            // ����СԲ��/���ĵ�
            gc.setFill(Color.rgb(150, 90, 190, 0.4));
            gc.fillOval(cx + dx * 3, cy + dy * 3, 6, 6);

            // �ָ���ɫ
            gc.setStroke(Color.rgb(130, 80, 180, 0.5));
            gc.setLineWidth(1.5);
        }
    }

    /**
     * ����������Χװ��
     */
    private void drawSpiderWeb(GraphicsContext gc, double cx, double cy, double radius) {
        int spokes = 18;
        int rings = 6;

        gc.setStroke(Color.rgb(140, 100, 170, 0.3));
        gc.setLineWidth(2);

        // ����״˿�ߣ���������������չ����
        for (int i = 0; i < spokes; i++) {
            double angle = Math.PI * (0.15 + 0.7 * i / (spokes - 1));
            double endX = cx + radius * Math.cos(angle);
            double endY = cy + radius * Math.sin(angle);
            gc.strokeLine(cx, cy, endX, endY);
        }

        // ͬ�Ļ�����΢Сƫ��ģ����Ȼ������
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

        // С֩��װ��
        drawSpider(gc, cx + 15, cy + radius * 0.25);
    }

    /**
     * ����360��Բ�������������û���������֩�룩
     * 
     * @param cx     ����X
     * @param cy     ����Y
     * @param radius �뾶
     * @param rings  ͬ�Ļ���
     */
    private void drawFullSpiderWeb(GraphicsContext gc, double cx, double cy, double radius, int rings) {
        int spokes = 18;

        gc.setStroke(Color.rgb(140, 100, 170, 0.3));
        gc.setLineWidth(2);

        // ����״˿�ߣ�0~360�ȣ�
        for (int i = 0; i < spokes; i++) {
            double angle = 2 * Math.PI * i / spokes;
            double endX = cx + radius * Math.cos(angle);
            double endY = cy + radius * Math.sin(angle);
            gc.strokeLine(cx, cy, endX, endY);
        }

        // ͬ�Ļ�����΢Сƫ��ģ����Ȼ�У�
        for (int r = 1; r <= rings; r++) { // rings: ��������
            double ringRadius = radius * r / rings; // radius: ���뾶
            gc.beginPath();
            for (int i = 0; i <= spokes; i++) { // spokes: ����/�ֶ�����
                double angle = 2 * Math.PI * i / spokes; // ��ǰ�Ƕ�
                double wobble = (i % 5 == 0) ? 5 : -5; // wobble: ��ǰƫ����
                double px = cx + (ringRadius + wobble) * Math.cos(angle); // ����X����
                double py = cy + (ringRadius + wobble) * Math.sin(angle); // ����Y����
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
     * ����С֩��
     */
    private void drawSpider(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.rgb(160, 120, 190, 0.25));

        // ����
        gc.fillOval(x - 3, y - 4, 6, 8);
        // ͷ��
        gc.fillOval(x - 3, y - 4 - 5, 6, 5);

        // �ȣ�4�ԣ�
        gc.setStroke(Color.rgb(160, 120, 190, 0.2));
        gc.setLineWidth(2);
        for (int i = 0; i < 4; i++) {
            double legOffset = (i - 1.5) * 3;
            gc.strokeLine(x - 3, y + legOffset, x - 3 - 10, y + legOffset - 5);
            gc.strokeLine(x + 3, y + legOffset, x + 3 + 10, y + legOffset - 5);
        }
    }

    /**
     * �������½��罻���ܰ�ť��Github / Bվ / �������ӣ�
     */
    private void drawSocialButtons(GraphicsContext gc) {
        double startX = 20;
        double startY = CANVAS_HEIGHT - SOCIAL_BUTTON_SIZE - 30;
        Image[] icons = { iconGithub, iconBilibili, iconLink };

        for (int i = 0; i < 3; i++) {
            double bx = startX + i * (SOCIAL_BUTTON_SIZE + SOCIAL_BUTTON_SPACING);
            boolean isHovered = (getHoveredSocialButtonIndex(mouseX, mouseY) == i);

            // ���Ʒ��ΰ�ť����ͣʱ������
            Image btnImg = (isHovered && squareButtonHighlightedImage != null)
                    ? squareButtonHighlightedImage
                    : squareButtonImage;
            if (btnImg != null && !btnImg.isError()) {
                gc.drawImage(btnImg, bx, startY, SOCIAL_BUTTON_SIZE, SOCIAL_BUTTON_SIZE);
            } else {
                // ���ˣ���ɫ����
                gc.setFill(isHovered ? Color.rgb(80, 100, 140) : Color.rgb(50, 50, 70));
                gc.fillRoundRect(bx, startY, SOCIAL_BUTTON_SIZE, SOCIAL_BUTTON_SIZE, 8, 8);
                gc.setStroke(isHovered ? Color.rgb(120, 160, 200) : Color.rgb(80, 80, 100));
                gc.setLineWidth(1.5);
                gc.strokeRoundRect(bx, startY, SOCIAL_BUTTON_SIZE, SOCIAL_BUTTON_SIZE, 8, 8);
            }

            // ����ͼ�꣨�������ţ�
            Image icon = icons[i];
            if (icon != null && !icon.isError()) {
                double iconX = bx + (SOCIAL_BUTTON_SIZE - ICON_SIZE) / 2;
                double iconY = startY + (SOCIAL_BUTTON_SIZE - ICON_SIZE) / 2;
                gc.drawImage(icon, iconX, iconY, ICON_SIZE, ICON_SIZE);
            }
        }
    }

    /**
     * ����ģ̬�ı�����Ļ���룩
     */
    private void drawModalDialog(GraphicsContext gc) {
        // ��͸������
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // �ı��򱳾�
        double boxX = (CANVAS_WIDTH - MODAL_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - MODAL_BOX_HEIGHT) / 2;

        gc.setFill(Color.rgb(25, 28, 38));
        gc.fillRoundRect(boxX, boxY, MODAL_BOX_WIDTH, MODAL_BOX_HEIGHT, 15, 15);

        // �߿�
        gc.setStroke(Color.rgb(80, 130, 180));
        gc.setLineWidth(2);
        gc.strokeRoundRect(boxX, boxY, MODAL_BOX_WIDTH, MODAL_BOX_HEIGHT, 15, 15);

        // �رհ�ť�����ϽǺ�棩
        double closeX = boxX + MODAL_BOX_WIDTH - CLOSE_BTN_SIZE - 10;
        double closeY = boxY + 10;

        // �رհ�ť����
        gc.setFill(Color.rgb(220, 60, 60));
        gc.fillOval(closeX, closeY, CLOSE_BTN_SIZE, CLOSE_BTN_SIZE);
        boolean closeHovered = isClickOnModalClose(mouseX, mouseY);
        if (closeHovered) {
            gc.setFill(Color.rgb(255, 90, 90));
            gc.fillOval(closeX, closeY, CLOSE_BTN_SIZE, CLOSE_BTN_SIZE);
        }
        // X ����
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeLine(closeX + 6, closeY + 6, closeX + CLOSE_BTN_SIZE - 6, closeY + CLOSE_BTN_SIZE - 6);
        gc.strokeLine(closeX + CLOSE_BTN_SIZE - 6, closeY + 6, closeX + 6, closeY + CLOSE_BTN_SIZE - 6);

        // ����
        gc.setFill(Color.rgb(100, 150, 200));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 24));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("��ʾ", CANVAS_WIDTH / 2, boxY + 50);

        // �ָ���
        gc.setStroke(Color.rgb(60, 80, 110));
        gc.setLineWidth(1);
        gc.strokeLine(boxX + 40, boxY + 65, boxX + MODAL_BOX_WIDTH - 40, boxY + 65);

        // ��������
        gc.setFill(Color.rgb(210, 215, 225));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 22));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("����������δ���ߣ������ڴ���", CANVAS_WIDTH / 2, boxY + MODAL_BOX_HEIGHT / 2);

        // �ײ���ʾ
        gc.setFill(Color.rgb(130, 135, 145));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 14));
        gc.fillText("�� ESC �������Ͻ� X �ر�", CANVAS_WIDTH / 2, boxY + MODAL_BOX_HEIGHT - 35);
    }

    /**
     * ��ȡ�����ͣ���罻��ť������0=Github, 1=Bվ, 2=Link��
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
     * ������Ƿ���ģ̬��رհ�ť��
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
     * �����罻��ť���
     */
    private void handleSocialButtonClick(int index) {
        switch (index) {
            case 0: // Github
                openUrl("https://github.com/stevemosesss");
                break;
            case 1: // Bվ
                openUrl("https://space.bilibili.com/99769909");
                break;
            case 2: // �������� -> ��ʾģ̬��
                showModalDialog = true;
                break;
        }
    }

    /**
     * ��URL����ƽ̨��
     */
    private void openUrl(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            System.err.println("[Menu] �������ʧ��: " + url);
            try {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
            } catch (Exception e2) {
                System.err.println("[Menu] ���˴�Ҳʧ��: " + url);
            }
        }
    }

    // ==================== ������� ====================

    private static final double SETTINGS_BOX_WIDTH = 680;
    private static final double SETTINGS_BOX_HEIGHT = 420;
    private static final double SETTINGS_CLOSE_SIZE = 26;
    private static final double ARROW_BTN_W = 28;
    private static final double ARROW_BTN_H = 32;

    // ��ͷ��ťʵʱ���꣨��������ײ��⹲�ã�ȷ��һ�£�
    private double volArrowL_X, volArrowL_Y; // �������ͷ
    private double volArrowR_X, volArrowR_Y; // �����Ҽ�ͷ
    private double partArrowL_X, partArrowL_Y; // �������ͷ
    private double partArrowR_X, partArrowR_Y; // �����Ҽ�ͷ

    /**
     * ����������壨��Ļ���룩
     * ���֣�ÿ�� [��ǩ] [<] [>] ---------- [ֵ�ı�(����)]
     */
    private void drawSettingsPanel(GraphicsContext gc) {
        // ��͸������
        gc.setFill(Color.rgb(0, 0, 0, 0.72));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // ��屳��
        double boxX = (CANVAS_WIDTH - SETTINGS_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - SETTINGS_BOX_HEIGHT) / 2;

        gc.setFill(Color.rgb(22, 20, 35));
        gc.fillRoundRect(boxX, boxY, SETTINGS_BOX_WIDTH, SETTINGS_BOX_HEIGHT, 16, 16);

        // �߿򣨰��ϣ�
        gc.setStroke(Color.rgb(110, 65, 160));
        gc.setLineWidth(2);
        gc.strokeRoundRect(boxX, boxY, SETTINGS_BOX_WIDTH, SETTINGS_BOX_HEIGHT, 16, 16);

        // �ڲ��߿�װ��
        gc.setStroke(Color.rgb(90, 55, 140, 0.4));
        gc.setLineWidth(1);
        gc.strokeRoundRect(boxX + 8, boxY + 8, SETTINGS_BOX_WIDTH - 16, SETTINGS_BOX_HEIGHT - 16, 12, 12);

        // ====== �رհ�ť�����Ͻǣ� ======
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

        // ====== ���� ======
        gc.setFill(Color.rgb(180, 140, 220));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 26));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("�� ��", CANVAS_WIDTH / 2, boxY + 52);

        // �ָ���
        gc.setStroke(Color.rgb(75, 50, 115));
        gc.setLineWidth(1);
        gc.strokeLine(boxX + 40, boxY + 68, boxX + SETTINGS_BOX_WIDTH - 40, boxY + 68);

        // ---- �в��ֳ��� ----
        final double labelX = boxX + 50;
        final double arrowGroupX = boxX + 170;
        final double arrowGap = ARROW_BTN_W + 6;
        final double valueRightX = boxX + SETTINGS_BOX_WIDTH - 60;
        final double rowH = 44;

        // ====== ���������� ======
        double row1Y = boxY + 110;

        // ��ǩ
        gc.setFill(Color.rgb(200, 195, 215));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("��  ��", labelX, row1Y + rowH / 2 + 6);

        // ���ͷ < ������ť�飩
        volArrowL_X = arrowGroupX;
        volArrowL_Y = row1Y + 4;
        drawArrowButton(gc, volArrowL_X, volArrowL_Y, true,
                isPointInRect(mouseX, mouseY, volArrowL_X, volArrowL_Y));

        // �Ҽ�ͷ > ���������ͷ��
        volArrowR_X = arrowGroupX + arrowGap;
        volArrowR_Y = row1Y + 4;
        drawArrowButton(gc, volArrowR_X, volArrowR_Y, false,
                isPointInRect(mouseX, mouseY, volArrowR_X, volArrowR_Y));

        // ֵ�ı������Ҷ��룩
        gc.setFill(Color.rgb(100, 230, 150));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 19));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText(VOLUME_OPTIONS[volumeIndex], valueRightX, row1Y + rowH / 2 + 6);

        // ����������������м�հף�
        double barX = arrowGroupX + arrowGap + ARROW_BTN_W + 15;
        double barW = valueRightX - getTextWidth(VOLUME_OPTIONS[volumeIndex]) - 10 - barX;
        if (barW > 40) {
            double barH = 8, barCY = row1Y + rowH / 2 - barH / 2;
            gc.setFill(Color.rgb(45, 42, 62));
            gc.fillRoundRect(barX, barCY, barW, barH, 4, 4);
            gc.setFill(Color.rgb(80, 190, 130));
            gc.fillRoundRect(barX, barCY, barW * (volumeIndex / 5.0), barH, 4, 4);
        }

        // �ָ���
        gc.setStroke(Color.rgb(60, 42, 95, 0.5));
        gc.setLineWidth(1);
        gc.strokeLine(labelX, row1Y + rowH + 8, boxX + SETTINGS_BOX_WIDTH - 50, row1Y + rowH + 8);

        // ====== ������Ч������ ======
        double row2Y = row1Y + rowH + 24;

        // ��ǩ
        gc.setFill(Color.rgb(200, 195, 215));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("������Ч", labelX, row2Y + rowH / 2 + 6);

        // ���ͷ <
        partArrowL_X = arrowGroupX;
        partArrowL_Y = row2Y + 4;
        drawArrowButton(gc, partArrowL_X, partArrowL_Y, true,
                isPointInRect(mouseX, mouseY, partArrowL_X, partArrowL_Y));

        // �Ҽ�ͷ >
        partArrowR_X = arrowGroupX + arrowGap;
        partArrowR_Y = row2Y + 4;
        drawArrowButton(gc, partArrowR_X, partArrowR_Y, false,
                isPointInRect(mouseX, mouseY, partArrowR_X, partArrowR_Y));

        // ֵ�ı������Ҷ��룩
        gc.setFill(Color.rgb(120, 195, 245));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 17));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText(PARTICLE_OPTIONS[particleIndex], valueRightX, row2Y + rowH / 2 + 6);

        // �ײ���ʾ
        gc.setFill(Color.rgb(110, 108, 128));
        gc.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 13));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("����������ǵ��� | �� ESC �������Ͻ� X �˳�",
                CANVAS_WIDTH / 2, boxY + SETTINGS_BOX_HEIGHT - 28);
    }

    /**
     * �������Ǽ�ͷ��ť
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
        // ���Ƿ���
        gc.setFill(hovered ? Color.rgb(220, 190, 255) : Color.rgb(170, 158, 200));
        double cx = x + ARROW_BTN_W / 2;
        double cy = y + ARROW_BTN_H / 2;
        double triSize = 7;

        if (isLeft) {
            // < ����
            gc.fillPolygon(
                    new double[] { cx + triSize, cx - triSize, cx + triSize }, // X��������
                    new double[] { cy - triSize, cy, cy + triSize }, // Y��������
                    3 // ��������
            );
        } else {
            // > ����
            gc.fillPolygon(
                    new double[] { cx - triSize, cx + triSize, cx - triSize }, // X��������
                    new double[] { cy - triSize, cy, cy + triSize }, // Y��������
                    3 // ��������
            );
        }
        gc.restore();
    }

    /**
     * ������������ڵ��������ʹ�ù������������ȷ���������=��Ⱦ���Σ�
     */
    private void handleSettingsPanelClick(double mx, double my) {
        // �رհ�ť
        if (isClickOnSettingsClose(mx, my)) {
            showSettingsPanel = false;
            return;
        }
        // �������ͷ
        if (isPointInRect(mx, my, volArrowL_X, volArrowL_Y)) {
            volumeIndex = Math.max(0, volumeIndex - 1);
            System.out.println("[Settings] ����: " + VOLUME_OPTIONS[volumeIndex]);
            return;
        }
        // �����Ҽ�ͷ
        if (isPointInRect(mx, my, volArrowR_X, volArrowR_Y)) {
            volumeIndex = Math.min(VOLUME_OPTIONS.length - 1, volumeIndex + 1);
            System.out.println("[Settings] ����: " + VOLUME_OPTIONS[volumeIndex]);
            return;
        }
        // �������ͷ
        if (isPointInRect(mx, my, partArrowL_X, partArrowL_Y)) {
            particleIndex = Math.max(0, particleIndex - 1);
            System.out.println("[Settings] ������Ч: " + PARTICLE_OPTIONS[particleIndex]);
            return;
        }
        // �����Ҽ�ͷ
        if (isPointInRect(mx, my, partArrowR_X, partArrowR_Y)) {
            particleIndex = Math.min(PARTICLE_OPTIONS.length - 1, particleIndex + 1);
            System.out.println("[Settings] ������Ч: " + PARTICLE_OPTIONS[particleIndex]);
            return;
        }
    }

    /** ͨ�õ��ھ����ڼ�⣨�� drawArrowButton ��Ⱦ�� ARROW_BTN_W x ARROW_BTN_H ������ȫһ�£� */
    private boolean isPointInRect(double px, double py, double rectX, double rectY) {
        return px >= rectX && px <= rectX + ARROW_BTN_W &&
                py >= rectY && py <= rectY + ARROW_BTN_H;
    }

    /** �������رհ�ť���� */
    private boolean isClickOnSettingsClose(double mx, double my) {
        double boxX = (CANVAS_WIDTH - SETTINGS_BOX_WIDTH) / 2;
        double boxY = (CANVAS_HEIGHT - SETTINGS_BOX_HEIGHT) / 2;
        double closeX = boxX + SETTINGS_BOX_WIDTH - SETTINGS_CLOSE_SIZE - 12;
        double closeY = boxY + 12;
        return mx >= closeX && mx <= closeX + SETTINGS_CLOSE_SIZE &&
                my >= closeY && my <= closeY + SETTINGS_CLOSE_SIZE;
    }

    /** �������ֿ��� */
    private double getTextWidth(String text) {
        // ����Լÿ��15px��Ӣ��/����Լ9px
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
