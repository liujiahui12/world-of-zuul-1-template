package cn.edu.whut.sept.zuul.ui;

import javax.swing.SwingUtilities;

/**
 * 图形界面入口。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public final class GuiMain
{
    private GuiMain()
    {
    }

    /**
     * 启动 Swing 图形界面。
     *
     * @param args 命令行参数，当前未使用
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new GameWindow());
    }
}
