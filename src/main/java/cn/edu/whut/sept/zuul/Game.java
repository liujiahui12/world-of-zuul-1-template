package cn.edu.whut.sept.zuul;

/**
 * “World of Zuul”游戏的主控制器。
 *
 * <p>Game 负责创建房间和出口、维护当前房间、读取并分派命令，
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

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /**
     * 创建游戏，初始化房间、出口和解析器。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建游戏中的 5 个房间，建立双向出口，并把起点设为室外。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // 创建房间对象
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 建立房间之间的出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        currentRoom = outside;  // 起点设在室外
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
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 输出欢迎语和当前房间的完整描述。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行一条已经解析的命令。
     *
     * <p>当前版本根据命令词选择 help、go 或 quit 分支；
     * 未知命令会输出提示并继续游戏。</p>
     *
     * @param command 待处理的命令，由 {@link Parser} 生成
     * @return 如果命令要求退出游戏则返回 {@code true}，否则返回 {@code false}
     */
    private boolean processCommand(Command command)
    {
        boolean wantToQuit = false;

        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        }
        else if (commandWord.equals("go")) {
            goRoom(command);
        }
        else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }

        return wantToQuit;
    }

    /**
     * 输出帮助信息和当前支持的命令列表。
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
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
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // 没有第二个单词，无法确定要去的方向。
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 尝试从当前房间离开。
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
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
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // 通知主循环结束游戏
        }
    }
}
