package cn.edu.whut.sept.zuul;

/**
 * World of Zuul 的程序入口。
 *
 * <p>负责创建 {@link Game} 实例并启动游戏，不包含具体游戏逻辑。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class Main {

    /**
     * 工具类不允许实例化。
     */
    private Main() {
    }

    /**
     * 启动游戏主循环。
     *
     * @param args 命令行参数；当前版本未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
