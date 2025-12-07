package za.co.wethinkcode.server;

import picocli.CommandLine;
import picocli.CommandLine.Option;

/**
 * Holds configuration options for the Robot World Server.
 * Parsed automatically by Picocli.
 */
@CommandLine.Command(
        name = "RobotWorldServer",
        mixinStandardHelpOptions = true,
        description = "Starts the Robot World Server."
)

public class ServerConfig {

    /**
     * The port number for the server to listen on.
     * Default value is 5000.
     */
    @Option(names = "-p", description = "Server port (default: ${DEFAULT-VALUE})", defaultValue = "5000")
    public int port;

    /**
     * The size of the world grid (creates a worldSize x worldSize world).
     * Default value is 1.
     */
    @Option(names = "-s", description = "World size (default: ${DEFAULT-VALUE})", defaultValue = "1")
    public int worldSize;

    /**
     * The obstacle position in format "x,y" or "none" for no obstacles.
     * Default value is "none".
     */
    @Option(names = "-o", description = "Obstacle position in format x,y or 'none' (default: ${DEFAULT-VALUE})", defaultValue = "none")
    public String obstacle;
}