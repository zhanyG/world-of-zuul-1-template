package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 * @see Room
 * @see Parser
 */
public class Game
{
    /** 负责读取玩家输入并生成命令对象的解析器。 */
    private Parser parser;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 命令词到命令处理器的映射，保持命令词的注册顺序。 */
    private final Map<String, CommandHandler> commandHandlers = new LinkedHashMap<>();

    /** 走过的房间，用于 back 命令逐层返回；栈顶是上一个房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        // 先创建房间并连接出口，再登记命令并创建输入解析器
        createRooms();
        createCommandHandlers();
        parser = new Parser(commandHandlers.keySet());
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        currentRoom = outside;  // start game outside
    }

    /**
     * 创建命令词与对应处理器的映射表。
     *
     * <p>注册顺序同时决定 help 命令显示命令词的顺序。新增命令时只需在这里
     * 登记命令词和处理器，解析器会自动接受该命令，帮助信息也会列出它。</p>
     */
    private void createCommandHandlers()
    {
        commandHandlers.put("go", command -> {
            goRoom(command);
            return false;
        });
        commandHandlers.put("back", command -> {
            goBack(command);
            return false;
        });
        commandHandlers.put("quit", this::quit);
        commandHandlers.put("help", command -> {
            printHelp();
            return false;
        });
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        // finished 为 true 时表示玩家输入了退出命令，主循环结束
        boolean finished = false;
        while (! finished) {
            // 读取并解析一条命令，再交给 processCommand 执行
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        // 主循环结束后输出告别信息
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    private boolean processCommand(Command command)
    {
        // 命令词为空说明输入无法识别，提示后继续游戏
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        // 按命令词查找对应的处理器，再由处理器决定是否结束游戏
        CommandHandler handler = commandHandlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(command);
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        // 第二个单词就是玩家想前往的方向
        String direction = command.getSecondWord();

        // Try to leave current room.
        // 从当前房间的出口表中查找该方向对应的相邻房间
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 记下离开的房间，成功进入新房间后再更新当前位置
            roomHistory.push(currentRoom);
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行back指令，回到上一个进入过的房间。
     *
     * <p>每成功移动一次就记录一个房间，重复使用 back 可以逐层返回。
     * 已经在起点且没有可返回的房间时给出提示；该命令不接受参数。</p>
     *
     * @param command 玩家输入的back命令
     */
    private void goBack(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Back where?");
            return;
        }

        if (roomHistory.isEmpty()) {
            System.out.println("You are at the beginning. There is no way back.");
            return;
        }

        // 取出最近离开的房间并更新当前位置
        currentRoom = roomHistory.pop();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        // quit 后若还有第二个单词，说明输入格式不符合预期，暂不退出
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}