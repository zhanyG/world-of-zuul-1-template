package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.Scanner;

/**
 * 输入解析器，负责读取玩家输入并将其转换为 {@link Command} 对象。
 *
 * <p>解析时从标准输入读取一行文本，用 {@link Scanner} 切分单词，
 * 只保留前两个单词：第一个单词必须是合法命令词，第二个单词作为命令参数。
 * 若第一个单词不在 {@link CommandWords} 的命令词表中，则生成一个未知命令。</p>
 *
 * @version 1.0
 */
public class Parser
{
    /** 用于判断命令词是否合法的命令词表。 */
    private CommandWords commands;

    /** 从标准输入读取玩家输入文本的扫描器。 */
    private Scanner reader;

    /**
     * 创建解析器。
     *
     * @param commandWords 所有合法命令词，来自游戏登记的命令处理器
     */
    public Parser(Collection<String> commandWords)
    {
        commands = new CommandWords(commandWords);
        reader = new Scanner(System.in);
    }

    /**
     * 读取一行玩家输入并解析为命令对象。
     *
     * <p>解析过程：先输出提示符 {@code > } 并读取一行输入，再按空白字符切分出
     * 第一个和第二个单词。若第一个单词是合法命令词，则返回包含该单词和
     * 第二个单词的命令；否则返回命令词为 {@code null} 的未知命令。</p>
     *
     * @return 解析得到的 {@link Command} 对象；输入为空或命令词不合法时命令词为 {@code null}
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 输出命令提示符，等待玩家输入一行文本
        System.out.print("> ");

        inputLine = reader.nextLine();

        // 使用临时扫描器把输入行切分成单词，最多只取前两个单词
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            // 第一个单词合法，将其作为命令词并附带第二个单词
            return new Command(word1, word2);
        }
        else {
            // 第一个单词不在命令词表中，构造未知命令
            return new Command(null, word2);
        }
    }

    /**
     * 输出所有合法命令词，供 {@code help} 命令显示帮助信息。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
