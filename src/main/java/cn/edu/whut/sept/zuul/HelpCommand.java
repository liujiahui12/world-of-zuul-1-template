package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code help} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class HelpCommand implements CommandHandler
{
    /**
     * 创建一个 help 命令处理器。
     */
    public HelpCommand()
    {
    }

    /**
     * 输出帮助信息。
     *
     * @param game 当前游戏实例
     * @param command 帮助命令
     * @return 总是返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.printHelp();
        return false;
    }
}
