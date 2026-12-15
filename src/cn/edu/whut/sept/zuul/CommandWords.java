package cn.edu.whut.sept.zuul;

/**
 * 命令词表，保存并查询游戏中所有合法的命令词。
 *
 * <p>当前版本支持 {@code go}、{@code quit}、{@code help} 三个命令。
 * 新增命令时需要同时在 {@link #validCommands} 中添加命令词，
 * 并在 {@link Game#processCommand(Command)} 中增加对应的处理分支。</p>
 *
 * @version 1.0
 */
public class CommandWords
{
    /** 所有合法命令词的列表。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令词表。
     *
     * <p>命令词保存在静态数组中，构造方法无需额外初始化。</p>
     */
    public CommandWords()
    {
        // 命令词已由静态字段初始化，这里无需额外操作
    }

    /**
     * 判断给定单词是否为合法命令词。
     *
     * @param aString 待检查的单词
     * @return 该单词在合法命令词表中时返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        // 逐个比较命令词；若相等则说明该单词是合法命令
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 将所有合法命令词打印到标准输出，各命令词之间以两个空格分隔。
     */
    public void showAll()
    {
        // 遍历命令词表并依次输出
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
