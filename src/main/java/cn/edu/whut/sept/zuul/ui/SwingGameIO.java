package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.GameIO;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * 基于 Swing 文本区域的游戏 IO。
 *
 * <p>游戏在后台线程运行，输出追加到 JTextArea；
 * 输入通过阻塞队列从界面线程传递。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class SwingGameIO implements GameIO
{
    /** 输出区域。 */
    private final JTextArea output;

    /** 等待游戏线程读取的输入行。 */
    private final BlockingQueue<String> inputs = new LinkedBlockingQueue<>();

    /**
     * 创建 Swing 游戏 IO。
     *
     * @param output 输出文本区域
     */
    public SwingGameIO(JTextArea output)
    {
        this.output = output;
    }

    @Override
    public String readLine(String prompt)
    {
        append(prompt);

        try {
            String line = inputs.take();
            append(line + "\n");
            return line;
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "quit";
        }
    }

    @Override
    public void print(String text)
    {
        append(text);
    }

    @Override
    public void println(String text)
    {
        append(text + "\n");
    }

    /**
     * 把命令放入输入队列。
     *
     * @param line 玩家输入
     */
    public void submit(String line)
    {
        if (line != null) {
            inputs.offer(line);
        }
    }

    private void append(String text)
    {
        SwingUtilities.invokeLater(() -> {
            output.append(text);
            output.setCaretPosition(output.getDocument().getLength());
        });
    }
}
