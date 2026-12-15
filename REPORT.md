# 软件工程实训任务一报告

## 一、样例工程的阅读与描述

### 1.1 运行样例工程

样例使用 JDK 24 编译运行，入口为 `cn.edu.whut.sept.zuul.Main`：

```powershell
java -cp out/production/world-of-zuul-1-template cn.edu.whut.sept.zuul.Main
```

启动后程序输出欢迎信息和当前房间描述，并循环等待命令。实际运行一遍后的认识：

- 输入 `help`：打印帮助文字，并列出可用命令 `go`、`quit`、`help`。
- 输入 `go east`：从起点 outside 进入 lecture theater；此时可用出口只有 west。
- 输入 `go west`：回到 outside。
- 输入 `go south`：进入 computing lab；再输入 `go east` 进入 computing admin office。
- 输入 `look`：模板里没有该命令，提示 `I don't know what you mean...`。
- 输入 `quit`：结束循环，输出告别语后退出程序。

### 1.2 工程的部件组成

工程共有 6 个 Java 类，均在 `cn.edu.whut.sept.zuul` 包下，按职责可分为以下几部分：

| 类 | 职责 | 在程序中的角色 |
| --- | --- | --- |
| `Main` | 程序入口，创建 `Game` 并调用 `play()` | 启动器 |
| `Game` | 创建房间迷宫、持有当前房间；运行命令主循环；分派并执行 `help`、`go`、`quit` 三类命令 | 游戏主控 |
| `Parser` | 用 `Scanner` 读取一行输入，切分出第一、二个词；判断第一个词是否为合法命令，生成 `Command` 对象 | 输入解析 |
| `CommandWords` | 保存合法命令词表 `go`、`quit`、`help`，提供命令合法性与命令列表输出 | 命令词表 |
| `Command` | 保存一条命令的第一个词和第二个词；提供是否未知、是否有第二词的判断 | 命令数据对象 |
| `Room` | 保存房间描述和 `HashMap<String, Room>` 类型的出口表；支持设置、查询出口，生成长/短描述 | 房间与地图连接 |

房间之间的连接关系（由 `Game.createRooms()` 建立，箭头表示可通行方向）如下表；例如从 outside 输入 `go south` 可进入 lab，但在 lab 输入 `go south` 找不到出口，因为 lab 只有 north、east 两个出口。

| 房间 | 描述 | 出口 |
| --- | --- | --- |
| outside | outside the main entrance of the university | east → theater，south → lab，west → pub |
| theater | in a lecture theater | west → outside |
| pub | in the campus pub | east → outside |
| lab | in a computing lab | north → outside，east → office |
| office | in the computing admin office | west → lab |

游戏开始时玩家位于 outside，所有出口都是双向的。

### 1.3 类结构图（UML 类图）

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        -createRooms() void
        +play() void
        -printWelcome() void
        -processCommand(Command command) boolean
        -printHelp() void
        -goRoom(Command command) void
        -quit(Command command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class CommandWords {
        -String[] validCommands
        +isCommand(String aString) boolean
        +showAll() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class Room {
        -String description
        -HashMap~String,Room~ exits
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        +getExit(String direction) Room
    }

    Main ..> Game : 创建并调用 play()
    Game --> Parser : 持有 parser
    Game --> Room : currentRoom
    Game ..> Room : createRooms() 创建 5 个房间
    Parser --> CommandWords : 持有 commands
    Parser ..> Command : getCommand() 生成
    Room --> Room : exits 指向相邻房间
```

### 1.4 主要运行流程

1. `Main.main()` 执行 `new Game()`，再调用 `game.play()`。
2. `Game` 构造时先调用 `createRooms()` 创建 5 个房间、互相设置出口，并把 `currentRoom` 设为 outside；随后创建 `Parser`。
3. `play()` 先 `printWelcome()` 打印欢迎语与当前房间长描述，然后进入 `while (!finished)` 主循环。
4. 每轮循环调用 `parser.getCommand()`：`Parser` 输出提示符 `> `，读取一行输入并交给 `Scanner` 分词，最多取前两个词；若第一个词在 `CommandWords` 中合法则生成 `new Command(word1, word2)`，否则生成第一个词为 `null` 的命令。
5. `Game.processCommand()` 先判断是否未知命令；再按第一个词分派：
   - `help`：调用 `printHelp()`，通过 `parser.showCommands()` 打印命令词表；
   - `go`：调用 `goRoom()`，没有第二个词时提示 `Go where?`；否则用 `currentRoom.getExit(direction)` 查找相邻房间，找到则更新 `currentRoom` 并打印长描述，找不到提示 `There is no door!`；
   - `quit`：调用 `quit()`，若带了额外参数只提示 `Quit what?` 并继续游戏，否则返回 true 结束循环。
6. 循环结束后打印告别语，程序退出。

### 1.5 初步观察（为后续标注与扩充留下笔记）

- 命令分派在 `processCommand()` 中使用 if-else 链，新增命令需要修改该方法，扩展性较差（与 README 的提示一致）。
- 房间和出口用 `setExit` 在 `Game.createRooms()` 中手工硬编码建立，`Room` 只依赖 `HashMap` 保存邻接关系；若两个房间互相 `setExit` 时参数写错，容易出现单向出口。
- `Parser` 只取输入的前两个词，之后的词被忽略；`CommandWords` 的命令列表是静态数组，新增命令需要同时改词表和 `processCommand()`。
- `Room.getExitString()` 通过字符串拼接逐个追加出口，多次拼接会产生临时字符串，可用 `StringBuilder` 改进。
- 原模板没有 `look`、`back` 等命令，也没有物品、玩家等类，可扩展空间大。
- `Game.processCommand()` 用 `commandWord.equals(...)` 逐个比较命令词，新增命令要同时改多个地方，可考虑改成命令对象或枚举。

## 二、代码标注

按任务要求，我在 `src/cn/edu/whut/sept/zuul/` 下新增了 `package-info.java`，给包补了说明；其余 6 个类也参照 `Game` 的写法补齐了 Javadoc，包括类说明、字段说明以及方法的功能、`@param` 和 `@return`。主循环、命令分派、出口查找、输入分词这些地方比较容易看混，我另外加了行内注释。

这次只改注释，没有动程序逻辑。用 `javadoc` 生成过文档，格式能正常解析；重新编译后运行了一遍，`help`、`go`、`quit` 的行为和原来一样。

## 三、样例工程的设计改进

### 3.1 命令分派方式的改进

原来的 `Game.processCommand()` 用一串 if-else 根据命令词决定调用哪个方法，`CommandWords` 里又单独维护了一份命令词数组。每加一个命令，至少要改命令分派、命令词表两个地方，命令一多这个方法会越来越长，也容易漏改。

我改成了“命令处理器 + 映射表”的写法：

- 新增 `CommandHandler` 接口，里面只有一个 `execute(Command)` 方法，返回布尔值表示游戏是否要结束。
- `Game` 中用 `LinkedHashMap<String, CommandHandler>` 保存命令词和处理器，在 `createCommandHandlers()` 里登记 `go`、`quit`、`help` 三个命令。`processCommand()` 只负责按命令词查处理器并执行。
- `Parser` 和 `CommandWords` 不再自己写死命令词，而是接收 `Game` 映射表中的命令词集合。这样新增命令只需要在 `createCommandHandlers()` 中登记一次，解析、帮助列表和命令执行都会生效。
- 映射表用 `LinkedHashMap`，`help` 输出命令的顺序仍然是 `go`、`quit`、`help`。

改完后用同一组输入（`help`、`go east`、`go west`、`go north`、`go`、`look`、`quit now`、`quit`）分别运行改动前后的程序，输出逐行一致；编译和 `javadoc` 生成也都通过了。

## 四、功能扩充

### 4.1 back 命令

原模板走错房间后只能重新输入方向回去。我照着 README 里第 2、3 个扩充点实现了 `back` 命令，并让它支持连续回退：

- 在 `Game` 中增加 `roomHistory`（`ArrayDeque<Room>` 实现）。每次 `go` 成功进入新房间时，把离开的旧房间压入栈中；`go` 失败（没写方向或没有门）时不做记录。
- `back` 命令从栈顶取出上一个房间，把 `currentRoom` 改回去并打印该房间的描述，因此连续输入 `back` 可以一层层退回到起点。
- 没有可返回的房间时提示 `You are at the beginning. There is no way back.`；`back` 后面多带参数时提示 `Back where?`。
- 在 `createCommandHandlers()` 中登记 `back` 就够了，命令词表和解析器会自动识别它，`help` 显示的命令变成 `go  back  quit  help`。

手动测试了几种情况：起点直接输入 `back`、进入房间后 `back`、连续 `back` 逐层返回、`go` 失败后 `back`，以及 `back now` 这种带多余参数的情况，输出都和预期一致。
