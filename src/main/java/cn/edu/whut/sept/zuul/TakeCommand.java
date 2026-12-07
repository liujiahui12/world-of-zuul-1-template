package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code take} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class TakeCommand implements CommandHandler
{
    /**
     * 创建一个 take 命令处理器。
     */
    public TakeCommand()
    {
    }

    /**
     * 从当前房间拾取指定物品。
     *
     * @param game 当前游戏实例
     * @param command 包含物品名称的命令
     * @return 总是返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.takeItem(command.getSecondWord());
        return false;
    }
}
