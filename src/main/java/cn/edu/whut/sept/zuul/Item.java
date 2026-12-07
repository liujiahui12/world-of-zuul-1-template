package cn.edu.whut.sept.zuul;

/**
 * 表示房间中可以拾取的物品。
 *
 * <p>物品包含名称、描述和重量。名称在同一个房间内作为唯一标识，
 * 重量使用非负整数表示。</p>
 *
 * @author 刘嘉慧
 * @version 1.0
 */
public class Item
{
    /** 物品名称，在房间内唯一。 */
    private final String name;

    /** 物品描述。 */
    private final String description;

    /** 物品重量。 */
    private final int weight;

    /**
     * 创建一个物品。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量，不能为负数
     * @throws IllegalArgumentException 名称为空或重量为负数时
     */
    public Item(String name, String description, int weight)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("物品名称不能为空");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("物品重量不能为负数");
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }
}
