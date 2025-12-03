package za.co.wethinkcode.acceptanceTests;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.protocol.server.CommandFactory;
import za.co.wethinkcode.server.ServerConsole;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.NoSuchElementException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PurgeAcceptanceTest {
    /**
     * Tests that a robot named "TestBot" can be purged from the world via the ServerConsole.
     * Sends a purge command through simulated input, verifies the purge confirmation message,
     * and asserts the robot is removed. The test ends when input is exhausted.
     */
    @Test
    void launchThenPurgeRobot() {
        WorldConfig config = new WorldConfig();
        World world = new World(config);
        CommandFactory factory = new CommandFactory(world);

        Robot robot = new Robot("TestBot", new Position(0, 0));
        world.addRobot(robot);

        // Only purge command, no quit command
        String inputCommands = "purge TestBot\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(inputCommands.getBytes());
        Scanner scanner = new Scanner(inputStream);

        ServerConsole console = new ServerConsole(scanner, world, null, factory);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));

        try {
            console.start();
        } catch (NoSuchElementException e) {
            // Expected when scanner runs out of input lines
        } finally {
            System.setOut(originalOut);
        }

        String output = outputStream.toString();

        // Strip ANSI colors for clean matching if needed
        String cleanOutput = output.replaceAll("\u001B\\[[;\\d]*m", "");

        assertTrue(cleanOutput.contains("has been purged"), "Should confirm robot was purged");
        assertNull(world.getRobotByName("TestBot"), "Robot should be removed from the world");
    }
}
