package cn.edu.whut.sept.zuul;

/**
 * 表示一条已经解析的游戏命令。
 *
 * <p>该对象只保存命令词和可选的第二个单词，不负责执行命令。
 * 例如输入 {@code go east} 后，命令词为 {@code go}，第二个单词为 {@code east}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 刘嘉慧（注释与整理）
 * @version 1.0
 */
public class Command
{
    /** 命令词；无法识别时为 {@code null}。 */
    private String commandWord;

    /** 命令的第二个单词；没有时为 {@code null}。 */
    private String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord 命令词；无法识别时为 {@code null}
     * @param secondWord 命令的第二个单词；没有时为 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     *
     * @return 命令词；未知命令返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回命令的第二个单词。
     *
     * @return 第二个单词；没有时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令词是否无法识别。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二个单词。
     *
     * @return 第二个单词不为 {@code null} 时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
