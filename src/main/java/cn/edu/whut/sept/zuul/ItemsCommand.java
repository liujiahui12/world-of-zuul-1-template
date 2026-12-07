package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code items} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class ItemsCommand implements CommandHandler
{
    /**
     * 创建一个 items 命令处理器。
     */
    public ItemsCommand()
    {
    }

    /**
     * 输出房间物品和玩家背包信息。
     *
     * @param game 当前游戏实例
     * @param command items 命令
     * @return 总是返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showItems();
        return false;
    }
}
