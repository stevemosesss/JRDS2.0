
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


public class GameBackground {
  // 存储对JavaFX GraphicsContext的引用
  private GraphicsContext gc;
  private Image backgroundImage;
  private double width;
  private double height;

  /**
   * 无参构造器（可选）- 用于延迟初始化
   */
  public GameBackground() {
    // 可以在后续通过setter方法设置gc
  }

  /**
   * 设置GraphicsContext（如果使用无参构造器）
   */
  public void setGraphicsContext(GraphicsContext gc, double width, double height) {
    this.gc = gc;
    this.width = width;
    this.height = height;
  }

  /**
   * 构造器 - 接收JavaFX的GraphicsContext和画布尺寸
   */
  public GameBackground(GraphicsContext gc, double width, double height) {
    this.gc = gc;
    this.width = width;
    this.height = height;
  }

  public void loadResources(GraphicsContext gc, double width, double height) {
    try {
      // 加载背景图片
      // backgroundImage = new Image(getClass().getResourceAsStream("bgi.jpg"));

      // 可以加载多个图片资源
      // playerImage = new
      // Image(getClass().getResourceAsStream("/images/player.png"));
      // enemyImage = new Image(getClass().getResourceAsStream("/images/enemy.png"));

    } catch (NullPointerException e) {
      System.err.println("资源文件未找到！请检查路径。");
      System.err.println("当前类路径: " + getClass().getResource("."));
    } catch (Exception e) {
      System.err.println("加载资源时发生错误: " + e.getMessage());
    }
  }

  public void renderBackground() {
    // 清除画布
    gc.clearRect(0, 0, width, height);
    if (gc == null) {
      throw new IllegalStateException("GraphicsContext未初始化！请先调用setGraphicsContext()");
    }
    if (backgroundImage != null) {
      // 绘制背景（居中，不拉伸）
      // double x = (width - backgroundImage.getWidth()) / 2;
      // double y = (height - backgroundImage.getHeight()) / 2;
      // this.drawImage(backgroundImage, x, y);

      // 或者拉伸填充整个画布
      // this.drawImage(backgroundImage, 0, 0, width, height);
    } else {
      // 绘制备用背景（渐变）
      gc.setFill(javafx.scene.paint.Color.rgb(40, 44, 52));
      gc.fillRect(0, 0, width, height);

      // 添加网格线//(startX, startY, endX, endY);
      gc.setStroke(javafx.scene.paint.Color.rgb(86, 90, 99));
      gc.setLineWidth(1);
      for (int i = 0; i < width; i += 50) {
        gc.strokeLine(i, 0, i, height);
      }
      for (int i = 0; i < height; i += 50) {
        gc.strokeLine(0, i, width, i);
      }
      // // GraphicsContext绘制方形
      // this.setStroke(javafx.scene.paint.Color.rgb(245,245,245));
      // this.setLineWidth(25);
      // for (int i = 0; i < width; i += 50) {
      // this.strokeLine(0, 0, i, 50);
      // }
    }
  }
}

/*
 * Background类：
 * 属性：
 * - Image backgroundImage （可以为null）
 * 方法：
 * - 构造方法1：传入图片路径，加载图片
 * - 构造方法2：无参，使用默认背景（即绘制网格）
 * - renderBackground(GraphicsContext this, double width, double
 * height)：绘制背景。如果有背景图片，则绘制图片（拉伸到整个画布）；否则，绘制默认的网格背景（包括一圈25*25的灰边白底小方格）
 * 
 */