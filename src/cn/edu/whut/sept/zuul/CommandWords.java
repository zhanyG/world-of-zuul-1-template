package cn.edu.whut.sept.zuul;

import java.util.Collection;

/**
 * 命令词表，保存并查询游戏中所有合法的命令词。
 *
 * <p>命令词由 {@link Game} 在登记命令处理器时传入，因此新增命令只需要在
 * {@link Game#createCommandHandlers()} 中登记一次，解析器和帮助信息会自动更新。</p>
 *
 * @version 1.0
 */
public class CommandWords
{
    /** 所有合法命令词的列表。 */
    private final String[] validCommands;

    /**
     * 使用指定的命令词创建命令词表。
     *
     * @param commandWords 所有合法命令词
     */
    public CommandWords(Collection<String> commandWords)
    {
        validCommands = commandWords.toArray(new String[0]);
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
