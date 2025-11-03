package za.co.wethinkcode.unitTests.server;

import za.co.wethinkcode.server.ServerConfig;

import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import static org.junit.jupiter.api.Assertions.*;

public class RobotWorldServerConfigTest {
    @Test
    void testDefaultPort() {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs();

        assertEquals(5000, config.port, "Default port should be 5000");
    }

    @Test
    void testCustomPort() {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs("-p", "8080");

        assertEquals(8080, config.port, "Port should be set to 8080");
    }

    @Test
    void testDefaultWorldSize() {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs();

        assertEquals(1, config.worldSize, "Default world size should be 1");
    }

    @Test
    void testCustomWorldSize() {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs("-s", "100");

        assertEquals(100, config.worldSize, "World size should be set to 100");
    }

    @Test
    void testDefaultObstacle() {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs();

        assertEquals("none", config.obstacle, "Default obstacle should be 'none'");
    }

    @Test
    void testCustomObstacle() {
        ServerConfig config = new ServerConfig();
        CommandLine cmd = new CommandLine(config);
        cmd.parseArgs("-o", "10,5");

        assertEquals("10,5", config.obstacle, "Obstacle should be set to '10,5'");
    }
}
