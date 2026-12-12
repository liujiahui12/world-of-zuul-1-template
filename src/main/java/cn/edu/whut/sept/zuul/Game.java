package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * “World of Zuul”游戏的主控制器。
 *
 * <p>Game 负责创建房间和出口、维护玩家状态、读取并分派命令，
 * 以及把游戏状态输出到控制台。它是当前版本的对象组装中心和流程控制中心。</p>
 *
 * <p>创建 Game 实例并调用 {@link #play()} 即可启动游戏。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 刘嘉慧（注释与整理）
 * @version 1.0
 */
public class Game
{
    /** 命令解析器。 */
    private Parser parser;

    /** 玩家状态。 */
    private Player player;

    /** 命令注册表。 */
    private CommandRegistry commands;

    /** 所有房间，用于随机传送。 */
    private final List<Room> rooms = new ArrayList<>();

    /** 随机数生成器。 */
    private final Random random = new Random();

    /** 游戏起点房间。 */
    private Room startRoom;

    /** 是否已经获胜。 */
    private boolean won;

    /** 游戏输入输出。 */
    private final GameIO io;

    /** 进入传送房间后的停留时间。 */
    private static final long PORTAL_DELAY_MILLIS = 1000L;

    /**
     * 使用控制台 IO 创建游戏。
     */
    public Game()
    {
        this(new ConsoleGameIO());
    }

    /**
     * 使用指定 IO 创建游戏。
     *
     * @param io 游戏输入输出
     * @throws IllegalArgumentException io 为 null 时
     */
    public Game(GameIO io)
    {
        this(io, "Player");
    }

    /**
     * 使用指定 IO 和玩家姓名创建游戏。
     *
     * @param io 游戏输入输出
     * @param playerName 玩家姓名
     * @throws IllegalArgumentException io 或玩家姓名为空时
     */
    public Game(GameIO io, String playerName)
    {
        if (io == null) {
            throw new IllegalArgumentException("GameIO 不能为 null");
        }
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("玩家姓名不能为空");
        }

        this.io = io;

        Room startingRoom = createRooms();
        startRoom = startingRoom;
        player = new Player(playerName, startingRoom, 10);
        commands = new CommandRegistry();
        parser = new Parser(commands, io);
    }

    /**
     * 创建游戏中的 6 个房间，建立双向出口，并返回起点房间。
     *
     * @return 游戏起点房间
     */
    private Room createRooms()
    {
        rooms.clear();
        Room outside, theater, pub, lab, office, portal;

        // 创建房间对象
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        portal = new Room("in a mysterious portal room");
        portal.setTransport(true);

        // 建立房间之间的出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        theater.setExit("south", portal);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);
        lab.addItem(new Item("cookie", "a magic cookie", 1));

        office.setExit("west", lab);
        office.addItem(new Item("notebook", "a course notebook", 2));
        office.addItem(new Item("printer", "a heavy office printer", 12));
        office.addItem(new Item("diploma", "your graduation diploma", 0));

        portal.setExit("north", theater);

        rooms.add(outside);
        rooms.add(theater);
        rooms.add(pub);
        rooms.add(lab);
        rooms.add(office);
        rooms.add(portal);
        return outside;
    }

    /**
     * 打印欢迎信息，进入命令循环，直到玩家执行退出命令。
     */
    public void play()
    {
        printWelcome();

        // 反复读取并执行命令，直到 finished 为 true。
        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        io.println("Thank you for playing.  Good bye.");
    }

    /**
     * 输出欢迎语和当前房间的完整描述。
     */
    private void printWelcome()
    {
        io.println();
        io.println("Welcome to the World of Zuul!");
        io.println("World of Zuul is a new, incredibly boring adventure game.");
        io.println("Type 'help' if you need help.");
        io.println("Find the diploma in the office and bring it back outside.");
        io.println();
        io.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 显示当前房间、出口、物品列表和物品总重量。
     */
    void look()
    {
        Room room = player.getCurrentRoom();

        io.println(room.getLongDescription());
        io.println();
        io.println("Items in this room:");

        if (room.getItems().isEmpty()) {
            io.println("There are no items here.");
        }
        else {
            for (Item item : room.getItems()) {
                io.println("- " + item.getName() + ": "
                        + item.getDescription() + " (" + item.getWeight() + " kg)");
            }
        }

        io.println("Total weight: " + room.getTotalItemWeight() + " kg");
    }

    /**
     * 返回玩家当前所在的房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 返回玩家对象。
     *
     * @return 玩家
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 从当前房间拾取物品放入玩家背包。
     *
     * @param itemName 物品名称
     */
    void takeItem(String itemName)
    {
        if (itemName == null) {
            io.println("Take what?");
            return;
        }

        Room room = player.getCurrentRoom();
        Item item = room.getItem(itemName);

        if (item == null) {
            io.println("There is no " + itemName + " here.");
            return;
        }
        if (player.getItem(itemName) != null) {
            io.println("You already carry the " + itemName + ".");
            return;
        }
        if (!player.canCarry(item)) {
            io.println("You cannot carry the " + itemName + ". It weighs "
                    + item.getWeight() + " kg, and your capacity is "
                    + player.getMaxWeight() + " kg.");
            return;
        }

        room.removeItem(itemName);
        player.addItem(item);
        io.println("You take the " + itemName + ".");
    }

    /**
     * 丢弃指定物品；第二个单词为 {@code all} 时丢弃全部物品。
     *
     * @param itemName 物品名称或 {@code all}
     */
    void dropItem(String itemName)
    {
        if (itemName == null) {
            io.println("Drop what?");
            return;
        }
        if ("all".equals(itemName)) {
            dropAllItems();
            return;
        }

        Item item = player.getItem(itemName);
        if (item == null) {
            io.println("You are not carrying the " + itemName + ".");
            return;
        }

        player.removeItem(itemName);
        player.getCurrentRoom().addItem(item);
        io.println("You drop the " + itemName + ".");
    }

    /**
     * 丢弃背包中的全部物品。
     */
    private void dropAllItems()
    {
        List<Item> items = new ArrayList<>(player.getInventory());

        if (items.isEmpty()) {
            io.println("You are not carrying anything.");
            return;
        }

        for (Item item : items) {
            player.removeItem(item.getName());
            player.getCurrentRoom().addItem(item);
        }
        io.println("You drop all your items.");
    }

    /**
     * 输出当前房间物品和玩家背包信息。
     */
    void showItems()
    {
        Room room = player.getCurrentRoom();

        io.println("Items in this room:");
        if (room.getItems().isEmpty()) {
            io.println("There are no items here.");
        }
        else {
            for (Item item : room.getItems()) {
                io.println("- " + item.getName() + ": "
                        + item.getDescription() + " (" + item.getWeight() + " kg)");
            }
        }
        io.println("Total room weight: " + room.getTotalItemWeight() + " kg");

        io.println();
        io.println("Your items:");
        if (player.getInventory().isEmpty()) {
            io.println("You are not carrying anything.");
        }
        else {
            for (Item item : player.getInventory()) {
                io.println("- " + item.getName() + ": "
                        + item.getDescription() + " (" + item.getWeight() + " kg)");
            }
        }
        io.println("Total carried weight: " + player.getTotalWeight()
                + " / " + player.getMaxWeight() + " kg");
    }

    /**
     * 输出所有房间、出口和当前房间位置。
     */
    void showMap()
    {
        io.println("Map:");

        for (Room room : rooms) {
            io.print(room == player.getCurrentRoom() ? "* " : "  ");
            io.print(room.getShortDescription());

            if (room.isTransport()) {
                io.print(" [transport]");
            }

            io.print(" |");

            List<String> directions = new ArrayList<>(room.getExitDirections());
            Collections.sort(directions);

            for (String direction : directions) {
                Room destination = room.getExit(direction);
                io.print(" " + direction + " -> "
                        + destination.getShortDescription() + ";");
            }
            io.println();
        }
    }

    /**
     * 吃掉背包中的魔法饼干，增加负重上限。
     *
     * @param itemName 食物名称
     */
    void eatCookie(String itemName)
    {
        if (!"cookie".equals(itemName)) {
            io.println("Eat what?");
            return;
        }

        Item cookie = player.getItem("cookie");
        if (cookie == null) {
            io.println("You don't have a cookie.");
            return;
        }

        player.removeItem("cookie");
        player.increaseMaxWeight(5);
        io.println("You eat the cookie. Your carrying capacity is now "
                + player.getMaxWeight() + " kg.");
    }

    /**
     * 通过命令注册表查找处理器并执行命令。
     *
     * <p>未知命令会输出提示并继续游戏；命令本身决定是否结束游戏。</p>
     *
     * @param command 待处理的命令，由 {@link Parser} 生成
     * @return 如果命令要求退出游戏则返回 {@code true}，否则返回 {@code false}
     */
    private boolean processCommand(Command command)
    {
        CommandHandler handler = commands.getHandler(command.getCommandWord());

        if (handler == null) {
            io.println("I don't know what you mean...");
            return false;
        }

        return handler.execute(this, command);
    }

    /**
     * 输出帮助信息和当前支持的命令列表。
     */
    void printHelp()
    {
        io.println("You are lost. You are alone. You wander");
        io.println("around at the university.");
        io.println();
        io.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 根据命令的第二个单词移动玩家。
     *
     * <p>缺少方向时输出 {@code Go where?}；当前房间没有该方向出口时
     * 输出 {@code There is no door!}。</p>
     *
     * @param command 包含目标方向的命令
     */
    void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // 没有第二个单词，无法确定要去的方向。
            io.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 尝试从当前房间离开。
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            io.println("There is no door!");
        }
        else {
            Room previousRoom = player.getCurrentRoom();
            player.rememberRoom(previousRoom);

            if (nextRoom.isTransport()) {
                player.setCurrentRoom(nextRoom);
                io.println(nextRoom.getLongDescription());
                io.pause(PORTAL_DELAY_MILLIS);
                transportPlayer(nextRoom, previousRoom);
            }
            else{
                player.setCurrentRoom(nextRoom);
                io.println(player.getCurrentRoom().getLongDescription());
            }

            checkWin();
        }
    }

    /**
     * 将玩家随机传送到一个非传送房间。
     *
     * @param transportRoom 玩家进入的传送房间
     * @param previousRoom 进入传送房间之前的房间
     */
    private void transportPlayer(Room transportRoom, Room previousRoom)
    {
        List<Room> candidates = new ArrayList<>();

        for (Room room : rooms) {
            if (room != transportRoom && room != previousRoom) {
                candidates.add(room);
            }
        }

        Room destination = candidates.get(random.nextInt(candidates.size()));
        player.setCurrentRoom(destination);

        io.println("A strange force pulls you through the portal...");
        io.println(destination.getLongDescription());
    }

    /**
     * 返回上一个房间。
     */
    void goBack()
    {
        if (!player.hasPreviousRoom()) {
            io.println("You are at the beginning. There is no way back.");
            return;
        }

        player.setCurrentRoom(player.popPreviousRoom());
        io.println(player.getCurrentRoom().getLongDescription());
        checkWin();
    }

    /**
     * 处理退出命令。
     *
     * <p>如果命令带有第二个单词，输出 {@code Quit what?} 并取消退出；
     * 否则结束游戏。</p>
     *
     * @param command 待处理的退出命令
     * @return 确认退出时返回 {@code true}，否则返回 {@code false}
     */
    boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            io.println("Quit what?");
            return false;
        }
        else {
            return true;  // 通知主循环结束游戏
        }
    }

    /**
     * 检查玩家是否带着毕业证书回到起点。
     */
    private void checkWin()
    {
        if (!won
                && player.getCurrentRoom() == startRoom
                && player.getItem("diploma") != null) {
            won = true;
            io.println(
                    "You made it back to the entrance with the diploma. You win!");
        }
    }

    /**
     * 判断游戏是否已经获胜。
     *
     * @return 已经获胜时返回 {@code true}
     */
    boolean hasWon()
    {
        return won;
    }

    /**
     * 创建当前游戏状态的存档。
     *
     * @return 可序列化的游戏存档
     */
    public GameSave createSave()
    {
        GameSave save = new GameSave();
        save.playerName = player.getName();
        save.currentRoom = player.getCurrentRoom().getShortDescription();
        save.maxWeight = player.getMaxWeight();
        save.won = won;

        for (Item item : player.getInventory()) {
            save.inventory.add(GameSave.SavedItem.from(item));
        }

        for (Room room : rooms) {
            List<GameSave.SavedItem> savedItems = new ArrayList<>();

            for (Item item : room.getItems()) {
                savedItems.add(GameSave.SavedItem.from(item));
            }

            save.roomItems.put(room.getShortDescription(), savedItems);
        }

        for (Room room : player.getHistory()) {
            save.history.add(room.getShortDescription());
        }

        return save;
    }

    /**
     * 从存档恢复游戏状态。
     *
     * @param save 游戏存档
     * @throws IllegalArgumentException 存档或房间无效时
     */
    public void restore(GameSave save)
    {
        if (save == null) {
            throw new IllegalArgumentException("存档不能为空");
        }

        Room currentRoom = findRoom(save.currentRoom);

        if (currentRoom == null) {
            throw new IllegalArgumentException("存档中的当前房间不存在");
        }

        for (Room room : rooms) {
            room.clearItems();
        }

        for (Map.Entry<String, List<GameSave.SavedItem>> entry
                : save.roomItems.entrySet()) {
            Room room = findRoom(entry.getKey());

            if (room == null) {
                throw new IllegalArgumentException(
                        "存档中的房间不存在: " + entry.getKey());
            }

            for (GameSave.SavedItem savedItem : entry.getValue()) {
                room.addItem(savedItem.toItem());
            }
        }

        Player restored = new Player(
                save.playerName, currentRoom, save.maxWeight);

        for (GameSave.SavedItem savedItem : save.inventory) {
            restored.addItem(savedItem.toItem());
        }

        List<Room> history = new ArrayList<>();

        for (String description : save.history) {
            Room room = findRoom(description);

            if (room != null) {
                history.add(room);
            }
        }

        restored.restoreHistory(history);
        player = restored;
        won = save.won;
    }

    private Room findRoom(String description)
    {
        for (Room room : rooms) {
            if (room.getShortDescription().equals(description)) {
                return room;
            }
        }

        return null;
    }
}
