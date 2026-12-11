package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Room;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * 根据房间描述加载房间图片。
 *
 * <p>图片放在 {@code src/main/resources/images/rooms/} 下。
 * 如果对应图片不存在，则生成一个深色占位图。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public final class RoomImages
{
    /** 插图宽度。 */
    private static final int WIDTH = 320;

    /** 插图高度。 */
    private static final int HEIGHT = 180;

    /** 房间描述到图片文件名的映射。 */
    private static final Map<String, String> FILES = Map.of(
            "outside the main entrance of the university", "outside.png",
            "in a lecture theater", "theater.png",
            "in the campus pub", "pub.png",
            "in a computing lab", "lab.png",
            "in the computing admin office", "office.png",
            "in a mysterious portal room", "portal.png");

    private RoomImages()
    {
    }

    /**
     * 加载房间插图。
     *
     * @param room 房间
     * @return 图片或占位图
     */
    public static ImageIcon load(Room room)
    {
        Image image = loadImage(room);
        return new ImageIcon(
                image.getScaledInstance(WIDTH, HEIGHT, Image.SCALE_SMOOTH));
    }

    /**
     * 加载房间原始图片，供可缩放图片面板使用。
     *
     * @param room 房间
     * @return 原始图片或占位图
     */
    public static Image loadImage(Room room)
    {
        String file = FILES.get(room.getShortDescription());

        if (file != null) {
            try (InputStream input = RoomImages.class.getResourceAsStream(
                    "/images/rooms/" + file)) {
                if (input != null) {
                    Image image = ImageIO.read(input);
                    if (image != null) {
                        return image;
                    }
                }
            }
            catch (IOException ignored) {
                // 图片读取失败时使用占位图。
            }
        }

        return createPlaceholder(room);
    }

    private static Image createPlaceholder(Room room)
    {
        BufferedImage image = new BufferedImage(
                WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();

        try {
            graphics.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(45, 45, 45));
            graphics.fillRoundRect(0, 0, WIDTH, HEIGHT, 18, 18);
            graphics.setColor(new Color(70, 70, 70));
            graphics.drawRoundRect(1, 1, WIDTH - 2, HEIGHT - 2, 18, 18);

            String text = "NO IMAGE";
            graphics.setColor(new Color(180, 180, 180));
            graphics.setFont(new Font("SansSerif", Font.PLAIN, 14));

            int textWidth = graphics.getFontMetrics().stringWidth(text);
            int textHeight = graphics.getFontMetrics().getAscent();
            graphics.drawString(
                    text,
                    (WIDTH - textWidth) / 2,
                    (HEIGHT + textHeight) / 2);
        }
        finally {
            graphics.dispose();
        }

        return image;
    }
}
