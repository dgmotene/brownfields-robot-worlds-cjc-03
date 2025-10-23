package za.co.wethinkcode.protocol;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.protocol.client.CommandProcessor;
import za.co.wethinkcode.client.Play;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the CommandProcessor class.
 * This version uses a real dummy Play instance (not a mock)
 * to remain compatible with Java 24 and avoid Byte Buddy issues.
 */
class CommandProcessorTest {

    private CommandProcessor processor;

    @BeforeEach
    void setUp() {
        // Use a dummy Play instance instead of Mockito mock
        Play dummyPlay = new Play(new Scanner(System.in));
        processor = new CommandProcessor(dummyPlay);
        processor.setRobotDetails("Sniper", "Bot1");
    }

    @Test
    void convertToJsonCommand_LaunchCommand_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("launch Sniper Bot1");

        assertTrue(result.contains("\"command\":\"launch\""),
                "Should create a JSON command with 'launch'");
        assertTrue(result.contains("\"robot\":\"Bot1\""),
                "Should include the correct robot name");
        assertTrue(result.contains("\"arguments\""),
                "Should include arguments array");
    }

    @Test
    void convertToJsonCommand_UnknownCommand_ReturnsError() {
        String result = processor.convertToJsonCommand("dance Bot1");

        assertTrue(result.contains("\"result\":\"ERROR\""),
                "Unknown command should return an ERROR JSON");
        assertTrue(result.contains("Unknown command"),
                "Error message should indicate an unknown command");
    }

    @Test
    void convertToJsonCommand_EmptyInput_ReturnsError() {
        String result = processor.convertToJsonCommand(" ");

        assertTrue(result.contains("\"result\":\"ERROR\""),
                "Empty command should return an ERROR JSON");
        assertTrue(result.contains("Invalid command format"),
                "Error message should indicate invalid format");
    }

    @Test
    void convertToJsonCommand_WrongRobotName_ReturnsError() {
        String result = processor.convertToJsonCommand("look WrongBot");

        assertTrue(result.contains("\"result\":\"ERROR\""),
                "Should return ERROR if robot name is incorrect");
        assertTrue(result.contains("Invalid robot name"),
                "Error should specify invalid robot name");
    }

    @Test
    void convertToJsonCommand_LookCommand_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("look Bot1");

        assertTrue(result.contains("\"command\":\"look\""),
                "Should create a JSON command for 'look'");
        assertTrue(result.contains("\"robot\":\"Bot1\""),
                "Should include the correct robot name");
    }
}
