package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * World of Zuul 的 Swing 图形窗口。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class GameWindow extends JFrame
{
    /** 游戏输出区域。 */
    private final JTextArea output = new JTextArea();

    /** 命令输入框。 */
    private final JTextField input = new JTextField();

    /** 游戏 IO。 */
    private final SwingGameIO io;

    /**
     * 创建并启动图形界面。
     */
    public GameWindow()
    {
        super("World of Zuul");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(null);

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font("Consolas", Font.PLAIN, 15));
        output.setBackground(new Color(30, 30, 30));
        output.setForeground(new Color(230, 230, 230));
        output.setCaretColor(Color.WHITE);

        input.setFont(new Font("Consolas", Font.PLAIN, 15));
        input.setBackground(new Color(45, 45, 45));
        input.setForeground(Color.WHITE);
        input.setCaretColor(Color.WHITE);
        input.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton send = new JButton("Send");
        send.addActionListener(e -> submit());
        input.addActionListener(e -> submit());

        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottom.add(input, BorderLayout.CENTER);
        bottom.add(send, BorderLayout.EAST);

        add(new JScrollPane(output), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        io = new SwingGameIO(output);
        Game game = new Game(io);

        setVisible(true);
        input.requestFocusInWindow();

        Thread gameThread = new Thread(game::play, "zuul-game");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    private void submit()
    {
        String command = input.getText().trim();

        if (command.isEmpty()) {
            return;
        }

        input.setText("");
        io.submit(command);
    }
}
