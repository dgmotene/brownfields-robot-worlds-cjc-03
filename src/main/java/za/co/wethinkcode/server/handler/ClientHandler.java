package za.co.wethinkcode.server.handler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;

import za.co.wethinkcode.protocol.server.ServerCommandProcessor;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;

/**
 * Handles communication with a single client in a separate thread.
 * Listens for commands from the client, processes them, and sends back responses.
 */
public class ClientHandler extends Thread {
    private final Socket clientSocket;
    private final World world;
    private final ServerCommandProcessor commandProcessor;

    /**
     * Constructs a new {@code ClientHandler} to manage communication for a connected client.
     *
     * @param socket the client socket
     * @param world the shared game world
     */
    public ClientHandler(Socket socket, World world) {
        this.clientSocket = socket;
        this.world = world;
        this.commandProcessor = new ServerCommandProcessor(world);
    }

    /**
     * Starts the handler thread.
     * Reads client input, processes commands via {@code ServerCommandProcessor},
     * and writes responses until the client disconnects or an error occurs.
     */
    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            processClientCommands(in, out);

        } catch (IOException e) {
            System.out.println("Exception in client handler: " + e.getMessage());
        } finally {
            closeClientSocket();
        }
    }

    /**
     * Processes commands from the client until the client disconnects or an error occurs.
     *
     * @param in the input stream reader for the client socket
     * @param out the output stream writer for the client socket
     * @throws IOException if an I/O error occurs
     */
    private void processClientCommands(BufferedReader in, PrintWriter out) throws IOException {
        String inputLine;
        while ((inputLine = in.readLine()) != null) {
            String response = commandProcessor.processMessage(inputLine);
            out.println(response);
        }
    }

    /**
     * Closes the client socket and removes any associated robots.
     */
    private void closeClientSocket() {
        try {
            // Remove ALL robots launched by this client
            Set<String> robotNames = commandProcessor.getAssociatedRobotNames();
            for (String name : robotNames) {
                Robot robot = world.getRobotByName(name);
                if (robot != null) {
                    world.removeRobot(robot);
                    System.out.println("Removed robot on disconnect: " + name);
                }
            }

            clientSocket.close();
            System.out.println("Client disconnected");
        } catch (IOException e) {
            System.err.println("Error closing socket: " + e.getMessage());
        }
    }
}