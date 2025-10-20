package za.co.wethinkcode.acceptanceTests;

public class RobotStateTests {

    /*@Description
    *As a player
    * I want to check the current state of the my robot in the world
    * So that i can monitor the position, direction, status
    * */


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
