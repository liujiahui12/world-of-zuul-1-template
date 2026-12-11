package cn.edu.whut.sept.zuul;

/**
 * 游戏输入输出抽象。
 *
 * <p>控制台和图形界面分别实现该接口，游戏逻辑不直接依赖
 * {@code System.in} 或 {@code System.out}。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public interface GameIO
{
    /**
     * 读取一行输入。
     *
     * @param prompt 提示文本
     * @return 玩家输入
     */
    String readLine(String prompt);

    /**
     * 输出文本，不换行。
     *
     * @param text 文本
     */
    void print(String text);

    /**
     * 输出一行文本。
     *
     * @param text 文本
     */
    void println(String text);

    /**
     * 输出一个空行。
     */
    default void println()
    {
        println("");
    }
}
