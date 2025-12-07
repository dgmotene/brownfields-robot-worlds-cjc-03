// src/main/java/za/co/wethinkcode/api/WebApi.java

package za.co.wethinkcode.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.javalin.Javalin;
import io.javalin.http.Context;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.persistence.database.RepositoryFactory;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;
import za.co.wethinkcode.protocol.server.ServerCommandProcessor;
import za.co.wethinkcode.server.ServerConsole;

public class WebApi {
    private static final ObjectMapper mapper = new ObjectMapper();

    private final Javalin app;
    private final WorldRepository worldRepository;
    private World currentWorld;  // This is the shared world

    /**
     * Creates and starts the Web API server on the specified port.
     * Initializes the world repository and sets up the shared world instance
     * that is synchronized with the socket server.
     *
     * @param port the port number to start the HTTP server on
     */
    public WebApi(int port) {
        this.worldRepository = RepositoryFactory.createWorldRepository();
        this.currentWorld = ServerConsole.getCurrentWorld(); // Same world as socket server!

        app = Javalin.create(config -> {
            config.jsonMapper(new io.javalin.json.JavalinJackson(mapper));
            config.showJavalinBanner = false;
        }).start(port);

        defineRoutes();

        System.out.println("\nWeb API started on http://localhost:" + port);
        System.out.println("   GET  /world        → current world dump");
        System.out.println("   GET  /world/{name} → load saved world");
        System.out.println("   POST /robot/{name} → launch robot (same world as socket clients)\n");
    }

    /**
     * Defines all HTTP routes and their corresponding handler methods.
     */
    private void defineRoutes() {
        app.get("/world", this::getCurrentWorld);
        app.get("/world/{name}", this::loadSavedWorld);
        app.post("/robot/{name}", this::launchRobot);
    }

    /**
     * Handles GET /world requests.
     * Returns the current world state as JSON, including all robots,
     * obstacles, and world configuration.
     *
     * @param ctx the Javalin HTTP context
     */
    private void getCurrentWorld(Context ctx) {
        ServerCommandProcessor processor = new ServerCommandProcessor(currentWorld);
        String json = processor.processMessage("{\"command\":\"dump\"}");
        ctx.contentType("application/json").result(json);
    }

    /**
     * Handles GET /world/{name} requests.
     * Loads a previously saved world from the database and makes it
     * the current active world for both HTTP and socket clients.
     *
     * @param ctx the Javalin HTTP context containing the world name parameter
     */
    private void loadSavedWorld(Context ctx) {
        String name = ctx.pathParam("name");
        try {

            World loaded = worldRepository.loadWorld(name);
            if (loaded == null) {
                ctx.status(404).json(error("World '" + name + "' not found"));
                return;
            }

            this.currentWorld = loaded;
            ServerConsole.setInitialWorld(loaded); // Make sure socket server sees it too

            ServerCommandProcessor processor = new ServerCommandProcessor(loaded);
            String json = processor.processMessage("{\"command\":\"dump\"}");
            ctx.contentType("application/json").result(json);

        } catch (Exception e) {
            ctx.status(500).json(error("Load failed: " + e.getMessage()));
        }
    }

    /**
     * Handles POST /robot/{name} requests.
     * Launches a new robot in the current world with the specified configuration.
     * Expects JSON body with optional 'type', 'shields', and 'shots' parameters.
     *
     * @param ctx the Javalin HTTP context containing robot name and configuration
     */
    private void launchRobot(Context ctx) {
        String robotName = ctx.pathParam("name");

        try {
            JsonNode body = mapper.readTree(ctx.body());

            ObjectNode cmd = mapper.createObjectNode();
            cmd.put("robot", robotName);
            cmd.put("command", "launch");

            //JSON ARRAY, not object!
            com.fasterxml.jackson.databind.node.ArrayNode args = mapper.createArrayNode();
            args.add(body.path("type").asText("shooter"));        // default if missing
            args.add(body.path("shields").asText("5"));
            args.add(body.path("shots").asText("5"));
            cmd.set("arguments", args);

            String jsonCommand = mapper.writeValueAsString(cmd);

            ServerCommandProcessor processor = new ServerCommandProcessor(currentWorld);
            String responseJson = processor.processMessage(jsonCommand);

            JsonNode resp = mapper.readTree(responseJson);
            boolean ok = "OK".equals(resp.path("result").asText());

            ctx.status(ok ? 201 : 400)
                    .contentType("application/json")
                    .result(responseJson);

        } catch (Exception e) {
            ctx.status(400).json(error("Bad request: " + e.getMessage()));
        }
    }

    /**
     * Helper method to create a JSON error response.
     *
     * @param msg the error message
     * @return a JsonNode representing the error
     */
    private JsonNode error(String msg) {
        return mapper.createObjectNode().put("error", msg);
    }

    public void stop() {
        app.stop();
    }
}