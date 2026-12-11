package cn.edu.whut.sept.zuul.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.Map;

import javax.swing.ImageIcon;

/**
 * 根据物品名称加载物品图标。
 *
 * <p>图标来自 Bootstrap Icons，放在
 * {@code src/main/resources/images/items/} 下。图标缺失时使用
 * 白色问号占位图。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public final class ItemImages
{
    /** 物品名称到图标文件名的映射。 */
    private static final Map<String, String> FILES = Map.of(
            "cookie", "cookie.png",
            "notebook", "notebook.png",
            "printer", "printer.png",
            "diploma", "diploma.png");

    private ItemImages()
    {
    }

    /**
     * 加载指定物品的图标。
     *
     * @param itemName 物品名称
     * @param size 图标边长
     * @return 缩放后的图标；找不到时返回占位图
     */
    public static ImageIcon load(String itemName, int size)
    {
        int iconSize = Math.max(1, size);
        String file = FILES.get(itemName);

        if (file != null) {
            URL resource = ItemImages.class.getResource(
                    "/images/items/" + file);

            if (resource != null) {
                Image image = new ImageIcon(resource).getImage();
                return new ImageIcon(image.getScaledInstance(
                        iconSize, iconSize, Image.SCALE_SMOOTH));
            }
        }

        return createPlaceholder(iconSize);
    }

    private static ImageIcon createPlaceholder(int size)
    {
        BufferedImage image = new BufferedImage(
                size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();

        try {
            graphics.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(180, 180, 180));
            graphics.setFont(new Font("SansSerif", Font.BOLD,
                    Math.max(10, size / 2)));
            graphics.drawString("?", size / 3, size * 2 / 3);
        }
        finally {
            graphics.dispose();
        }

        return new ImageIcon(image);
    }
}
