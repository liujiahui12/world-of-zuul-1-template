# World of Zuul 原始结构分析

> 分析对象：模板原始逻辑（基线提交 `bb921df`）
>
> 当前代码位于 Maven 标准目录 `src/main/java/cn/edu/whut/sept/zuul/`，但本文件分析的是重构前的原始结构，不包含后续功能扩充。

## 1. 类职责

| 类 | 职责 | 主要协作者 |
|---|---|---|
| `Main` | 程序入口。创建 `Game` 对象并调用 `play()` 启动游戏，不承担具体游戏逻辑。 | `Game` |
| `Game` | 游戏主控制器。负责创建房间和出口、创建解析器、维护当前房间、执行游戏循环、分派命令并输出结果。 | `Parser`、`Room`、`Command` |
| `Parser` | 输入解析器。从标准输入读取一行文本，按空白切分，借助 `CommandWords` 判断命令词是否合法，最后生成 `Command` 对象。 | `CommandWords`、`Command`、`Scanner` |
| `Command` | 命令数据对象。保存命令词和第二个单词，并提供未知命令判断、是否存在第二个单词等查询方法。 | 无 |
| `CommandWords` | 命令词表。维护合法命令的字符串数组，负责判断某个单词是否为合法命令，以及输出全部命令。 | 无 |
| `Room` | 房间模型。保存房间描述和出口映射，负责设置出口、查询出口以及生成房间描述文本。 | `Room` |

补充说明：

- `Game` 同时承担了“组装对象”“控制流程”“处理命令”“输出文本”等多项职责，是典型的集中式控制器。
- `Parser` 内部直接创建 `Scanner(System.in)`，与标准输入绑定。
- `Room` 的出口值仍然是 `Room` 对象，因此房间之间形成对象图，而不是简单的字符串连接表。
- `Command` 只保存数据，不包含命令执行行为。

## 2. UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -createRooms() void
        -printWelcome() void
        -processCommand(Command) boolean
        -printHelp() void
        -goRoom(Command) void
        -quit(Command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String) boolean
        +showAll() void
    }

    class Room {
        -String description
        -HashMap~String,Room~ exits
        +Room(String)
        +setExit(String, Room) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game "1" --> "1" Room : currentRoom
    Parser *-- CommandWords : 持有
    Parser ..> Command : 创建
    Game ..> Command : 使用
    Room "1" --> "0..*" Room : exits
```

说明：

- `Main` 只在 `main` 方法中创建 `Game`，因此是依赖关系。
- `Game` 在构造器中创建 `Parser` 并长期持有，可以看作组合关系。
- `Game` 通过 `currentRoom` 字段关联当前房间。
- `Parser` 在构造器中创建 `CommandWords`，并通过 `new Command(...)` 创建命令对象。
- `Game` 在 `processCommand()` 和 `goRoom()` 等方法中使用 `Command`，因此是依赖关系。
- `Room` 的 `exits` 保存其他 `Room` 对象，形成从房间到房间的自关联。

## 3. 一次命令的执行流程

以输入 `go east` 为例：

1. `Main.main()` 创建 `Game` 对象。
2. `Game` 构造器调用 `createRooms()` 创建 5 个房间并设置出口，然后创建 `Parser`。
3. `Main` 调用 `game.play()`，进入游戏主循环。
4. `Game.printWelcome()` 输出欢迎语和当前房间描述。
5. `Game` 调用 `Parser.getCommand()`，等待玩家输入。
6. `Parser` 打印提示符 `> `，读取一行文本，并按空白切分成单词。
7. `Parser` 调用 `CommandWords.isCommand("go")` 检查命令词是否合法。
8. 命令合法时，`Parser` 创建 `Command("go", "east")` 并返回给 `Game`。
9. `Game.processCommand()` 根据 `commandWord` 选择执行分支，进入 `goRoom()`。
10. `Game.goRoom()` 通过 `currentRoom.getExit("east")` 查询目标房间。
11. 如果出口存在，更新 `currentRoom` 并输出新房间的 `getLongDescription()`。
12. 主循环继续，直到 `quit` 返回 `true` 后结束。

命令执行的分支行为：

- `help`：调用 `printHelp()`，最终通过 `Parser.showCommands()` 委托给 `CommandWords.showAll()` 输出命令列表。
- `go`：缺少第二个单词时提示 `Go where?`；出口不存在时提示 `There is no door!`。
- `quit`：没有第二个单词时结束游戏；带多余参数时提示 `Quit what?` 并继续游戏。
- 未知命令：`Parser` 返回 `commandWord` 为 `null` 的 `Command`，`Game` 输出 `I don't know what you mean...`。

可以用下面的顺序图概括正常路径：

```mermaid
sequenceDiagram
    actor User as 玩家
    participant Main
    participant Game
    participant Parser
    participant CommandWords
    participant Command
    participant Room

    User->>Main: 启动程序
    Main->>Game: new Game()
    Game->>Game: createRooms()
    Game->>Parser: new Parser()
    Main->>Game: play()
    Game->>User: 输出欢迎语和当前房间

    loop 直到玩家退出
        Game->>Parser: getCommand()
        Parser->>User: 输出 "> "
        User->>Parser: 输入 "go east"
        Parser->>Parser: 按空白分词
        Parser->>CommandWords: isCommand("go")
        CommandWords-->>Parser: true
        Parser->>Command: new Command("go", "east")
        Parser-->>Game: Command
        Game->>Game: processCommand(command)
        Game->>Room: currentRoom.getExit("east")
        Room-->>Game: nextRoom
        Game->>Game: currentRoom = nextRoom
        Game->>User: 输出新房间描述
    end
```

## 4. 类之间的关系说明

### 4.1 `Main` 与 `Game`

`Main` 中没有 `Game` 字段，只在 `main()` 中创建局部变量：

```java
Game game = new Game();
game.play();
```

因此 `Main` 依赖 `Game`，但不拥有它。`Main` 的职责只是启动程序。

### 4.2 `Game` 与 `Parser`

`Game` 持有 `Parser` 字段，并在构造器中创建：

```java
parser = new Parser();
```

`Parser` 的生命周期跟 `Game` 基本一致，因此可以看作组合关系。`Game` 通过 `parser.getCommand()` 获取输入，通过 `parser.showCommands()` 输出帮助信息。

### 4.3 `Parser` 与 `CommandWords`、`Command`

`Parser` 在构造器中创建 `CommandWords`：

```java
commands = new CommandWords();
```

解析输入时，`Parser` 调用 `commands.isCommand(word1)` 校验命令词，再用 `new Command(word1, word2)` 创建命令对象。因此：

- `Parser` 组合 `CommandWords`；
- `Parser` 依赖 `Command`，因为要创建并返回它。

### 4.4 `Room` 的自关联

`Room` 内部使用：

```java
private HashMap<String, Room> exits;
```

出口的值也是 `Room`，所以一个房间可以指向另一个房间，形成 `Room --> Room` 的自关联。这个结构让房间连接可以按方向查询，但也意味着房间对象的创建和连接集中在 `Game.createRooms()` 中完成。

### 4.5 `Game` 与 `Command`、`Room`

`Game` 不保存命令历史，只在方法参数中接收 `Command`，因此是使用/依赖关系。`Game` 通过 `currentRoom` 字段保存当前房间，并通过 `getExit()` 在房间之间移动。

## 5. 原始设计中的问题

以下问题只记录现象和影响，具体改进在后续重构和功能扩充中处理。

### 5.1 命令分派是硬编码的 `if-else` 链

`Game.processCommand()` 逐个比较命令字符串，而合法命令又单独定义在 `CommandWords.validCommands` 中。新增命令时，至少要同时修改两个位置，容易遗漏，也不符合开闭原则。

### 5.2 核心类难以独立测试

`Parser` 在构造器中直接创建 `Scanner(System.in)`，`Game` 直接把结果输出到 `System.out`，而且命令处理方法大多是 `private`。测试时很难注入输入或捕获输出，导致业务逻辑很难脱离控制台进行验证。

### 5.3 输入处理不够健壮

`Parser.getCommand()` 直接调用 `reader.nextLine()`，输入流结束时会抛出 `NoSuchElementException`；命令匹配区分大小写，`GO EAST` 会被视为未知命令；`go east extra` 的第三个单词会被静默忽略。

### 5.4 房间出口的显示顺序不稳定

`Room` 使用 `HashMap` 保存出口，`getExitString()` 直接遍历 `keySet()`，没有排序。不同环境下输出的出口顺序可能不同，不利于稳定测试和输出比较。

### 5.5 缺少独立的领域模型和工程化支撑

当前只有房间和命令的基础模型，没有物品、玩家、背包、历史路径等概念，也没有单元测试和 Javadoc。`Game` 同时负责对象创建、流程控制和界面输出，职责过重，后续功能扩充会继续放大这个问题。

## 6. 小结

原始版本采用了一个直观的集中式结构：

- `Game` 是控制器和组装中心；
- `Parser` 负责把输入转换成命令；
- `CommandWords` 维护合法命令；
- `Command` 作为命令数据载体；
- `Room` 组成房间图。

这个结构足以支撑 `go`、`help`、`quit` 三个命令，但命令扩展、输入测试和领域功能扩充的成本较高。后续应先把命令分派解耦，再逐步引入物品、玩家和路径历史等模型。
