package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.utils.RobotWorldClient;
import za.co.wethinkcode.utils.RobotWorldJsonClient;

import static org.junit.jupiter.api.Assertions.*;

/*@Description
 * As a player
 * I want to check the current state of the my robot in the world
 * So that I can monitor the position, direction, status
 * */
public class GetRobotStateTests {
    private final static int DEFAULT_PORT = 5000;
    private final static String DEFAULT_IP = "localhost";
    private final RobotWorldClient serverClient = new RobotWorldJsonClient();

    @BeforeEach
    void connectToServer(){
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
    }

    @AfterEach
    void disconnectFromServer(){
        serverClient.disconnect();
    }

    /*
    *@Scenario A
    * TODO: The robot exists in the world
    * Given that I am connected to a running robot world server
    * And my robot "HAL" is already in the world
    * When I send a state command for "HAL"
    * Then i should get an "OK" response
    *
    * And the state should include the "position", "direction", "shields", "shots"*/



    /*
     *@Scenario B
     * TODO: The robot is not in the world
     * Given that I am connected to a running robot world server
     * And there is no robot "HAL" in the world
     * When I send a "state" command for "HAL"
     * Then i should get an "ERROR" response
     * And the message "Robot does not exist"*/
}
