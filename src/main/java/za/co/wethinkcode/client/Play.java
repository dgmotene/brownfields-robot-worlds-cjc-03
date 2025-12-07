package za.co.wethinkcode.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import za.co.wethinkcode.client.utils.Label;
import za.co.wethinkcode.client.utils.RobotMake;
import za.co.wethinkcode.client.utils.RobotName;
import za.co.wethinkcode.client.utils.ServerIp;
import za.co.wethinkcode.client.utils.ServerPort;
import za.co.wethinkcode.client.utils.UserCommand;
import za.co.wethinkcode.protocol.client.CommandProcessor;
import za.co.wethinkcode.client.connection.ClientConnection;
import za.co.wethinkcode.client.robots.Robot;
import za.co.wethinkcode.client.robots.RobotMaker;

import java.util.Scanner;

/**
 * Handles the main client-side game logic for the Robot Simulation Console.
 * Responsible for connecting to the server, robot setup, processing user input,
 * and managing the game session lifecycle.
 */

public class Play {
    private final Scanner scanner;
    private final RobotMaker robotMaker;
    private final ClientConnection clientConnection;
    private final CommandProcessor commandProcessor;
    private RobotName currentRobotName;

    // ANSI escape codes for terminal color output
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";
    private static final String BOLD = "\033[1m";
    private static final String GRAY = "\u001B[90m";

    /**
     * Constructs a new Play instance with the specified Scanner for user input.
     * Initializes robot creation, command processing, and server connection components.
     *
     * @param scanner Scanner to read input from the console
     */
    public Play(Scanner scanner) {
        this.scanner = scanner;
        this.robotMaker = new RobotMaker();
        this.clientConnection = new ClientConnection();
        this.commandProcessor = new CommandProcessor(this);
    }

    /**
     * Starts the simulation session by connecting to the server, deploying the robot,
     * and entering the main command loop.
     */
    public void start() {
        welcomeMessage();
        connectToServer();

        if (clientConnection.isConnected()) {
            deployRobot();
            runGameLoop();
        }

        shutdown();
    }

    /**
     * Displays the welcome banner for the Robot Simulation Console.
     */
    private void welcomeMessage() {
        System.out.println(BOLD + "\n════════════════════════════════════════════════════");
        System.out.println("      🚀 Welcome to the Robot Simulation Console");
        System.out.println("════════════════════════════════════════════════════" + RESET);
    }

    /**
     * Prompts the user for server connection details and establishes connection.
     * Uses default values for localhost:5000 if no input is provided.
     */
    private void connectToServer() {
        System.out.println(BOLD + "\n🔌 Connect to Server" + RESET);

        ServerIp ip = new ServerIp(prompt(new Label(" IP [localhost]: "), "localhost"));
        ServerPort port = new ServerPort(promptPort(" Port [5000]: ", 5000));

        if (clientConnection.connect(ip.value(), port.value())) {
            System.out.println(GREEN + " ✅ Connected successfully!" + RESET);
        } else {
            System.out.println(RED + " ❌ Failed to connect." + RESET);
        }
    }

    /**
     * Prompts the user with a label and returns input or default value.
     *
     * @param label the prompt label to display
     * @param defaultVal the default value if input is empty
     * @return the user input or default value
     */
    private String prompt(Label label, String defaultVal) {
        System.out.print(label.value());
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultVal : input;
    }

    /**
     * Prompts for a port number with validation and default value.
     *
     * @param label the prompt text to display
     * @param defaultPort the default port if input is empty
     * @return a valid port number
     */
    private int promptPort(String label, int defaultPort) {
        while (true) {
            System.out.print(label);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultPort;
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(RED + " Invalid port. Try again." + RESET);
            }
        }
    }

    /**
     * Handles robot creation and deployment process.
     * Prompts for robot name and make, then sets up command processor.
     */
    private void deployRobot() {
        System.out.println(BOLD + "\n🤖 Deploy Your Robot" + RESET);

        Robot robot = createRobot();
        currentRobotName = new RobotName(robot.getName());

        commandProcessor.setRobotDetails(
                robot.getMake(),
                currentRobotName.value()
        );

        System.out.println(GREEN + " ✅ Robot '" + currentRobotName.value() + "' is ready." + RESET);
        printCommandList();
    }

    /**
     * Creates a new robot instance based on user input.
     *
     * @return a configured Robot instance
     */
    private Robot createRobot() {
        RobotName name = promptRobotName();
        RobotMake make = promptRobotMake();
        return robotMaker.createRobot(name.value(), make.value());
    }

    /**
     * Prompts for a valid robot name with validation.
     *
     * @return a validated RobotName instance
     */
    private RobotName promptRobotName() {
        while (true) {
            System.out.print(" Robot name (no spaces): ");
            try {
                return new RobotName(scanner.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.println(RED + " " + e.getMessage() + RESET);
            }
        }
    }

    /**
     * Displays available robot makes and prompts for selection.
     *
     * @return the selected RobotMake instance
     */
    private RobotMake promptRobotMake() {
        String[] makes = robotMaker.getStandardMakes();
        System.out.println(" Available Models:");
        for (int i = 0; i < makes.length; i++) {
            System.out.printf("  [%d] %s%n", i + 1, makes[i]);
        }

        while (true) {
            System.out.print(" Select model [1-" + makes.length + "]: ");
            String input = scanner.nextLine().trim();
            try {
                int choice = input.isEmpty() ? 1 : Integer.parseInt(input);
                if (choice >= 1 && choice <= makes.length) {
                    return new RobotMake(makes[choice - 1]);
                }
            } catch (NumberFormatException ignored) {}

            System.out.println(RED + " Invalid choice. Try again." + RESET);
        }
    }

    /**
     * Displays the list of available robot commands to the user.
     */
    private void printCommandList() {
        System.out.println(BOLD + "\n📜 Available Commands:" + RESET);
        System.out.println(GRAY + " ─────────────────────────────" + RESET);
        System.out.println("  launch [make] [name]");
        System.out.println("  look [robot]");
        System.out.println("  state [robot]");
        System.out.println("  forward [robot] [steps]");
        System.out.println("  back [robot] [steps]");
        System.out.println("  turn [robot] [left|right]");
        System.out.println("  fire [robot]");
        System.out.println("  reload [robot]");
        System.out.println("  repair [robot]");
        System.out.println("  exit");
        System.out.println(GRAY + " ─────────────────────────────" + RESET);
    }

    /**
     * Main game loop that processes user commands until exit.
     */
    private void runGameLoop() {
        while (true) {
            System.out.print("\n" + BOLD + "Enter Command: " + RESET);
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println(YELLOW + "\n👋 Exiting Robot Simulation. Goodbye!" + RESET);
                break;
            }

            processCommand(input);
        }
    }

    private void processCommand(String input) {
        UserCommand command = new UserCommand(input);

        String json = commandProcessor.convertToJsonCommand(command.value());

        if (json == null || json.contains("\"result\":\"ERROR\"")) {
            System.out.println(RED + " Invalid command format." + RESET);
            return;
        }

        clientConnection.send(json);
        String response = clientConnection.receive();

        if (response != null) {
            displayJsonResponse(response);
        } else {
            System.out.println(RED + " No response received." + RESET);
        }
    }

    private void displayJsonResponse(String jsonResponse) {
        try {
            JsonObject response = JsonParser.parseString(jsonResponse).getAsJsonObject();

            printResult(response);
            printData(response);
            printRobotState(response);

        } catch (Exception e) {
            printParseError(jsonResponse);
        }
    }

    private void printResult(JsonObject response) {
        String result = response.get("result").getAsString();
        String resultColor = result.equalsIgnoreCase("OK") ? GREEN : RED;
        System.out.println(resultColor + " ▶ Result: " + result + RESET);
    }

    private void printData(JsonObject response) {
        if (!response.has("data")) return;

        JsonObject data = response.getAsJsonObject("data");
        System.out.println(BOLD + "\n📦 Data:" + RESET);

        printRegularFields(data);
        printHitRobotState(data);
        printNearbyObjects(data);
    }

    private void printRegularFields(JsonObject data) {
        for (String key : data.keySet()) {
            if (key.equals("state")) continue;

            System.out.printf("  %s%s:%s %s%s%s%n",
                    WHITE, key, RESET,
                    CYAN, data.get(key), RESET);
        }
    }

    private void printHitRobotState(JsonObject data) {
        if (!data.has("state")) return;

        JsonObject state = data.getAsJsonObject("state");
        System.out.println(YELLOW + "\n💥 Hit Robot State:" + RESET);
        prettyPrintState(state);
    }

    private void printNearbyObjects(JsonObject data) {
        if (!data.has("objects")) return;

        JsonArray objects = data.getAsJsonArray("objects");

        System.out.println(YELLOW + "\n🧱 Nearby Objects:" + RESET);
        for (JsonElement obj : objects) {
            JsonObject o = obj.getAsJsonObject();
            System.out.printf("  → %s%s%s | %s%s%s | %s%d%s%n",
                    CYAN, o.get("direction").getAsString(), RESET,
                    CYAN, o.get("type").getAsString(), RESET,
                    CYAN, o.get("distance").getAsInt(), RESET);
        }
    }

    private void printRobotState(JsonObject response) {
        if (!response.has("state")) return;

        JsonObject state = response.getAsJsonObject("state");
        System.out.println(BOLD + "\n🧠 Robot State:" + RESET);
        prettyPrintState(state);
    }

    private void printParseError(String jsonResponse) {
        System.out.println(RED + " ⚠ Could not parse response:" + RESET);
        System.out.println(jsonResponse);
    }

    private void prettyPrintState(JsonObject state) {
        if (state.has("position")) {
            JsonArray pos = state.getAsJsonArray("position");
            System.out.printf("  %sPosition:%s (%s%d%s, %s%d%s)%n",
                    WHITE, RESET,
                    CYAN, pos.get(0).getAsInt(), RESET,
                    CYAN, pos.get(1).getAsInt(), RESET);
        }
        if (state.has("direction")) {
            System.out.printf("  %sFacing:%s %s%s%s%n",
                    WHITE, RESET,
                    CYAN, state.get("direction").getAsString(), RESET);
        }
        if (state.has("shields")) {
            System.out.printf("  %sShields:%s %s%d%s%n",
                    WHITE, RESET,
                    CYAN, state.get("shields").getAsInt(), RESET);
        }
        if (state.has("shots")) {
            System.out.printf("  %sShots:%s %s%d%s%n",
                    WHITE, RESET,
                    CYAN, state.get("shots").getAsInt(), RESET);
        }
        if (state.has("status")) {
            System.out.printf("  %sStatus:%s %s%s%s%n",
                    WHITE, RESET,
                    CYAN, state.get("status").getAsString(), RESET);
        }
    }

    private void shutdown() {
        clientConnection.disconnect();
        scanner.close();
    }
    /**
     * Retrieves the name of the currently active robot in the game session.
     *
     * @return the current robot's name
     */

    public String getCurrentRobotName() {
        return currentRobotName.value();
    }

    /**
     * Launches the application and starts a new game session.
     *
     * @param args command-line arguments (not used)
     */

    public static void main(String[] args) {
        new Play(new Scanner(System.in)).start();
    }
}