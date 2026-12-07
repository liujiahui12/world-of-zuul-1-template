package cn.edu.whut.sept.zuul;

/**
 * 处理一类游戏命令。
 *
 * <p>每个处理器只负责一种命令的执行。命令词与处理器的对应关系由
 * {@link CommandRegistry} 维护，Game 不再通过 if-else 判断命令。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行命令。
     *
     * @param game 当前游戏实例，用于读取或修改游戏状态
     * @param command 已经解析的命令
     * @return 如果命令要求结束游戏则返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Game game, Command command);
}
