package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code eat} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class EatCommand implements CommandHandler
{
    /**
     * 创建一个 eat 命令处理器。
     */
    public EatCommand()
    {
    }

    /**
     * 吃掉指定的食物。
     *
     * @param game 当前游戏实例
     * @param command 包含食物名称的命令
     * @return 总是返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.eatCookie(command.getSecondWord());
        return false;
    }
}
