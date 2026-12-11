package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.edu.whut.sept.zuul.ui.ItemImages;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.Test;

class ItemImagesTest
{
    @Test
    void shouldLoadKnownItemIcon()
    {
        ImageIcon icon = ItemImages.load("cookie", 28);

        assertEquals(28, icon.getIconWidth());
        assertEquals(28, icon.getIconHeight());
    }

    @Test
    void shouldUsePlaceholderForUnknownItem()
    {
        ImageIcon icon = ItemImages.load("unknown", 28);

        assertEquals(28, icon.getIconWidth());
        assertEquals(28, icon.getIconHeight());
    }
}
