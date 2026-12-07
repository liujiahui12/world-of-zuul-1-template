package cn.edu.whut.sept.zuul;

/**
 * 维护当前游戏支持的合法命令词。
 *
 * <p>命令词表是命令校验和帮助输出的共同数据源。当前版本支持
 * {@code go}、{@code quit} 和 {@code help}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 刘嘉慧（注释与整理）
 * @version 1.0
 */
public class CommandWords
{
    /** 当前版本支持的全部命令词。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建一个命令词表。
     */
    public CommandWords()
    {
        // 当前没有需要初始化的实例状态。
    }

    /**
     * 判断给定单词是否为合法命令词。
     *
     * @param aString 待检查的单词，可以为 {@code null}
     * @return 如果单词合法返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在标准输出中打印全部合法命令词，以两个空格分隔。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
