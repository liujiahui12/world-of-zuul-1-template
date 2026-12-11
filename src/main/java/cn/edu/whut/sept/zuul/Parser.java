package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 通过 {@link GameIO} 读取并解析玩家命令。
 *
 * <p>解析器只读取每行前两个单词：第一个作为命令词，第二个作为可选参数。
 * 命令词是否合法由 {@link CommandRegistry} 判断；无法识别时返回一个
 * {@link Command#isUnknown() 未知命令}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 刘嘉慧（注释与整理）
 * @version 1.0
 */
public class Parser
{
    /** 命令注册表。 */
    private final CommandRegistry commands;

    /** 游戏输入输出。 */
    private final GameIO io;

    /**
     * 创建解析器。
     *
     * @param commands 与 Game 共享的命令注册表
     * @param io 游戏输入输出
     */
    public Parser(CommandRegistry commands, GameIO io)
    {
        this.commands = commands;
        this.io = io;
    }

    /**
     * 读取一行输入并转换为命令对象。
     *
     * <p>只保留前两个单词，忽略后续单词。若第一个单词不是合法命令，
     * 返回的命令对象的命令词为 {@code null}。</p>
     *
     * @return 解析后的命令对象；空输入也返回未知命令
     * @throws java.util.NoSuchElementException 当标准输入结束且没有下一行时
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        inputLine = io.readLine("> ");

        // 仅切分当前输入行；第三个及之后的单词不会被保留。
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 输出当前支持的全部命令词。
     */
    public void showCommands()
    {
        StringBuilder text = new StringBuilder();

        for (String command : commands.getCommandWords()) {
            text.append(command).append("  ");
        }

        io.println(text.toString());
    }
}
