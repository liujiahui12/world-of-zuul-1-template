# 基线运行记录

> 记录日期：2026-12-07
>
> 本文件记录的是模板原始版本的第一次运行情况，不包含任何代码修改。

## 1. 环境

- 操作系统：Windows 11 
- JDK：JDK 21.0.8 LTS（`javac 21.0.8`）
- Git：2.55.0.windows.5
- 终端：Windows PowerShell 5.1.26100.9818
- 构建工具：无（模板未提供 Maven/Gradle，直接使用 `javac` 和 `java`）

## 2. 编译与运行命令

在项目根目录下执行：

```powershell
javac -encoding UTF-8 -d out src\cn\edu\whut\sept\zuul\*.java
java -cp out cn.edu.whut.sept.zuul.Main
```

说明：

- `-encoding UTF-8` 用于正确读取源码中的中文注释；
- `out` 是编译输出目录，不属于源代码，已由 `.gitignore` 中的 `/out/*` 忽略；
- 运行后输入 `quit` 退出游戏。

## 3. 初始地图与房间连接

游戏共有 5 个房间，起点是 `outside`。所有出口均为双向连接。

| 房间 | 游戏内描述 | 出口 |
|---|---|---|
| `outside` | outside the main entrance of the university | east → `theater`；south → `lab`；west → `pub` |
| `theater` | in a lecture theater | west → `outside` |
| `pub` | in the campus pub | east → `outside` |
| `lab` | in a computing lab | north → `outside`；east → `office` |
| `office` | in the computing admin office | west → `lab` |

房间连接关系可以简化为：

```text
             theater
                │ east
pub ── west ── outside ── south ── lab ── east ── office
```

## 4. 命令观察

| 输入 | 实际观察 |
|---|---|
| `help` | 输出固定提示语，并列出当前可用命令：`go  quit  help` |
| `go east` | 从 `outside` 进入 `theater`，并打印新房间的描述和出口 |
| `go` | 只输入 `go` 时提示 `Go where?`，玩家不移动 |
| `go north` | 在 `outside` 输入不存在的方向时提示 `There is no door!`，玩家不移动 |
| `quit` | 结束游戏，输出 `Thank you for playing.  Good bye.` |
| `quit now` | 提示 `Quit what?`，游戏继续运行，不会退出 |
| `look` | 提示 `I don't know what you mean...`，说明当前版本没有 `look` 命令 |
| `GO EAST` | 同样提示未知命令，说明命令匹配区分大小写 |
| `go east extra` | 多余单词被忽略，仍然执行 `go east` 并进入 `theater` |
| 输入流结束（EOF） | `Parser.getCommand()` 中的 `reader.nextLine()` 抛出 `NoSuchElementException`，程序异常退出 |

## 5. 初步发现的问题

1. **命令分派是硬编码的 `if-else` 链。**  
   `Game.processCommand()` 依次比较 `help`、`go`、`quit` 等字符串；可用命令又单独定义在 `CommandWords.validCommands` 中。新增命令时至少要同时修改这两个地方，容易遗漏。

2. **核心类不容易做单元测试。**  
   `Parser` 在构造函数中直接创建 `Scanner(System.in)`，`Game` 直接把结果输出到 `System.out`，而且处理命令的方法大多是 `private`。测试时很难注入输入或捕获输出。

3. **输入处理不够健壮。**  
   输入流结束时程序会因 `NoSuchElementException` 异常退出；命令区分大小写，`GO EAST` 不被识别；`go east extra` 的第三个单词会被静默忽略。

4. **游戏内容非常有限。**  
   当前只有 5 个房间和 `go`、`help`、`quit` 三个命令，没有物品、背包、`look`、`back`，也没有明确的游戏目标或胜负条件。

5. **工程化和文档不足。**  
   目前只有 `Game` 类有较完整的 Javadoc，其余类基本没有类级和方法级注释；项目没有构建文件和单元测试；现有 lint 工作流只在非 `master` 分支推送或 Pull Request 时运行。

6. **房间出口的显示顺序不稳定。**  
   `Room` 使用 `HashMap` 保存出口，`getExitString()` 直接遍历 `keySet()`，没有排序，因此不同环境下打印出的出口顺序可能不一致。
