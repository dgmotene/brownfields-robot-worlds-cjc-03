package za.co.wethinkcode.server;

import za.co.wethinkcode.protocol.server.CommandFactory;
import za.co.wethinkcode.server.database.DatabaseManager;
import za.co.wethinkcode.server.database.RepositoryFactory;
import za.co.wethinkcode.server.database.dao.sqlite.MineDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.ObstacleDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.PitDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.WorldDaoImplementation;
import za.co.wethinkcode.server.database.repository.WorldRepository;
import za.co.wethinkcode.server.handler.ClientHandler;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.WorldConfig;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.util.Arrays;
import java.util.Scanner;

import picocli.CommandLine;

/**
 * The RobotWorldServer class initializes the world with configuration settings
 * and starts a server that listens for client connections.
 * It also optionally starts a console interface for server administration.
 */
public class RobotWorldServer {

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
