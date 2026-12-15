package cn.edu.whut.sept.zuul;

/**
 * 命令处理器接口，每种命令通过实现该接口完成自己的处理逻辑。
 *
 * <p>{@link Game} 把命令词和对应的处理器保存到映射表中，处理输入时按命令词
 * 查找处理器并调用 {@link #execute(Command)}，新增命令时无需修改命令分派方法。</p>
 *
 * @version 1.0
 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行一条命令。
     *
     * @param command 解析器生成的命令对象
     * @return 游戏需要结束时返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Command command);
}
