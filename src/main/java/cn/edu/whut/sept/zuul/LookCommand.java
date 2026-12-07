package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code look} 命令。
 *
 * <p>输出当前房间的描述、出口、房间内物品和物品总重量。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class LookCommand implements CommandHandler
{
    /**
     * 创建一个 look 命令处理器。
     */
    public LookCommand()
    {
    }

    /**
     * 输出当前房间的详细信息。
     *
     * @param game 当前游戏实例
     * @param command look 命令
     * @return 总是返回 {@code false}，查看不会结束游戏
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.look();
        return false;
    }
}
