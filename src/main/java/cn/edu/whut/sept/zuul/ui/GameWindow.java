package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Collection;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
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

    /** 当前房间名称。 */
    private final JLabel roomLabel = new JLabel("Current room");

    /** 当前房间物品。 */
    private final JTextArea roomInfo = new JTextArea(7, 20);

    /** 玩家背包。 */
    private final JTextArea inventoryArea = new JTextArea(7, 20);

    /** 负重状态。 */
    private final JLabel weightLabel = new JLabel();

    /** 出口按钮容器。 */
    private final JPanel exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

    /** 游戏 IO。 */
    private final SwingGameIO io;

    /** 游戏实例。 */
    private final Game game;

    /** 当前房间插图。 */
    private final JLabel roomImage = new JLabel();

    /**
     * 创建并启动图形界面。
     */
    public GameWindow()
    {
        super("World of Zuul");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        configureOutput();
        configureSidebar();
        configureInput();

        io = new SwingGameIO(output, this::refreshStatus);
        game = new Game(io);

        JScrollPane outputScroll = new JScrollPane(output);
        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                outputScroll,
                createSidebar());
        split.setResizeWeight(0.72);
        split.setDividerLocation(760);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        bottom.add(createActions(), BorderLayout.NORTH);
        bottom.add(createEntry(), BorderLayout.CENTER);

        add(split, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
        input.requestFocusInWindow();
        refreshStatus();

        Thread gameThread = new Thread(game::play, "zuul-game");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    private void configureOutput()
    {
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font("Consolas", Font.PLAIN, 15));
        output.setBackground(new Color(30, 30, 30));
        output.setForeground(new Color(230, 230, 230));
        output.setCaretColor(Color.WHITE);
    }

    private void configureSidebar()
    {
        roomLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        roomLabel.setForeground(new Color(230, 230, 230));

        roomInfo.setEditable(false);
        roomInfo.setLineWrap(true);
        roomInfo.setWrapStyleWord(true);
        roomInfo.setBackground(new Color(36, 36, 36));
        roomInfo.setForeground(new Color(220, 220, 220));

        inventoryArea.setEditable(false);
        inventoryArea.setLineWrap(true);
        inventoryArea.setWrapStyleWord(true);
        inventoryArea.setBackground(new Color(36, 36, 36));
        inventoryArea.setForeground(new Color(220, 220, 220));

        weightLabel.setForeground(new Color(220, 220, 220));

        exitsPanel.setOpaque(true);
        exitsPanel.setBackground(new Color(24, 24, 24));
    }

    private void configureInput()
    {
        input.setFont(new Font("Consolas", Font.PLAIN, 15));
        input.setBackground(new Color(45, 45, 45));
        input.setForeground(Color.WHITE);
        input.setCaretColor(Color.WHITE);
        input.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        input.addActionListener(e -> submit());
    }

    private JPanel createSidebar()
    {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(300, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.setBackground(new Color(24, 24, 24));

        roomImage.setPreferredSize(new Dimension(280, 150));
        roomImage.setMinimumSize(new Dimension(280, 150));
        roomImage.setMaximumSize(new Dimension(280, 150));
        roomImage.setHorizontalAlignment(JLabel.CENTER);

        sidebar.add(roomImage);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(roomLabel);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(new JScrollPane(roomInfo));

        sidebar.add(Box.createVerticalStrut(10));
        JLabel exitsLabel = new JLabel("Exits");
        exitsLabel.setForeground(new Color(230, 230, 230));
        sidebar.add(exitsLabel);
        sidebar.add(exitsPanel);

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(weightLabel);

        sidebar.add(Box.createVerticalStrut(10));
        JLabel inventoryLabel = new JLabel("Inventory");
        inventoryLabel.setForeground(new Color(230, 230, 230));
        sidebar.add(inventoryLabel);
        sidebar.add(new JScrollPane(inventoryArea));

        return sidebar;
    }

    private JPanel createActions()
    {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);
        actions.add(commandButton("Look", "look"));
        actions.add(commandButton("Items", "items"));
        actions.add(commandButton("Map", "map"));
        actions.add(commandButton("Back", "back"));
        actions.add(commandButton("Help", "help"));
        return actions;
    }

    private JPanel createEntry()
    {
        JPanel entry = new JPanel(new BorderLayout(8, 0));
        entry.setOpaque(false);
        entry.add(input, BorderLayout.CENTER);
        entry.add(new JButton("Send"), BorderLayout.EAST);

        JButton send = (JButton) entry.getComponent(1);
        send.addActionListener(e -> submit());
        return entry;
    }

    private JButton commandButton(String label, String command)
    {
        JButton button = new JButton(label);
        button.addActionListener(e -> io.submit(command));
        return button;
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

    private void refreshStatus()
    {
        if (game == null) {
            return;
        }

        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        roomLabel.setText(room.getShortDescription());
        roomLabel.setToolTipText(room.getShortDescription());
        roomImage.setIcon(RoomImages.load(room));
        roomInfo.setText("Items here:\n" + formatItems(room.getItems()));
        inventoryArea.setText(formatItems(player.getInventory()));
        weightLabel.setText("Carried: " + player.getTotalWeight()
                + " / " + player.getMaxWeight() + " kg");

        exitsPanel.removeAll();
        for (String direction : room.getExitDirections()) {
            JButton button = new JButton(direction);
            button.addActionListener(e -> io.submit("go " + direction));
            exitsPanel.add(button);
        }

        exitsPanel.revalidate();
        exitsPanel.repaint();
    }

    private String formatItems(Collection<Item> items)
    {
        if (items.isEmpty()) {
            return "(none)";
        }

        StringBuilder text = new StringBuilder();
        for (Item item : items) {
            text.append("- ").append(item.getName())
                    .append(" (").append(item.getWeight()).append(" kg)\n");
        }
        return text.toString();
    }
}
