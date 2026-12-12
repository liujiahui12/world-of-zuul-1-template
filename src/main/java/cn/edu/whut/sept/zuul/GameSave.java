package cn.edu.whut.sept.zuul;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 可序列化的游戏存档。
 *
 * <p>只保存与游戏状态有关的数据，不保存 Room、Player 等运行时对象。
 * 读取后由 {@link Game#restore(GameSave)} 重建对象关系。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class GameSave implements Serializable
{
    /** 序列化版本号。 */
    private static final long serialVersionUID = 1L;

    /** 玩家姓名。 */
    String playerName;

    /** 当前房间描述。 */
    String currentRoom;

    /** 负重上限。 */
    int maxWeight;

    /** 是否已经获胜。 */
    boolean won;

    /** 背包物品。 */
    List<SavedItem> inventory = new ArrayList<>();

    /** 每个房间中的物品，键为房间描述。 */
    Map<String, List<SavedItem>> roomItems = new LinkedHashMap<>();

    /** 回退历史，栈顶房间在前。 */
    List<String> history = new ArrayList<>();

    /**
     * 可序列化的物品数据。
     */
    static class SavedItem implements Serializable
    {
        /** 序列化版本号。 */
        private static final long serialVersionUID = 1L;

        /** 物品名称。 */
        String name;

        /** 物品描述。 */
        String description;

        /** 物品重量。 */
        int weight;

        /**
         * 从物品创建存档数据。
         *
         * @param item 物品
         * @return 存档物品
         */
        static SavedItem from(Item item)
        {
            SavedItem saved = new SavedItem();
            saved.name = item.getName();
            saved.description = item.getDescription();
            saved.weight = item.getWeight();
            return saved;
        }

        /**
         * 还原为游戏物品。
         *
         * @return 物品对象
         */
        Item toItem()
        {
            return new Item(name, description, weight);
        }
    }
}
