# 软件工程实践一 报告

## 基于命令模式重构的 World of Zuul 文本冒险游戏

| 项目 | 内容 |
|---|---|
| 姓名 | 刘嘉慧 |
| 学号 | 1024003344 |
| 班级 | 软件2402 |
| GitHub 用户名 | liujiahui12 |
| 个人仓库 | https://github.com/liujiahui12/world-of-zuul-1-template |
| 完成日期 | 2026 年 12 月 |

---

## 摘要

本实验以 Java 文本冒险游戏 World of Zuul 为基础，完成了代码阅读、结构分析、Javadoc 标注、命令分派重构、功能扩充、单元测试和持续集成等实践任务。

原始工程使用 `Game.processCommand()` 中的 `if-else` 链分派命令，命令词表又与执行逻辑分离，新增命令需要同时修改多个位置，扩展性和可测试性较差。本实验引入 `CommandHandler` 接口和 `CommandRegistry` 注册表，把“命令识别”和“命令执行”解耦，使新增命令只需要增加处理器并完成注册。

在功能方面，本实验先完成了房间物品与 `look` 命令、`Player` 背包与负重系统（含 `take`、`drop`、`drop all`、`items`、`eat cookie`）以及多级 `back` 回退功能，随后继续增加随机传送房间、毕业证书胜利条件、`map` 地图命令、Swing 图形界面、房间/物品图片和 SQLite 本地登录与存档。项目使用 JUnit 5 编写了 55 个单元测试，并通过 GitHub Actions 在 JDK 17 环境中自动执行 `mvn clean verify` 和 Javadoc 生成。

**关键词：** World of Zuul；命令模式；Javadoc；单元测试；GitHub Actions；Swing；SQLite

---

## 1 项目概述

### 1.1 项目背景

World of Zuul 是一个以文本交互方式运行的探险类游戏。玩家通过输入命令在不同房间之间移动，程序根据命令更新当前房间并输出场景信息。模板工程只包含最基本的房间、出口和命令解析功能，适合作为软件工程实践的训练对象。

本实验在个人 Fork 仓库中完成，所有开发、提交、Issue、Pull Request 和 CI 记录都保留在 GitHub 仓库中。

### 1.2 实践目标

1. 阅读并理解原始工程的类和对象关系；
2. 使用 UML 和 Javadoc 表达软件结构；
3. 识别原始设计中的扩展性问题，完成命令分派重构；
4. 在保持原行为的基础上完成多项功能扩充；
5. 使用单元测试验证核心逻辑；
6. 通过 Git 分支、Issue、PR 和 CI 记录完整的软件过程。

### 1.3 完成情况

| 任务 | 完成情况 |
|---|---|
| Fork 并维护个人仓库 | 已完成 |
| 原始工程运行和结构分析 | 已完成，见 `docs/architecture.md` |
| Javadoc 标注 | 已完成，Javadoc 构建无警告 |
| 命令分派重构 | 已完成，`Game` 中不再使用命令词 `if-else` |
| 房间物品与 `look` | 已完成 |
| Player、背包、负重、物品命令 | 已完成 |
| 多级 `back` | 已完成 |
| 随机传送房间 | 已完成，进入 portal 显示 1 秒后随机传送 |
| 胜利条件 | 已完成，带 diploma 回到 outside 获胜 |
| `map` 地图命令 | 已完成 |
| Swing 图形界面与图片 | 已完成 |
| SQLite 登录与存档 | 已完成，支持玩家、存档和窗口设置 |
| 单元测试 | 已完成，共 55 个测试 |
| GitHub Actions | 已完成，master 和 PR 均构建成功 |
| README 与报告 | 已完成 |

---

## 2 原始工程结构分析

### 2.1 原始类职责

| 类 | 职责 |
|---|---|
| `Main` | 程序入口，创建 `Game` 并调用 `play()` |
| `Game` | 创建房间、维护当前房间、控制游戏循环、分派命令 |
| `Parser` | 从标准输入读取一行并转换为 `Command` |
| `Command` | 保存命令词和第二个单词 |
| `CommandWords` | 保存合法命令词并输出命令列表 |
| `Room` | 保存房间描述和方向出口 |

### 2.2 原始类图

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -Room currentRoom
        +play() void
        -processCommand(Command) boolean
        -goRoom(Command) void
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
    }
    class Command {
        -String commandWord
        -String secondWord
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll() void
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        +getExit(String) Room
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game --> Room : currentRoom
    Parser *-- CommandWords : 持有
    Parser ..> Command : 创建
    Game ..> Command : 使用
    Room --> Room : exits
```

### 2.3 原始设计中的主要问题

1. **命令分派硬编码。** `Game.processCommand()` 通过多个 `if-else` 比较命令字符串，而合法命令又定义在 `CommandWords` 中，新增命令需要同时修改多个位置。
2. **可测试性不足。** `Parser` 直接绑定 `System.in`，`Game` 直接输出到 `System.out`，命令处理方法多为 `private`，业务逻辑难以脱离控制台测试。
3. **输入处理不健壮。** 输入流结束时会抛出 `NoSuchElementException`；命令区分大小写；多余参数被静默忽略。
4. **房间出口顺序不稳定。** `Room` 使用 `HashMap` 保存出口，遍历 `keySet()` 时输出顺序不保证固定。
5. **缺少领域模型和工程化支撑。** 没有物品、玩家、背包、历史路径等概念，也没有单元测试。

这些问题为后续的重构和功能扩充提供了明确方向。

---

## 3 设计改进：从 if-else 到命令注册表

### 3.1 设计目标

在保持 `help`、`go`、`quit` 原有行为不变的前提下：

- 把命令识别和命令执行分离；
- 新增命令时不再修改 `Game` 中的长分支；
- 让 `help` 列表和实际命令使用同一份数据源；
- 为后续增加 `look`、`take`、`back` 等命令提供统一的扩展点。

### 3.2 新结构

新增命令处理器接口：

```java
@FunctionalInterface
public interface CommandHandler
{
    boolean execute(Game game, Command command);
}
```

新增 `CommandRegistry`，内部使用 `LinkedHashMap` 保存“命令词 → 处理器”：

```java
private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();

public CommandRegistry()
{
    register("go", new GoCommand());
    register("look", new LookCommand());
    register("back", new BackCommand());
    register("take", new TakeCommand());
    register("drop", new DropCommand());
    register("items", new ItemsCommand());
    register("eat", new EatCommand());
    register("quit", new QuitCommand());
    register("help", new HelpCommand());
}
```

`Parser` 只负责把输入转换为 `Command`，并通过注册表判断命令词是否合法；`Game` 通过注册表查找处理器：

```java
CommandHandler handler = commands.getHandler(command.getCommandWord());

if (handler == null) {
    System.out.println("I don't know what you mean...");
    return false;
}

return handler.execute(this, command);
```

### 3.3 重构前后对比

| 维度 | 重构前 | 重构后 |
|---|---|---|
| 命令分派 | `Game.processCommand()` 中的 `if-else` 链 | `CommandRegistry` 查找 `CommandHandler` |
| 新增命令 | 修改 `CommandWords` 和 `Game` 多个位置 | 新增处理器并注册一次 |
| 帮助列表 | `CommandWords.validCommands` | 注册表的命令词集合 |
| 命令执行 | 集中在 `Game` | 分散到各命令处理器 |
| 单元测试 | 难以单独测试命令 | 可以测试注册表和处理器 |

这次重构没有改变 `help`、`go`、`quit` 的外部行为，原有回归测试和手动运行都保持一致。

---

## 4 功能扩充

### 4.1 房间物品与 `look`

#### 需求

房间可以存放任意数量物品；每个物品有名称、描述和重量；玩家可以用 `look` 查看当前房间的完整信息。

#### 设计

- 新增 `Item` 类，保存名称、描述和非负整数重量；
- `Room` 增加 `Map<String, Item>`，按添加顺序保存物品；
- 同一房间内物品名称唯一；
- 新增 `LookCommand`，调用 `Game.look()`；
- `look` 输出房间描述、出口、物品列表和房间物品总重量。

#### 初始物品

| 房间 | 物品 | 重量 | 用途 |
|---|---|---|---|
| lab | `cookie` | 1 kg | 后续 `eat cookie` 使用 |
| office | `notebook` | 2 kg | 普通物品 |
| office | `printer` | 12 kg | 演示负重上限 |

#### 测试

`RoomItemTest` 覆盖房间物品增删查、重名拒绝和总重量计算；`GameLookTest` 覆盖空房间和有物品房间的 `look` 输出。

### 4.2 Player、背包与负重

#### 需求

玩家保存姓名、当前房间、背包和负重上限；可以拾取和丢弃物品；超重时给出提示；可以查看房间和背包；魔法饼干可以增加负重。

#### 设计

新增 `Player` 类：

- 当前房间由 `Player` 保存，`Game` 不再单独维护 `currentRoom`；
- 背包使用 `LinkedHashMap`，按拾取顺序保存物品；
- 初始负重上限为 10 kg；
- 玩家可以通过 `canCarry()` 判断是否超重；
- 吃 cookie 后移除该物品，并调用 `increaseMaxWeight(5)`。

新增 4 个命令处理器，支持 5 种命令形式：

| 命令 | 处理器 | 行为 |
|---|---|---|
| `take <item>` | `TakeCommand` | 从当前房间拾取物品 |
| `drop <item>` | `DropCommand` | 丢弃指定物品 |
| `drop all` | `DropCommand` | 丢弃全部物品 |
| `items` | `ItemsCommand` | 显示房间物品和玩家背包 |
| `eat` | `EatCommand` | 吃饼干，负重上限 +5 kg |

超重判断示例：

```java
if (!player.canCarry(item)) {
    System.out.println("You cannot carry the " + itemName + ".");
    return;
}
```

#### 测试

`PlayerTest` 覆盖负重、背包增删、重名和容量增加；`InventoryCommandTest` 覆盖拾取、超重、丢弃、全部丢弃、吃饼干和 `items` 输出。

### 4.3 多级 `back`

#### 需求

玩家每次成功移动时记录原房间；执行 `back` 可以逐层回退；历史为空时给出提示。

#### 设计

- 在 `Player` 中使用 `Deque<Room>` 保存房间历史；
- `Game.goRoom()` 在移动成功前调用 `player.rememberRoom(oldRoom)`；
- `Game.goBack()` 从历史栈弹出上一个房间；
- `back` 不把当前房间重新压栈，因此可以连续回退；
- 失败移动不写入历史；
- 回退后再次移动，按新路径继续记录。

```java
void goBack()
{
    if (!player.hasPreviousRoom()) {
        System.out.println("You are at the beginning. There is no way back.");
        return;
    }

    player.setCurrentRoom(player.popPreviousRoom());
    System.out.println(player.getCurrentRoom().getLongDescription());
}
```

#### 测试

`BackCommandTest` 覆盖：起点回退、单级回退、多级回退、失败移动不记录、回退后重新移动。

### 4.4 最终结构

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -Player player
        -CommandRegistry commands
        +play() void
        +look() void
        +goBack() void
    }
    class Parser {
        -CommandRegistry commands
        -Scanner reader
        +getCommand() Command
    }
    class Command {
        -String commandWord
        -String secondWord
    }
    class CommandHandler {
        <<interface>>
        +execute(Game, Command) boolean
    }
    class CommandRegistry {
        -Map~String,CommandHandler~ handlers
        +register(String, CommandHandler) void
        +getHandler(String) CommandHandler
        +isCommand(String) boolean
    }
    class Player {
        -String name
        -Room currentRoom
        -Map~String,Item~ inventory
        -Deque~Room~ roomHistory
        -int maxWeight
        +canCarry(Item) boolean
        +addItem(Item) void
        +removeItem(String) Item
        +increaseMaxWeight(int) void
    }
    class Room {
        -String description
        -Map~String,Room~ exits
        -Map~String,Item~ items
        +addItem(Item) void
        +getItems() Collection
    }
    class Item {
        -String name
        -String description
        -int weight
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game *-- CommandRegistry : 持有
    Game *-- Player : 持有
    Parser --> CommandRegistry : 校验命令
    Parser ..> Command : 创建
    CommandRegistry o-- CommandHandler : 注册
    Game ..> CommandHandler : 执行
    Game ..> Command : 使用
    Player --> Room : currentRoom
    Player o-- Item : inventory
    Room o-- Item : items
    Room "1" --> "0..*" Room : exits
```

### 4.5 M4 扩展功能

在 v1.0.0 的基础上，项目继续完成了随机传送、胜利条件、地图命令、图形界面和 SQLite 存档。

#### 随机传送

`Room` 增加 `transport` 标记。进入 `portal` 后，`Game.goRoom()` 先显示传送房间，通过 `GameIO.pause()` 停留约 1 秒，再由 `transportPlayer()` 选择随机目的地。目的地排除 `portal` 和进入前的房间；传送前记录原房间，因此 `back` 可以回到 `theater`。

#### 胜利条件

`office` 中增加 0 kg 的 `diploma`。玩家带着毕业证书回到起点 `outside` 时，`Game.checkWin()` 设置胜利标记。`GoCommand` 和 `BackCommand` 返回 `hasWon()`，从而结束游戏循环。

#### `map` 命令

`MapCommand` 调用 `Game.showMap()`，输出全部房间、出口和当前房间 `*` 标记，并标记 `[transport]` 房间。`Room.getExitDirections()` 返回只读方向集合，便于输出稳定排序后的地图。

#### Swing 图形界面

为了避免游戏逻辑依赖控制台，新增 `GameIO` 抽象：

```mermaid
classDiagram
    class GameIO {
        <<interface>>
        +readLine(String) String
        +print(String) void
        +println(String) void
        +pause(long) void
    }
    class ConsoleGameIO
    class SwingGameIO
    class GameWindow
    class RoomImagePanel
    class RoomImages
    class ItemImages

    GameIO <|.. ConsoleGameIO
    GameIO <|.. SwingGameIO
    GameWindow --> SwingGameIO
    GameWindow --> RoomImagePanel
    RoomImagePanel ..> RoomImages
    GameWindow ..> ItemImages
```

`GameWindow` 使用左右分栏：左侧输出和命令输入，右侧房间图片、出口按钮、物品按钮、背包和负重。右侧宽度在 520～820 px 之间自适应，图片按比例缩放并居中。房间图片来自 Pexels，物品图标来自 Bootstrap Icons，来源记录在 `docs/assets.md`。

#### SQLite 登录与存档

新增 `GameDatabase`，使用 SQLite 建立三张表：

| 表 | 作用 |
|---|---|
| `players` | 玩家档案 |
| `saves` | 序列化后的 `GameSave` |
| `settings` | 窗口尺寸等设置 |

`GameSave` 保存玩家姓名、当前房间、背包、负重、房间物品、回退历史和胜利状态；`Game.createSave()` 和 `Game.restore()` 负责对象与存档之间的转换。GUI 启动时输入玩家名，底部提供 Save / Load 按钮，数据库文件位于用户目录，不进入仓库。

---

## 5 单元测试与持续集成

### 5.1 测试策略

测试使用 JUnit 5，重点覆盖：

- 模型对象：`Item`、`Room`、`Player`；
- 命令基础设施：`CommandRegistry`、`Parser`；
- 命令行为：`look`、`take`、`drop`、`drop all`、`items`、`eat cookie`、`back`、`map`；
- 扩展功能：随机传送、胜利条件、物品图标、存档恢复；
- 持久化：SQLite 登录、设置、存档序列化；
- 边界情况：空房间、空背包、超重、刚好满重、空历史、无效移动、未知命令、空输入。

控制台测试通过 `System.setOut` 捕获输出；`ParserTest` 通过实现 `GameIO` 的测试替身注入输入，不再依赖 `System.setIn`。

### 5.2 测试统计

| 测试类 | 测试数 | 覆盖内容 |
|---|---:|---|
| `BackCommandTest` | 5 | 单级/多级回退、空历史、失败移动、回退后重新移动 |
| `CommandRegistryTest` | 3 | 命令顺序、未知命令、扩展注册 |
| `GameLookTest` | 2 | 空房间/有物品房间的 `look` |
| `InventoryCommandTest` | 6 | 拾取、超重、丢弃、全部丢弃、吃饼干、`items` |
| `ItemTest` | 3 | 属性、空名称、负重量 |
| `ParserTest` | 5 | 正常命令、无参数、未知命令、多余参数、空输入 |
| `PlayerTest` | 6 | 状态、背包、容量、重名、增加上限 |
| `RoomItemTest` | 5 | 增删查、重名、总重量、空房间 |
| `RoomTest` | 3 | 描述、已知出口、未知出口 |
| `TransportRoomTest` | 3 | 传送标记、随机传送、回退 |
| `WinConditionTest` | 3 | 无证书、仅拿证书、带证书回起点 |
| `MapCommandTest` | 2 | 房间与当前位置、出口输出 |
| `HelpOutputTest` | 1 | 帮助命令输出 |
| `ItemImagesTest` | 2 | 物品图标、缺失占位图 |
| `GameSaveTest` | 2 | 房间/背包/物品/历史恢复 |
| `GameDatabaseTest` | 3 | 登录、设置、空用户名 |
| `GameDatabaseSaveTest` | 1 | SQLite 存档往返 |
| **合计** | **55** | 模型、扩展功能、GUI 资源和持久化 |

### 5.3 GitHub Actions

新增 `.github/workflows/maven.yml`，在 push 到 `master`、向 `master` 提交 PR 或手动触发时运行。

```yaml
on:
  push:
    branches: [ master ]
  pull_request:
    branches: [ master ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v5
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '17'
          cache: maven
      - run: mvn -B clean verify
      - run: mvn -B javadoc:javadoc
```

CI 结果：

- 早期 PR #15 的 `Java CI` 构建成功；
- M4 各功能 PR 的 `Java CI` 均构建成功；
- 合并到 `master` 后再次触发构建；
- 当前构建内容包括 55 个测试和 Javadoc 生成。

原模板中的 `super-linter@v4` 已过时，且 fork 后长期未运行，因此被替换为可执行的 Maven CI 工作流。

### 5.4 本地验证命令

```powershell
mvn clean verify
mvn javadoc:javadoc
mvn package
java -jar target\world-of-zuul-1.2.0.jar
java -cp target\world-of-zuul-1.2.0.jar cn.edu.whut.sept.zuul.ui.GuiMain
```

---

## 6 项目管理与 Git 过程

### 6.1 Issue 与里程碑

仓库建立了 4 个里程碑：

- M1 工程化与文档；
- M2 重构与功能；
- M3 测试与交付；
- M4 功能增强：随机传送、胜利条件、地图、GUI、物品图标与本地存档。

核心 Issue：

1. 引入 Maven 与 JUnit 5；
2. 完成结构分析、UML 与 Javadoc；
3. 用命令对象替代 `processCommand()` 的 `if-else`；
4. 房间物品与 `look`；
5. Player 背包、负重与物品交互；
6. 多级 `back`；
7. 补充测试并配置 GitHub Actions；
8. 完成项目文档与最终验收；
9. 随机传送房间、胜利条件、`map` 命令；
10. Swing 基础界面、侧栏、房间图片和物品图标；
11. SQLite 本地登录与存档；
12. 游戏窗口图标。

### 6.2 分支与 Pull Request

| 阶段 | 分支 | PR | 说明 |
|---|---|---|---|
| 基线 | `master` | — | 基线运行记录 |
| Maven 工程化 | `chore/1-maven-junit` | [#9](https://github.com/liujiahui12/world-of-zuul-1-template/pull/9) | Maven、JUnit、目录迁移 |
| 结构分析与注释 | `docs/2-architecture-javadoc` | [#10](https://github.com/liujiahui12/world-of-zuul-1-template/pull/10) | UML、Javadoc、包注释 |
| 命令重构 | `refactor/3-command-dispatch` | [#11](https://github.com/liujiahui12/world-of-zuul-1-template/pull/11) | `CommandHandler`、`CommandRegistry` |
| 物品与 `look` | `feature/4-items-look` | [#12](https://github.com/liujiahui12/world-of-zuul-1-template/pull/12) | Item、Room 物品、`look` |
| Player | `feature/5-player-inventory` | [#13](https://github.com/liujiahui12/world-of-zuul-1-template/pull/13) | 背包、负重、`take`、`drop`、`eat` |
| `back` | `feature/6-back-command` | [#14](https://github.com/liujiahui12/world-of-zuul-1-template/pull/14) | 房间历史、多级回退 |
| 测试与 CI | `ci/7-tests-and-actions` | [#15](https://github.com/liujiahui12/world-of-zuul-1-template/pull/15) | ParserTest、Actions、README |
| 最终报告 v1.0 | `docs/8-final-report` | [#16](https://github.com/liujiahui12/world-of-zuul-1-template/pull/16) | REPORT.md、v1.0.0 |
| 随机传送 | `feature/17-transport-room` | [#18](https://github.com/liujiahui12/world-of-zuul-1-template/pull/18) | portal、随机目的地、回退 |
| 胜利条件 | `feature/19-win-condition` | [#20](https://github.com/liujiahui12/world-of-zuul-1-template/pull/20) | diploma、回到 outside 获胜 |
| 地图命令 | `feature/21-map-command` | [#22](https://github.com/liujiahui12/world-of-zuul-1-template/pull/22) | `map`、出口方向 |
| Swing 基础界面 | `feature/23-gui` | [#24](https://github.com/liujiahui12/world-of-zuul-1-template/pull/24) | GameIO、SwingGameIO、GameWindow |
| GUI 侧栏 | `feature/25-gui-panels` | [#26](https://github.com/liujiahui12/world-of-zuul-1-template/pull/26) | 房间/背包/出口按钮 |
| 房间图片 | `feature/27-room-images` | [#28](https://github.com/liujiahui12/world-of-zuul-1-template/pull/28) | RoomImages、占位图 |
| 图片素材 | `assets/room-images` | [#29](https://github.com/liujiahui12/world-of-zuul-1-template/pull/29) | Pexels 房间图片与来源 |
| GUI 布局优化 | `feature/30-ui-actions` | [#31](https://github.com/liujiahui12/world-of-zuul-1-template/pull/31) | 响应式图片、按钮与传送停留 |
| 物品图标 | `feature/32-item-icons` | [#33](https://github.com/liujiahui12/world-of-zuul-1-template/pull/33) | Bootstrap 图标与右侧布局 |
| SQLite 存档 | `feature/34-sqlite` | [#35](https://github.com/liujiahui12/world-of-zuul-1-template/pull/35) | 登录、GameSave、Save/Load |
| 窗口图标 | `feature/36-app-icon` | [#37](https://github.com/liujiahui12/world-of-zuul-1-template/pull/37) | 学士帽应用图标 |

每个功能阶段都使用独立分支和 Pull Request，PR 正文使用 `Closes #编号` 关联 Issue，合并后删除分支。这样可以在仓库中保留任务规划、代码变更、评审和合并记录。

### 6.3 提交规范

提交信息采用“类型: 内容”的形式：

```text
docs: 记录基线运行与初步观察
build: migrate project to Maven
test: add Room unit tests
refactor: introduce command handlers and registry
feat: add look command and initial room items
test: cover inventory commands
feat: add multi-level back command
feat: add random transport room
feat: add Swing GUI
feat: add SQLite profile database
feat: integrate SQLite login and save/load
assets: add room images
ci: replace template linter with Maven workflow
```

常见类型包括 `docs`、`build`、`test`、`refactor`、`feat`、`assets`、`ci` 和 `style`。

### 6.4 过程中遇到的问题及处理

| 问题 | 处理方式 |
|---|---|
| 文件末尾缺少换行 | 统一补充，并在后续提交中检查 |
| 测试文件误放在 `src/main/java` | 移动到 `src/test/java` 后测试通过 |
| Javadoc 默认构造器警告 | 为命令处理器和 `Main` 增加显式构造器 |
| GitHub Actions 未运行 | 在仓库 Actions 页面启用 workflows |
| 推送被拒绝，缺少 workflow scope | 使用带 `workflow` 权限的 Personal Access Token 重新认证 |
| 网络间歇性超时 | 等待网络恢复后重试 push/pull |

---

## 7 运行与演示

### 7.1 构建

```powershell
mvn clean verify
mvn package
```

### 7.2 启动

控制台版：

```powershell
java -jar target\world-of-zuul-1.2.0.jar
```

图形界面版：

```powershell
java -cp target\world-of-zuul-1.2.0.jar cn.edu.whut.sept.zuul.ui.GuiMain
```

`mvn package` 生成的 jar 已通过 shade plugin 包含 SQLite JDBC 依赖和图片资源。

### 7.3 示例流程

```text
map
go south
look
take cookie
items
go east
take printer
eat cookie
take printer
items
drop all
look
back
quit
```

预期行为：

- `map` 显示全部房间和当前位置；
- `lab` 中有 cookie，`office` 中有 notebook、printer 和 diploma；
- 负重 10 kg 时无法拿 printer；
- 吃 cookie 后负重上限变为 15 kg，可以拿 printer；
- `items` 同时显示房间物品和背包物品；
- `drop all` 把物品放回当前房间；
- `back` 可以逐层返回上一个房间。

传送和胜利路线：

```text
go east
go south      # 进入 portal，显示 1 秒后随机传送
back          # 回到 theater
```

拿到 `diploma` 后回到 `outside` 触发胜利。

### 7.4 命令列表

| 命令 | 说明 |
|---|---|
| `help` | 显示帮助和命令列表 |
| `go <direction>` | 移动到指定方向的房间 |
| `look` | 查看当前房间、出口和物品 |
| `map` | 显示所有房间、出口和当前位置 |
| `back` | 返回上一个房间，可连续使用 |
| `take <item>` | 拾取当前房间物品 |
| `drop <item>` | 丢弃指定物品 |
| `drop all` | 丢弃全部物品 |
| `items` | 查看房间物品和玩家背包 |
| `eat cookie` | 吃掉魔法饼干，负重上限增加 5 kg |
| `quit` | 退出游戏 |

GUI 还提供 `Look`、`Items`、`Map`、`Help`、`Save`、`Load`、`Quit` 按钮，以及出口、Take、Drop、Eat 按钮。

### 7.5 运行截图

本地玩家登录：

![GUI 登录](docs/images/gui-login.png)

主界面：

![GUI 主界面](docs/images/gui-main.png)

房间图片与物品图标总览：

![房间图片](docs/images/room-contact-sheet.png)

![物品图标](docs/images/item-icons-preview.png)

---

## 8 总结与反思

### 8.1 主要收获

1. **理解了设计原则的实际作用。** 命令分派重构让我直观看到开闭原则和单一职责原则如何影响扩展成本。
2. **学会了用测试保护重构。** 先建立基线行为，再增加测试，重构后通过回归测试确认行为没有改变。
3. **掌握了 Git 过程化开发。** Issue、分支、提交、PR、合并和 CI 构成了完整的开发闭环，而不是最后一次性上传代码。
4. **认识到文档和注释也是代码质量的一部分。** UML、Javadoc 和 README 让结构、职责和运行方式更容易被他人理解。
5. **经历了真实的工程问题。** 换行符、测试目录、Javadoc 警告、Actions 权限和网络问题都需要定位和解决，这些过程本身就是实践的一部分。
6. **关注依赖和 CI 的维护。** 将 GitHub Actions 的 `checkout` 和 `setup-java` 升级到 v5，避免继续依赖已弃用的 Node 20 运行环境。

### 8.2 仍然存在的不足

1. `Game` 仍然承担较多职责，包含房间创建、命令执行辅助、存档转换和输出逻辑，后续可以继续拆分。
2. 当前是**单机**游戏，没有网络多人模式；玩家登录是本地用户名档案，不做密码认证。
3. 图形界面已经可用，但视觉细节和交互仍可继续打磨，例如主题切换、动画和更完整的键盘操作。
4. 测试重点在模型、命令、存档和数据库层，`GameWindow` 的 Swing 交互测试仍以手工验证为主。
5. SQLite 数据库目前是单文件本地存储，尚未处理多用户并发和数据库迁移。

### 8.3 后续改进方向

- 将房间创建逻辑抽取为地图构建器；
- 为 `Game` 和 GUI 增加更完整的集成测试；
- 增加主题切换、音效和更多动画；
- 增加网络多人模式或云端存档；
- 继续完善代码覆盖率报告和发布流程。

---

## 参考文献

1. World of Zuul 模板仓库：  
   https://github.com/wutaise/world-of-zuul-1-template
2. 《Java 程序设计》教材第 7 章“类的设计”，World of Zuul 案例。
3. JUnit 5 User Guide：  
   https://junit.org/junit5/docs/current/user-guide/
4. Apache Maven Documentation：  
   https://maven.apache.org/guides/
5. GitHub Actions Documentation：  
   https://docs.github.com/actions
6. Mermaid Documentation：  
   https://mermaid.js.org/
7. SQLite JDBC：
   https://github.com/xerial/sqlite-jdbc
8. Bootstrap Icons：
   https://icons.getbootstrap.com/
9. Pexels License：
   https://www.pexels.com/zh-cn/license/

---

## 附录 A 项目结构

```text
world-of-zuul-1-template/
├─ .github/workflows/maven.yml
├─ docs/
│  ├─ architecture.md
│  ├─ baseline.md
│  ├─ assets.md
│  └─ images/
├─ src/
│  ├─ main/java/cn/edu/whut/sept/zuul/
│  │  ├─ command handlers（Go/Look/Map/Back/Take/Drop/Items/Eat/Quit/Help）
│  │  ├─ Command.java / CommandHandler.java / CommandRegistry.java
│  │  ├─ ConsoleGameIO.java / GameIO.java
│  │  ├─ Game.java / GameSave.java
│  │  ├─ Item.java / Player.java / Room.java
│  │  ├─ Main.java / Parser.java
│  │  ├─ persistence/GameDatabase.java
│  │  └─ ui/
│  │     ├─ GameWindow.java / GuiMain.java
│  │     ├─ SwingGameIO.java
│  │     ├─ RoomImagePanel.java / RoomImages.java
│  │     └─ ItemImages.java
│  ├─ main/resources/images/
│  │  ├─ app-icon.png
│  │  ├─ items/
│  │  └─ rooms/
│  └─ test/java/cn/edu/whut/sept/zuul/
│     ├─ 模型与命令测试
│     ├─ TransportRoomTest / WinConditionTest / MapCommandTest
│     ├─ GameSaveTest / GameDatabaseSaveTest
│     ├─ ItemImagesTest / HelpOutputTest
│     └─ persistence/GameDatabaseTest.java
├─ pom.xml
├─ README.md
└─ REPORT.md
```

## 附录 B 关键链接

- 个人仓库：https://github.com/liujiahui12/world-of-zuul-1-template
- Issues：https://github.com/liujiahui12/world-of-zuul-1-template/issues
- Pull Requests：https://github.com/liujiahui12/world-of-zuul-1-template/pulls
- Actions：https://github.com/liujiahui12/world-of-zuul-1-template/actions
- 原始结构分析：[docs/architecture.md](docs/architecture.md)
- 基线记录：[docs/baseline.md](docs/baseline.md)
- 图片与图标来源：[docs/assets.md](docs/assets.md)
