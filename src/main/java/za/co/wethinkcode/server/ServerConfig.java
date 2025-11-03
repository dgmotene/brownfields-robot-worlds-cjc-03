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
    @Option(names = "-p", description = "Server port (default: ${DEFAULT-VALUE})", defaultValue = "5000")
    public int port;

    @Option(names = "-s", description = "World size (default: ${DEFAULT-VALUE})", defaultValue = "1")
    public int worldSize;

    @Option(names = "-o", description = "Obstacle position in format x,y or 'none' (default: ${DEFAULT-VALUE})", defaultValue = "none")
    public String obstacle;
}