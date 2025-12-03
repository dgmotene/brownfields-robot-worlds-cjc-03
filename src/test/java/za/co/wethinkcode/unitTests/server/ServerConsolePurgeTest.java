package za.co.wethinkcode.unitTests.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.protocol.server.CommandFactory;
import za.co.wethinkcode.server.ServerConsole;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class ServerConsolePurgeTest {

    private ServerConsole console;
    private World world;
    private CommandFactory commandFactory;

    private ByteArrayOutputStream outputStream;

    @BeforeEach
    void setup() {
        // Mock the world and command factory
        world = mock(World.class);
        commandFactory = mock(CommandFactory.class);
        when(commandFactory.world()).thenReturn(world);

        // Create console with mocked dependencies and empty scanner input
        console = new ServerConsole(new Scanner(""), world, null, commandFactory);

        // Capture System.out output
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));
    }

    // Helper to invoke private method handlePurgeCommand via reflection
    private void callPurge(String name) throws Exception {
        Method method = ServerConsole.class.getDeclaredMethod("handlePurgeCommand", String.class);
        method.setAccessible(true);
        method.invoke(console, name);
    }

    @Test
    void purgeExistingRobot_removesRobotAndPrintsSuccess() throws Exception {
        String robotName = "Alpha";
        Robot robot = new Robot(robotName, new Position(0, 0));
        when(world.getRobotByName(robotName)).thenReturn(robot);

        callPurge(robotName);

        verify(world, times(1)).removeRobot(robot);

        String output = outputStream.toString();
        assertTrue(output.contains("has been purged"), "Should confirm purge success");
    }

    @Test
    void purgeNonExistingRobot_printsDoesNotExistMessage() throws Exception {
        String robotName = "GhostBot";
        when(world.getRobotByName(robotName)).thenReturn(null);

        callPurge(robotName);

        verify(world, never()).removeRobot(any());

        String output = outputStream.toString();
        assertTrue(output.contains("does not exist"), "Should warn robot does not exist");
    }

    @Test
    void purgeNoRobotName_printsPleaseProvideMessage() throws Exception {
        callPurge("");

        verify(world, never()).removeRobot(any());

        String output = outputStream.toString();
        assertTrue(output.contains("Please provide the robot name"), "Should warn user to provide a name");
    }
}