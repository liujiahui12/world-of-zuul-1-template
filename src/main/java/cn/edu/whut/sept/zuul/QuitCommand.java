package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code quit} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class QuitCommand implements CommandHandler
{
    /**
     * 委托 Game 判断是否真正退出。
     *
     * @param game 当前游戏实例
     * @param command 退出命令
     * @return 确认退出时返回 {@code true}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        return game.quit(command);
    }
}
