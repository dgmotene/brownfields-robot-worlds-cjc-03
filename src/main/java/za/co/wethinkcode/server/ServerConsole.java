package za.co.wethinkcode.server;

import za.co.wethinkcode.protocol.server.CommandFactory;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;

import java.util.Scanner;

/**
 * Server console interface for Robot World Server administration.
 * Provides commands for world management, robot monitoring, and server control.
 */
public class ServerConsole {
    private final Scanner scanner;
    private CommandFactory commandFactory;
    private final WorldRepository worldRepository;
    private boolean isRunning;
    private static World currentWorld;

    // ANSI
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String BOLD = "\u001B[1m";

    /**
     * Constructs a ServerConsole with the specified dependencies.
     *
     * @param scanner the Scanner for reading console input
     * @param world the current world instance
     * @param repo the world repository for persistence operations
     * @param factory the command factory for creating server commands
     */
    public ServerConsole(Scanner scanner, World world, WorldRepository repo, CommandFactory factory) {
        this.scanner = scanner;
        this.commandFactory = factory;
        this.worldRepository = repo;
        this.isRunning = true;
        currentWorld = world;
    }

    /**
     * Returns the current active world instance.
     *
     * @return the current world
     */
    public static World getCurrentWorld() {
        return currentWorld;
    }

    /**
     * Sets the initial world instance for the server.
     *
     * @param world the world to set as current
     */
    public static void setInitialWorld(World world) {
        currentWorld = world;
    }


    /**
     * Starts the server console and enters the command processing loop.
     */
    public void start() {
        System.out.println(BOLD + "\n═══════════════════════════════════════════════");
        System.out.println("   Robot World Server Console Started");
        System.out.println("═══════════════════════════════════════════════" + RESET);
        System.out.println(GREEN + " Server is up and running." + RESET);
        System.out.println(WHITE + " Type 'help' to see available commands." + RESET);

        while (isRunning) {
            System.out.print("\n" + BOLD + "Server> " + RESET);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                processCommand(input);
            }
        }
    }

    /**
     * Processes a console command and routes it to the appropriate handler.
     *
     * @param input the command input string
     */
    private void processCommand(String input) {
        String[] parts = input.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();
        String arg = parts.length > 1 ? parts[1].trim() : "";

        switch (cmd) {
            case "quit" -> handleQuitCommand();
            case "help" -> showHelp();
            case "dump" -> System.out.println(commandFactory.createDumpCommand().display());
            case "robots" -> System.out.println(commandFactory.createRobotsCommand().display());

            case "save" -> handleSaveCommand(arg);

            case "restore" -> handleRestoreCommand(arg);

            case "worlds" -> handleWorldsCommand();

            case "clear" -> handleClearCommand();

            case "purge" -> handlePurgeCommand(arg);

            default -> System.out.println(RED + "Unknown command. Type 'help'." + RESET);
        }
    }

    /**
     * Handles the purge command to remove a robot from the world.
     *
     * @param robotName the name of the robot to purge
     */
    private void handlePurgeCommand(String robotName) {
        if (robotName.isEmpty()) {
            System.out.println(RED + "Please provide the robot name to purge." + RESET);
            return;
        }

        World world = commandFactory.world();
        Robot robot = world.getRobotByName(robotName);

        if (robot == null) {
            System.out.println(YELLOW + "Robot '" + robotName + "' does not exist in the current world." + RESET);
            return;
        }

        world.removeRobot(robot);
        System.out.println(GREEN + "Robot '" + robotName + "' has been purged from the world." + RESET);
    }

    /**
     * Handles the save command to persist the current world.
     *
     * @param worldName the name to save the world as
     */
    private void handleSaveCommand(String worldName){
        if (worldName.isEmpty()) {
            System.out.println(RED + "Usage: save <name>" + RESET);
        } else {
            try {
                worldRepository.saveWorld(commandFactory.world(), worldName);
            } catch (Exception e) {
                System.out.println(RED + "Failed to save: " + e.getMessage() + RESET);
            }
        }
    }

    /**
     * Handles the worlds command to list all saved worlds.
     */
    private void handleWorldsCommand(){
        try {
            worldRepository.listWorlds();
        } catch (Exception e) {
            System.out.println(RED + "Error listing worlds" + RESET);
        }
    }

    /**
     * Handles the clear command to delete all saved worlds.
     */
    private void handleClearCommand(){
        try {
            worldRepository.clearAll();
        } catch (Exception e) {
                System.out.println(RED + "Failed to clear worlds" + RESET);
        }
    }

    /**
     * Handles the restore command to load a saved world.
     *
     * @param worldName the name of the world to restore
     */
    private void handleRestoreCommand(String worldName){

        if (worldName.isEmpty()) {
            System.out.println(RED + "Please provide a world name to restore." + RESET);
            return;
        }
        if (!commandFactory.world().getRobots().isEmpty()) {
            System.out.println(RED + "Cannot restore: There are active robots in the current world." + RESET);
            System.out.println(YELLOW + "Use 'robots' to see them. Disconnect all robots first or restart server." + RESET);
            return;
        }
        try {
            World loadedWorld = worldRepository.loadWorld(worldName);
            if (loadedWorld != null) {
                currentWorld = loadedWorld;//
                this.commandFactory = new CommandFactory(loadedWorld);
                System.out.println(commandFactory.createDumpCommand().display());
            }
        } catch (Exception e) {
            System.out.println(RED + "Failed to restore world" + RESET);
        }
    }

    /**
     * Handles the quit command to shut down the server.
     */
    private void handleQuitCommand() {
        System.out.println(YELLOW + "\nDisconnecting all robots and shutting down..." + RESET);
        commandFactory.createQuitCommand().execute();
        isRunning = false;
    }

    /**
     * Displays the help message with available console commands.
     */
    private void showHelp() {
        System.out.println(BOLD + "\nServer Commands:" + RESET);
        System.out.println(WHITE + "────────────────────────────────" + RESET);
        System.out.println(" dump           - Show current world state");
        System.out.println(" robots         - List all active robots");
        System.out.println(" save <name>    - Save current world as <name>");
        System.out.println(" restore <name> - Load world named <name>");
        System.out.println(" worlds         - List all saved worlds");
        System.out.println(" clear          - Delete all saved worlds");
        System.out.println(" quit           - Shut down server");
        System.out.println(" help           - Show this message");
    }
}