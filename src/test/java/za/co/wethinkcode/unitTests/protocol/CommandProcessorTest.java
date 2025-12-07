package za.co.wethinkcode.unitTests.protocol;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.Play;
import za.co.wethinkcode.protocol.client.CommandProcessor;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class CommandProcessorTest {

    private CommandProcessor processor;

    @BeforeEach
    void setUp() {
        // Create dummy Play object
        Play dummyPlay = new Play(new Scanner(System.in));
        processor = new CommandProcessor(dummyPlay);

        // Set expected robot make and name for validation
        processor.setRobotDetails("Sniper", "Bot1");
    }

    /**
     * Tests that launch command is properly converted to valid JSON format.
     */
    @Test
    void convertToJsonCommand_LaunchCommand_ReturnsValidJson() {
        String result = processor.convertToJsonCommand("launch Sniper Bot1");

        assertTrue(result.contains("\"command\":\"launch\""), "Should create JSON command with 'launch'");
        assertTrue(result.contains("\"robot\":\"Bot1\""), "Should include robot name");
        assertTrue(result.contains("\"arguments\""), "Should include arguments array");
        assertTrue(result.contains("Sniper"), "Should include robot make");
    }

    /**
     * Tests that unknown commands return appropriate error responses.
     */
    @Test
    void convertToJsonCommand_UnknownCommand_ReturnsError() {
        String result = processor.convertToJsonCommand("dance Bot1");

        assertTrue(result.contains("\"result\":\"ERROR\""), "Unknown command should return an ERROR JSON");
        assertTrue(result.contains("Unknown command"), "Error message should indicate unknown command");
    }

    /**
     * Tests that empty or whitespace-only input returns an error response.
     */
    @Test
    void convertToJsonCommand_EmptyInput_ReturnsError() {
        String result = processor.convertToJsonCommand("   ");

        assertTrue(result.contains("\"result\":\"ERROR\""), "Empty input should return ERROR JSON");
        assertTrue(result.contains("Empty command"), "Error should specify empty command");
    }

    /**
     * Tests that turn left command is properly converted to valid JSON format.
     */
    @Test
    void convertToJsonCommand_TurnCommand_Left_ReturnsValidJson() {
        // Launch first to set robot context
        processor.convertToJsonCommand("launch Sniper Bot1");

        String result = processor.convertToJsonCommand("turn Bot1 left");

        assertTrue(result.contains("\"command\":\"turn\""), "Should include 'turn' command");
        assertTrue(result.contains("left"), "Should include turn direction");
    }

    /**
     * Tests that forward command with step count is properly converted to valid JSON format.
     */
    @Test
    void convertToJsonCommand_ForwardCommand_ReturnsValidJson() {
        processor.convertToJsonCommand("launch Sniper Bot1");

        String result = processor.convertToJsonCommand("forward Bot1 5");

        assertTrue(result.contains("\"command\":\"forward\""), "Should include 'forward' command");
        assertTrue(result.contains("5"), "Should include step count");
    }

    /**
     * Tests that look command is properly converted to valid JSON format.
     */
    @Test
    void convertToJsonCommand_LookCommand_ReturnsValidJson() {
        processor.convertToJsonCommand("launch Sniper Bot1");

        String result = processor.convertToJsonCommand("look Bot1");

        assertTrue(result.contains("\"command\":\"look\""), "Should create valid JSON for look command");
        assertTrue(result.contains("\"robot\":\"Bot1\""), "Should include robot name field");
    }
}
