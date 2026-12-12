package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.GameSave;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import cn.edu.whut.sept.zuul.persistence.GameDatabase;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Collection;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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

    /** 当前玩家名。 */
    private final String username;

    /** 本地数据库；打开失败时为 {@code null}。 */
    private final GameDatabase database;

    /** 当前房间插图。 */
    private final RoomImagePanel roomImage = new RoomImagePanel();

    /**
     * 创建并启动图形界面。
     */
    public GameWindow()
    {
        super("World of Zuul");

        username = askUsername();
        database = openDatabase(username);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 580);
        setMinimumSize(new Dimension(900, 540));
        setLocation(50, 50);
        configureWindowIcon();
        applySavedWindowSize();

        configureOutput();
        configureSidebar();
        configureInput();

        io = new SwingGameIO(output, this::refreshStatus);
        game = new Game(io, username);

        JScrollPane outputScroll = new JScrollPane(output);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                outputScroll,
                createSidebar());
        split.setResizeWeight(1.0);
        split.addComponentListener(new ComponentAdapter()
        {
            @Override
            public void componentResized(ComponentEvent event)
            {
                adjustDivider(split);
            }
        });

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        bottom.add(createActions(), BorderLayout.NORTH);
        bottom.add(createEntry(), BorderLayout.CENTER);

        add(split, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
        input.requestFocusInWindow();
        refreshStatus();

        SwingUtilities.invokeLater(() -> adjustDivider(split));

        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent event)
            {
                saveWindowSize();
                closeDatabase();
            }
        });

        Thread gameThread = new Thread(game::play, "zuul-game");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    /**
     * 根据窗口宽度调整左右比例。
     *
     * <p>窗口较小时右侧保持足够宽度；窗口放大时右侧限制在
     * 820 像素，避免右侧信息区出现大片空白。</p>
     *
     * @param split 左右分隔面板
     */
    private void adjustDivider(JSplitPane split)
    {
        int total = split.getWidth();

        if (total <= 0) {
            return;
        }

        int rightWidth = Math.min(820,
                Math.max(520, (int) Math.round(total * 0.55)));
        split.setDividerLocation(total - rightWidth);
    }

    private void configureWindowIcon()
    {
        try (InputStream input = GameWindow.class.getResourceAsStream(
                "/images/app-icon.png")) {
            if (input != null) {
                setIconImage(ImageIO.read(input));
            }
        }
        catch (IOException ignored) {
            // 图标缺失时保留 Java 默认图标。
        }
    }

    private String askUsername()
    {
        String name = JOptionPane.showInputDialog(
                null,
                "请输入玩家名：",
                "World of Zuul",
                JOptionPane.QUESTION_MESSAGE);

        if (name == null || name.isBlank()) {
            return "Player";
        }

        return name.trim();
    }

    private GameDatabase openDatabase(String playerName)
    {
        try {
            GameDatabase opened = GameDatabase.defaultDatabase();
            opened.loginOrCreate(playerName);
            return opened;
        }
        catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "本地数据库打开失败，Save/Load 将不可用。\n"
                    + e.getMessage(),
                    "数据库错误",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void applySavedWindowSize()
    {
        if (database == null) {
            return;
        }

        try {
            String value = database.loadSetting(username, "window_size");

            if (value == null) {
                return;
            }

            String[] parts = value.split("x");

            if (parts.length == 2) {
                int width = Integer.parseInt(parts[0]);
                int height = Integer.parseInt(parts[1]);

                if (width >= 900 && height >= 540) {
                    setSize(width, height);
                }
            }
        }
        catch (SQLException | NumberFormatException ignored) {
            // 尺寸设置损坏时使用默认窗口大小。
        }
    }

    private void saveWindowSize()
    {
        if (database == null) {
            return;
        }

        try {
            database.saveSetting(username, "window_size",
                    getWidth() + "x" + getHeight());
        }
        catch (SQLException ignored) {
            // 关闭时保存失败不应阻止程序退出。
        }
    }

    private void closeDatabase()
    {
        if (database != null) {
            try {
                database.close();
            }
            catch (SQLException ignored) {
                // 关闭数据库失败时忽略。
            }
        }
    }

    private void saveGame()
    {
        if (database == null) {
            JOptionPane.showMessageDialog(this,
                    "本地数据库不可用，无法保存。",
                    "保存失败",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            database.saveGame(username, game.createSave());
            output.append("Game saved.\n");
        }
        catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "保存失败：" + e.getMessage(),
                    "保存失败",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadGame()
    {
        if (database == null) {
            JOptionPane.showMessageDialog(this,
                    "本地数据库不可用，无法读取。",
                    "读取失败",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            GameSave save = database.loadGame(username);

            if (save == null) {
                JOptionPane.showMessageDialog(this,
                        "还没有存档。",
                        "读取存档",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            game.restore(save);
            output.append("Game loaded.\n");
            refreshStatus();
            input.requestFocusInWindow();
        }
        catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "读取失败：" + e.getMessage(),
                    "读取失败",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configureOutput()
    {        output.setEditable(false);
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

        JPanel info = new JPanel(new GridBagLayout());
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);

        roomLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(roomLabel);
        left.add(Box.createVerticalStrut(8));

        JLabel exitsLabel = new JLabel("Exits");
        exitsLabel.setForeground(new Color(230, 230, 230));
        exitsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(exitsLabel);

        exitsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(exitsPanel);

        left.add(Box.createVerticalStrut(10));
        weightLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(weightLabel);

        JLabel itemsLabel = new JLabel("Items here");
        itemsLabel.setForeground(new Color(230, 230, 230));
        itemsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(itemsLabel);

        roomItemButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(roomItemButtons);

        right.add(Box.createVerticalStrut(10));
        JLabel inventoryLabel = new JLabel("Inventory");
        inventoryLabel.setForeground(new Color(230, 230, 230));
        inventoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(inventoryLabel);

        inventoryButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(inventoryButtons);

        GridBagConstraints leftConstraints = new GridBagConstraints();
        leftConstraints.gridx = 0;
        leftConstraints.gridy = 0;
        leftConstraints.weightx = 0.35;
        leftConstraints.weighty = 1.0;
        leftConstraints.fill = GridBagConstraints.BOTH;
        leftConstraints.insets = new Insets(0, 0, 0, 12);

        GridBagConstraints rightConstraints = new GridBagConstraints();
        rightConstraints.gridx = 1;
        rightConstraints.gridy = 0;
        rightConstraints.weightx = 0.65;
        rightConstraints.weighty = 1.0;
        rightConstraints.fill = GridBagConstraints.BOTH;

        info.add(left, leftConstraints);
        info.add(right, rightConstraints);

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

                int height = Math.min(360,
                        (int) Math.round(width * 9.0 / 16.0));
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
        actions.add(actionButton("Save", this::saveGame));
        actions.add(actionButton("Load", this::loadGame));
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

    private JButton actionButton(String label, Runnable action)
    {
        JButton button = new JButton(label);
        button.addActionListener(e -> action.run());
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
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JLabel icon = new JLabel(ItemImages.load(item.getName(), 24));
        icon.setPreferredSize(new Dimension(28, 28));
        icon.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        JLabel label = new JLabel(item.getName()
                + " (" + item.getWeight() + " kg)");
        label.setFont(label.getFont().deriveFont(11f));
        label.setForeground(new Color(220, 220, 220));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
        buttons.setOpaque(false);

        for (int i = 0; i < labels.length; i++) {
            JButton button = new JButton(labels[i]);
            button.setMargin(new Insets(0, 3, 0, 3));
            button.setFont(button.getFont().deriveFont(10f));
            String command = commands[i];
            button.addActionListener(e -> io.submit(command));
            buttons.add(button);
        }

        row.add(icon, BorderLayout.WEST);
        row.add(label, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }
}
