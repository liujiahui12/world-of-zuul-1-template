package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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
import javax.swing.SwingUtilities;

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

    /** 玩家背包。 */
    private final JTextArea inventoryArea = new JTextArea(6, 20);

    /** 负重状态。 */
    private final JLabel weightLabel = new JLabel();

    /** 出口按钮容器。 */
    private final JPanel exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

    /** 房间物品操作按钮。 */
    private final JPanel roomItemButtons = new JPanel();

    /** 背包物品操作按钮。 */
    private final JPanel inventoryButtons = new JPanel();

    /** 游戏 IO。 */
    private final SwingGameIO io;

    /** 游戏实例。 */
    private final Game game;

    /** 当前房间插图。 */
    private final RoomImagePanel roomImage = new RoomImagePanel();

    /**
     * 创建并启动图形界面。
     */
    public GameWindow()
    {
        super("World of Zuul");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 580);
        setMinimumSize(new Dimension(900, 540));
        setLocation(50, 50);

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
        split.setResizeWeight(0.45);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        bottom.add(createActions(), BorderLayout.NORTH);
        bottom.add(createEntry(), BorderLayout.CENTER);

        add(split, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
        input.requestFocusInWindow();
        refreshStatus();

        SwingUtilities.invokeLater(() -> split.setDividerLocation(0.45));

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
        roomLabel.setPreferredSize(new Dimension(320, 24));
        roomLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        inventoryArea.setEditable(false);
        inventoryArea.setLineWrap(true);
        inventoryArea.setWrapStyleWord(true);
        inventoryArea.setBackground(new Color(36, 36, 36));
        inventoryArea.setForeground(new Color(220, 220, 220));

        weightLabel.setForeground(new Color(220, 220, 220));

        exitsPanel.setOpaque(true);
        exitsPanel.setBackground(new Color(24, 24, 24));

        roomImage.setBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70)));
        roomImage.setAlignmentX(Component.LEFT_ALIGNMENT);

        roomItemButtons.setLayout(new BoxLayout(roomItemButtons, BoxLayout.Y_AXIS));
        roomItemButtons.setOpaque(false);
        inventoryButtons.setLayout(new BoxLayout(inventoryButtons, BoxLayout.Y_AXIS));
        inventoryButtons.setOpaque(false);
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
        JPanel sidebar = new JPanel(new BorderLayout(0, 8));
        sidebar.setPreferredSize(new Dimension(520, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.setBackground(new Color(24, 24, 24));

        roomImage.setPreferredSize(new Dimension(500, 281));
        sidebar.add(roomImage, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        roomLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(roomLabel);
        info.add(Box.createVerticalStrut(8));

        JLabel exitsLabel = new JLabel("Exits");
        exitsLabel.setForeground(new Color(230, 230, 230));
        exitsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(exitsLabel);

        exitsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(exitsPanel);

        info.add(Box.createVerticalStrut(10));
        JLabel itemsLabel = new JLabel("Items here");
        itemsLabel.setForeground(new Color(230, 230, 230));
        itemsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(itemsLabel);

        roomItemButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(roomItemButtons);

        info.add(Box.createVerticalStrut(10));
        weightLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(weightLabel);

        info.add(Box.createVerticalStrut(10));
        JLabel inventoryLabel = new JLabel("Inventory");
        inventoryLabel.setForeground(new Color(230, 230, 230));
        inventoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(inventoryLabel);

        JScrollPane inventoryScroll = new JScrollPane(inventoryArea);
        inventoryScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        inventoryScroll.setPreferredSize(new Dimension(500, 110));
        inventoryScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        info.add(inventoryScroll);

        inventoryButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(inventoryButtons);

        JScrollPane infoScroll = new JScrollPane(info);
        infoScroll.setBorder(null);
        infoScroll.getViewport().setBackground(new Color(24, 24, 24));
        infoScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.add(infoScroll, BorderLayout.CENTER);

        sidebar.addComponentListener(new ComponentAdapter()
        {
            @Override
            public void componentResized(ComponentEvent event)
            {
                int width = sidebar.getWidth();

                if (width <= 0) {
                    return;
                }

                int height = (int) Math.round(width * 9.0 / 16.0);
                Dimension size = new Dimension(width, height);

                if (!size.equals(roomImage.getPreferredSize())) {
                    roomImage.setPreferredSize(size);
                    roomImage.revalidate();
                }
            }
        });

        return sidebar;
    }

    private JPanel createActions()
    {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);
        actions.add(commandButton("Look", "look"));
        actions.add(commandButton("Items", "items"));
        actions.add(commandButton("Map", "map"));
        actions.add(commandButton("Help", "help"));
        actions.add(commandButton("Quit", "quit"));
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
        roomImage.setImage(RoomImages.loadImage(room));
        inventoryArea.setText(formatItems(player.getInventory()));
        weightLabel.setText("Carried: " + player.getTotalWeight()
                + " / " + player.getMaxWeight() + " kg");

        exitsPanel.removeAll();
        for (String direction : room.getExitDirections()) {
            JButton button = new JButton(direction);
            button.addActionListener(e -> io.submit("go " + direction));
            exitsPanel.add(button);
        }

        JButton back = new JButton("Back");
        back.addActionListener(e -> io.submit("back"));
        exitsPanel.add(back);

        exitsPanel.revalidate();
        exitsPanel.repaint();

        refreshItemButtons(roomItemButtons, room.getItems(), true);
        refreshItemButtons(inventoryButtons, player.getInventory(), false);
    }

    private void refreshItemButtons(
            JPanel panel, Collection<Item> items, boolean roomItems)
    {
        panel.removeAll();

        if (items.isEmpty()) {
            JLabel empty = new JLabel("(none)");
            empty.setForeground(new Color(180, 180, 180));
            panel.add(empty);
        }
        else {
            for (Item item : items) {
                JPanel row;

                if (roomItems) {
                    row = itemRow(item,
                            new String[]{"Take"},
                            new String[]{"take " + item.getName()});
                }
                else if ("cookie".equals(item.getName())) {
                    row = itemRow(item,
                            new String[]{"Drop", "Eat"},
                            new String[]{"drop " + item.getName(),
                                    "eat " + item.getName()});
                }
                else {
                    row = itemRow(item,
                            new String[]{"Drop"},
                            new String[]{"drop " + item.getName()});
                }

                panel.add(row);
            }
        }

        panel.revalidate();
        panel.repaint();
    }

    private JPanel itemRow(Item item, String[] labels, String[] commands)
    {
        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel label = new JLabel(item.getName()
                + " (" + item.getWeight() + " kg)");
        label.setForeground(new Color(220, 220, 220));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        buttons.setOpaque(false);

        for (int i = 0; i < labels.length; i++) {
            JButton button = new JButton(labels[i]);
            button.setMargin(new Insets(2, 8, 2, 8));
            String command = commands[i];
            button.addActionListener(e -> io.submit(command));
            buttons.add(button);
        }

        row.add(label, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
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
