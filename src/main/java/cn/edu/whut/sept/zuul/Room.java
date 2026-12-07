package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏地图中的一个房间。
 *
 * <p>房间保存描述和按方向索引的出口。出口指向其他房间对象，
 * 因此多个房间可以组成有向图。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 刘嘉慧（注释与整理）
 * @version 1.0
 */
public class Room
{
    /** 房间的简短描述。 */
    private String description;

    /** 方向到相邻房间的映射。 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个没有出口的房间。
     *
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置一个方向上的出口。
     *
     * @param direction 出口方向，例如 {@code east}
     * @param neighbor 该方向连接的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回包含出口信息的完整房间描述。
     *
     * @return 以 {@code You are ...} 开头并附带出口列表的文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 构造出口列表文本。
     *
     * @return 以 {@code Exits:} 开头的出口文本
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询指定方向的出口。
     *
     * @param direction 出口方向
     * @return 对应房间；没有该出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


