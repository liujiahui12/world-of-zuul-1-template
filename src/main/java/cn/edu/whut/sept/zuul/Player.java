package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 表示游戏玩家。
 *
 * <p>玩家保存姓名、当前房间、背包、负重上限和走过的房间历史。
 * 背包中的物品按拾取顺序保存，物品名称在背包内唯一。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class Player
{
    /** 玩家姓名。 */
    private final String name;

    /** 玩家当前所在房间。 */
    private Room currentRoom;

    /** 玩家背包，按拾取顺序保存，键为物品名称。 */
    private final Map<String, Item> inventory = new LinkedHashMap<>();

    /** 玩家走过的房间历史，栈顶是上一个房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /** 玩家负重上限。 */
    private int maxWeight;

    /**
     * 创建玩家。
     *
     * @param name 玩家姓名
     * @param currentRoom 初始房间
     * @param maxWeight 负重上限
     * @throws IllegalArgumentException 姓名或房间为空、负重为负数时
     */
    public Player(String name, Room currentRoom, int maxWeight)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("玩家姓名不能为空");
        }
        if (currentRoom == null) {
            throw new IllegalArgumentException("玩家所在房间不能为空");
        }
        if (maxWeight < 0) {
            throw new IllegalArgumentException("负重上限不能为负数");
        }
        this.name = name;
        this.currentRoom = currentRoom;
        this.maxWeight = maxWeight;
    }

    /**
     * 返回玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在房间。
     *
     * @param currentRoom 新房间
     * @throws IllegalArgumentException 房间为 {@code null} 时
     */
    public void setCurrentRoom(Room currentRoom)
    {
        if (currentRoom == null) {
            throw new IllegalArgumentException("玩家所在房间不能为空");
        }
        this.currentRoom = currentRoom;
    }

    /**
     * 返回玩家负重上限。
     *
     * @return 负重上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 计算背包中物品的总重量。
     *
     * @return 背包总重量
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : inventory.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家能否再携带一个物品。
     *
     * @param item 待携带的物品
     * @return 物品不为 {@code null} 且总重量不超过上限时返回 {@code true}
     */
    public boolean canCarry(Item item)
    {
        return item != null && getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 把物品加入背包。
     *
     * @param item 待加入的物品
     * @throws IllegalArgumentException 物品为空、名称重复或超过负重上限时
     */
    public void addItem(Item item)
    {
        if (item == null) {
            throw new IllegalArgumentException("物品不能为 null");
        }
        if (inventory.containsKey(item.getName())) {
            throw new IllegalArgumentException("背包中已存在物品: " + item.getName());
        }
        if (!canCarry(item)) {
            throw new IllegalArgumentException("超过负重上限");
        }
        inventory.put(item.getName(), item);
    }

    /**
     * 按名称移除背包中的物品。
     *
     * @param name 物品名称
     * @return 被移除的物品；不存在时返回 {@code null}
     */
    public Item removeItem(String name)
    {
        return inventory.remove(name);
    }

    /**
     * 按名称查找背包中的物品。
     *
     * @param name 物品名称
     * @return 对应物品；不存在时返回 {@code null}
     */
    public Item getItem(String name)
    {
        return inventory.get(name);
    }

    /**
     * 返回背包中的全部物品。
     *
     * @return 按拾取顺序排列的只读物品集合
     */
    public Collection<Item> getInventory()
    {
        return Collections.unmodifiableCollection(inventory.values());
    }

    /**
     * 增加负重上限。
     *
     * @param amount 增加的重量
     * @throws IllegalArgumentException 增加量为负数时
     */
    public void increaseMaxWeight(int amount)
    {
        if (amount < 0) {
            throw new IllegalArgumentException("增加的负重不能为负数");
        }
        maxWeight += amount;
    }

    /**
     * 记录玩家离开的房间。
     *
     * @param room 原房间
     */
    void rememberRoom(Room room)
    {
        if (room != null) {
            roomHistory.push(room);
        }
    }

    /**
     * 返回上一个房间，并将其从历史中移除。
     *
     * @return 上一个房间；没有历史时返回 {@code null}
     */
    Room popPreviousRoom()
    {
        return roomHistory.poll();
    }

    /**
     * 判断是否还有可以回退的房间。
     *
     * @return 存在历史时返回 {@code true}
     */
    boolean hasPreviousRoom()
    {
        return !roomHistory.isEmpty();
    }

    /**
     * 返回回退历史，栈顶房间在前。
     *
     * @return 房间历史副本
     */
    List<Room> getHistory()
    {
        return new ArrayList<>(roomHistory);
    }

    /**
     * 恢复回退历史。
     *
     * @param history 栈顶房间在前的历史
     */
    void restoreHistory(List<Room> history)
    {
        roomHistory.clear();

        for (int i = history.size() - 1; i >= 0; i--) {
            roomHistory.push(history.get(i));
        }
    }
}
