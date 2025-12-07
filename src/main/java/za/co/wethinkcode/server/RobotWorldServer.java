package za.co.wethinkcode.server;

import picocli.CommandLine;
import za.co.wethinkcode.api.WebApi;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.persistence.database.RepositoryFactory;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;
import za.co.wethinkcode.protocol.server.CommandFactory;
import za.co.wethinkcode.server.handler.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.Scanner;

/**
 * The RobotWorldServer class initializes the world with configuration settings
 * and starts a server that listens for client connections.
 * It also optionally starts a console interface for server administration.
 */
public class RobotWorldServer {

    /**
     * The main entry point of the application.
     * Parses command-line arguments, initializes the world, and starts the server.
     *
     * @param args Command-line arguments for server configuration.
     */
    public static void main(String[] args) {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs(args);

        try {
            WorldConfig worldConfig = new WorldConfig("config.properties");
            worldConfig.setWorldSize(config.worldSize);

            // Safely parse obstacle argument
            if (!"none".equals(config.obstacle)) {
                try {
                    String[] obstacleCoords = config.obstacle.split(",");
                    if (obstacleCoords.length == 2) {
                        worldConfig.addObstacle(
                                Integer.parseInt(obstacleCoords[0]),
                                Integer.parseInt(obstacleCoords[1])
                        );
                    } else {
                        System.err.println("Invalid obstacle format. Use x,y or 'none'.");
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Invalid obstacle coordinates. Must be integers.");
                }
            }

            World world = new World(worldConfig);
            // THIS LINE IS CRITICAL
            ServerConsole.setInitialWorld(world);
            Thread serverThread = new Thread(() -> {
                try {
                    startServer(world, config.port);
                } catch (IOException e) {
                    System.err.println("Server error: " + e.getMessage());
                }
            });
            serverThread.start();

            new Thread(() -> new WebApi(8080)).start();

            // Launch console unless explicitly told not to
            if (!Arrays.asList(args).contains("nogui")) {

                // Build database connection
                // In main()
                CommandFactory commandFactory = new CommandFactory(world);
                WorldRepository repo = RepositoryFactory.createWorldRepository();

                new ServerConsole(new Scanner(System.in), world, repo, commandFactory).start();
            }

        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Starts the server socket and listens for client connections.
     * Creates a new ClientHandler thread for each connecting client.
     *
     * @param world the world instance to share with clients
     * @param port the port number to listen on
     * @throws IOException if server socket creation or client acceptance fails
     */
    private static void startServer(World world, int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Robot World Server running on port " + port);

            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket.getInetAddress());
                    World currentWorld = ServerConsole.getCurrentWorld();
                    new ClientHandler(clientSocket,currentWorld).start();
                } catch (IOException e) {
                    System.err.println("Error accepting client connection: " + e.getMessage());
                }
            }
        }
    }
}
