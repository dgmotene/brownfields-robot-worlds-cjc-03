package za.co.wethinkcode.protocol;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.protocol.client.CommandProcessor;
import za.co.wethinkcode.client.Play;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the CommandProcessor class.
 */
class CommandProcessorTest {

    private CommandProcessor processor;

    @BeforeEach
    void setUp() {
        // Use a dummy Play object; CommandProcessor only needs it for construction
        Play dummyPlay = new Play(new Scanner(System.in));
        processor = new CommandProcessor(dummyPlay);

        // Pre-set robot details for commands that require them
        processor.setRobotDetails("Sniper", "Bot1");
    }

    @Test
    void convertToJsonCommand_LaunchCommand_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("launch Sniper Bot1");

        assertTrue(result.contains("\"command\":\"launch\""), "Should create JSON command with 'launch'");
        assertTrue(result.contains("\"arguments\""), "Should include arguments array");
        assertTrue(result.contains("Sniper"), "Should include robot make");
        assertTrue(result.contains("Bot1"), "Should include robot name");
    }

    @Test
    void convertToJsonCommand_UnknownCommand_ReturnsError() {
        String result = processor.convertToJsonCommand("dance Bot1");

        assertTrue(result.contains("\"result\":\"ERROR\""), "Unknown command should return an ERROR JSON");
        assertTrue(result.contains("Unknown command"), "Error message should indicate unknown command");
    }

    @Test
    void convertToJsonCommand_EmptyInput_ReturnsError() {
        String result = processor.convertToJsonCommand("   ");

        assertTrue(result.contains("\"result\":\"ERROR\""), "Empty input should return ERROR JSON");
        assertTrue(result.contains("Invalid command format") || result.contains("Empty command"),
                "Error should specify invalid/empty command");
    }

    @Test
    void convertToJsonCommand_TurnCommand_Left_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("turn Bot1 left");

        assertTrue(result.contains("\"command\":\"turn\""), "Should include 'turn' command");
        assertTrue(result.contains("left"), "Should include turn direction");
        assertTrue(result.contains("Bot1"), "Should include robot name");
    }

    @Test
    void convertToJsonCommand_ForwardCommand_WithSteps_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("forward Bot1 5");

        assertTrue(result.contains("\"command\":\"forward\""), "Should include 'forward' command");
        assertTrue(result.contains("5"), "Should include step count");
        assertTrue(result.contains("Bot1"), "Should include robot name");
    }

    @Test
    void convertToJsonCommand_ForwardCommand_DefaultSteps_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("forward Bot1");

        assertTrue(result.contains("\"command\":\"forward\""), "Should include 'forward' command");
        assertTrue(result.contains("1"), "Should default steps to 1");
        assertTrue(result.contains("Bot1"), "Should include robot name");
    }

    @Test
    void convertToJsonCommand_LookCommand_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("look Bot1");

        assertTrue(result.contains("\"command\":\"look\""), "Should create valid JSON for look command");
        assertTrue(result.contains("\"robot\""), "Should include robot name field");
        assertTrue(result.contains("Bot1"), "Should include robot name");
    }

    @Test
    void convertToJsonCommand_Error_InvalidRobotName() {
        String result = processor.convertToJsonCommand("look WrongBot");

        assertTrue(result.contains("\"result\":\"ERROR\""), "Should return ERROR for invalid robot name");
        assertTrue(result.contains("Invalid robot name"), "Should indicate invalid robot name");
    }
}
