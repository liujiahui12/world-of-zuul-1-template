package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code drop} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class DropCommand implements CommandHandler
{
    /**
     * 创建一个 drop 命令处理器。
     */
    public DropCommand()
    {
    }

    /**
     * 丢弃指定物品或全部物品。
     *
     * @param game 当前游戏实例
     * @param command 包含物品名称或 {@code all} 的命令
     * @return 总是返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.dropItem(command.getSecondWord());
        return false;
    }
}
