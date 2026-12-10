package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 命令注册表，集中保存命令词与处理器的对应关系。
 *
 * <p>Parser 使用它判断命令是否合法，Game 使用它查找并执行处理器，
 * help 命令也使用同一份注册表输出命令列表。</p>
 *
 * <p>当前注册的命令包括
 * {@code go}、{@code look}、{@code map}、{@code back}、{@code take}、{@code drop}、
 * {@code items}、{@code eat}、{@code quit} 和 {@code help}。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class CommandRegistry
{
    /** 按注册顺序保存命令处理器。 */
    private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();

    /**
     * 创建注册表并注册内置命令。
     */
    public CommandRegistry()
    {
        register("go", new GoCommand());
        register("look", new LookCommand());
        register("map", new MapCommand());
        register("back", new BackCommand());
        register("take", new TakeCommand());
        register("drop", new DropCommand());
        register("items", new ItemsCommand());
        register("eat", new EatCommand());
        register("quit", new QuitCommand());
        register("help", new HelpCommand());
    }

    /**
     * 注册一个命令。
     *
     * @param word 命令词
     * @param handler 命令处理器
     * @throws IllegalArgumentException 命令词为空或处理器为 {@code null} 时
     */
    public void register(String word, CommandHandler handler)
    {
        if (word == null || word.isBlank()) {
            throw new IllegalArgumentException("命令词不能为空");
        }
        if (handler == null) {
            throw new IllegalArgumentException("命令处理器不能为 null");
        }
        handlers.put(word, handler);
    }

    /**
     * 判断命令词是否已注册。
     *
     * @param word 待检查的命令词，可以为 {@code null}
     * @return 已注册时返回 {@code true}
     */
    public boolean isCommand(String word)
    {
        return word != null && handlers.containsKey(word);
    }

    /**
     * 返回命令词对应的处理器。
     *
     * @param word 命令词
     * @return 对应处理器；未注册时返回 {@code null}
     */
    public CommandHandler getHandler(String word)
    {
        return handlers.get(word);
    }

    /**
     * 返回全部命令词，顺序与注册顺序一致。
     *
     * @return 不可修改的命令词集合
     */
    public Set<String> getCommandWords()
    {
        return Collections.unmodifiableSet(handlers.keySet());
    }

    /**
     * 按注册顺序输出全部命令词。
     */
    public void showAll()
    {
        for (String command : handlers.keySet()) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
