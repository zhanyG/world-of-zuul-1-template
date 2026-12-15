package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 房间类，表示游戏中的一个房间。
 *
 * <p>每个房间保存一段描述文字，以及从方向名称到相邻房间的映射。
 * 通过 {@link #setExit(String, Room)} 建立出口，通过
 * {@link #getExit(String)} 查询某个方向上的相邻房间。</p>
 *
 * @version 1.0
 */
public class Room
{
    /** 房间的描述文字，如“in a lecture theater”。 */
    private String description;

    /** 房间的出口表，键为方向名称（如 east），值为该方向上的相邻房间。 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个房间。
     *
     * @param description 房间的描述文字
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 为房间设置一个出口。
     *
     * @param direction 出口的方向名称
     * @param neighbor 该方向上可到达的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 创建房间时传入的描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包括房间描述和所有出口。
     *
     * @return 以“You are ...”开头、下一行列出所有出口的字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成房间出口列表字符串。
     *
     * @return 以 {@code Exits:} 开头、后接所有方向名称的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        // 遍历出口表中的所有方向名称并拼接到结果字符串中
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 获取指定方向上的相邻房间。
     *
     * @param direction 出口的方向名称
     * @return 该方向上的相邻房间；若该方向没有出口则返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
