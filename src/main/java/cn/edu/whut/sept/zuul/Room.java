package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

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

    /** 房间内物品，按添加顺序保存，键为物品名称。 */
    private final Map<String, Item> items = new LinkedHashMap<>();

    /** 是否在进入时触发随机传送。 */
    private boolean transport;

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

    /**
     * 返回所有出口方向。
     *
     * @return 只读的方向集合
     */
    public Set<String> getExitDirections()
    {
        return Collections.unmodifiableSet(exits.keySet());
    }

    /**
     * 向房间中添加物品。
     *
     * @param item 待添加的物品
     * @throws IllegalArgumentException 物品为 {@code null} 或房间中已存在同名物品时
     */
    public void addItem(Item item)
    {
        if (item == null) {
            throw new IllegalArgumentException("物品不能为 null");
        }
        if (items.containsKey(item.getName())) {
            throw new IllegalArgumentException("房间中已存在物品: " + item.getName());
        }
        items.put(item.getName(), item);
    }

    /**
     * 按名称移除房间中的物品。
     *
     * @param name 物品名称
     * @return 被移除的物品；不存在时返回 {@code null}
     */
    public Item removeItem(String name)
    {
        return items.remove(name);
    }

    /**
     * 按名称查找房间中的物品。
     *
     * @param name 物品名称
     * @return 对应物品；不存在时返回 {@code null}
     */
    public Item getItem(String name)
    {
        return items.get(name);
    }

    /**
     * 返回房间中的全部物品。
     *
     * @return 按添加顺序排列的只读物品集合
     */
    public Collection<Item> getItems()
    {
        return Collections.unmodifiableCollection(items.values());
    }

    /**
     * 计算房间内所有物品的总重量。
     *
     * @return 总重量
     */
    public int getTotalItemWeight()
    {
        int total = 0;
        for (Item item : items.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 清空房间物品，供读取存档时重建房间状态。
     */
    void clearItems()
    {
        items.clear();
    }

    /**
     * 设置房间是否具有传送功能。
     *
     * @param transport {@code true} 表示进入时触发传送
     */
    public void setTransport(boolean transport)
    {
        this.transport = transport;
    }

    /**
     * 判断房间是否具有传送功能。
     *
     * @return 具有传送功能时返回 {@code true}
     */
    public boolean isTransport()
    {
        return transport;
    }
}


