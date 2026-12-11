package cn.edu.whut.sept.zuul.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/**
 * 按比例缩放并居中绘制房间图片的面板。
 *
 * <p>图片不会被裁剪：窗口变小时会等比缩小，窗口变大时会在
 * 可用区域内尽量放大，四周保持深色背景。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class RoomImagePanel extends JPanel
{
    /** 当前房间图片。 */
    private Image image;

    /**
     * 创建一个空图片面板。
     */
    public RoomImagePanel()
    {
        setOpaque(true);
        setBackground(new Color(24, 24, 24));
    }

    /**
     * 设置要显示的图片。
     *
     * @param image 图片，可以为 {@code null}
     */
    public void setImage(Image image)
    {
        this.image = image;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics)
    {
        super.paintComponent(graphics);

        if (image == null) {
            return;
        }

        int imageWidth = image.getWidth(this);
        int imageHeight = image.getHeight(this);

        if (imageWidth <= 0 || imageHeight <= 0
                || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        double scale = Math.min(
                getWidth() / (double) imageWidth,
                getHeight() / (double) imageHeight);
        int drawWidth = (int) (imageWidth * scale);
        int drawHeight = (int) (imageHeight * scale);
        int x = (getWidth() - drawWidth) / 2;
        int y = (getHeight() - drawHeight) / 2;

        Graphics2D graphics2D = (Graphics2D) graphics.create();

        try {
            graphics2D.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics2D.drawImage(image, x, y, drawWidth, drawHeight, this);
        }
        finally {
            graphics2D.dispose();
        }
    }
}
