package cn.edu.whut.sept.zuul;

/**
 * 处理 {@code map} 命令。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class MapCommand implements CommandHandler
{
    /**
     * 创建一个 map 命令处理器。
     */
    public MapCommand()
    {
    }

    /**
     * 输出当前游戏地图。
     *
     * @param game 当前游戏实例
     * @param command map 命令
     * @return 总是返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showMap();
        return false;
    }
}
