package cn.edu.whut.sept.zuul;

/**
 * 命令数据类，表示玩家输入的一条游戏命令。
 *
 * <p>一条命令最多由两个单词组成：第一个单词是命令词（如 go、help、quit），
 * 第二个单词是命令的参数（如 go 命令中的方向）。命令词为 {@code null}
 * 表示该命令无法识别。</p>
 *
 * @version 1.0
 */
public class Command
{
    /** 命令的第一个单词，即命令词；为 {@code null} 时表示未知命令。 */
    private String commandWord;

    /** 命令的第二个单词，即命令参数；没有参数时为 {@code null}。 */
    private String secondWord;

    /**
     * 创建一个命令对象。
     *
     * @param firstWord 命令的第一个单词，未知命令时传入 {@code null}
     * @param secondWord 命令的第二个单词，没有参数时传入 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     *
     * @return 命令的第一个单词；未知命令时返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令参数。
     *
     * @return 命令的第二个单词；没有参数时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否无法识别。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}，否则返回 {@code false}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断该命令是否带有第二个单词。
     *
     * @return 第二个单词不为 {@code null} 时返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
