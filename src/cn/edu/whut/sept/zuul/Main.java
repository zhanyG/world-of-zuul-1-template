package cn.edu.whut.sept.zuul;

/**
 * 程序入口类。
 *
 * <p>负责创建 {@link Game} 对象并启动游戏主循环，本身不保存游戏状态。</p>
 *
 * @version 1.0
 */
public class Main {

    /**
     * 创建程序入口类的实例。
     */
    public Main() {
        // 入口类不保存任何状态，无需初始化
    }

    /**
     * 程序入口方法。
     *
     * <p>先创建一个 {@link Game} 实例，再调用其 {@link Game#play()} 方法开始游戏。</p>
     *
     * @param args 命令行参数，当前版本未使用
     */
    public static void main(String[] args) {
        // 创建游戏对象，房间和解析器会在 Game 构造方法中初始化
        Game game = new Game();
        // 进入游戏主循环，直到玩家输入 quit 命令
        game.play();
    }
}
