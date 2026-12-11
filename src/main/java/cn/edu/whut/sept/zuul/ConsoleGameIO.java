package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 基于标准输入输出的游戏 IO 实现。
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class ConsoleGameIO implements GameIO
{
    /** 标准输入扫描器。 */
    private final Scanner reader = new Scanner(System.in);

    /**
     * 创建一个控制台输入输出实例。
     */
    public ConsoleGameIO()
    {
    }

    @Override
    public String readLine(String prompt)
    {
        System.out.print(prompt);
        return reader.nextLine();
    }

    @Override
    public void print(String text)
    {
        System.out.print(text);
    }

    @Override
    public void println(String text)
    {
        System.out.println(text);
    }

    @Override
    public void pause(long millis)
    {
        try {
            Thread.sleep(millis);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
