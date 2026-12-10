package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code go} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class GoCommand implements CommandHandler
{
    /**
     * 创建一个 go 命令处理器。
     */
    public GoCommand()
    {
    }

    /**
     * 委托 Game 根据方向移动玩家。
     *
     * @param game 当前游戏实例
     * @param command 包含目标方向的命令
     * @return 总是返回 {@code false}，因为移动不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goRoom(command);
        return game.hasWon();
    }
}
