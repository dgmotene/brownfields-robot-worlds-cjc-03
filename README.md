# 🤖 Robot World Simulator 🚀

Welcome to the **Robot World Simulator**, where robots battle, explore, and survive in a dangerous world filled with obstacles!

## 🔥 Features

- **Robot Commands**: Move (`forward`, `back`), turn (`left`, `right`), `fire`, `look`, `reload`, `repair`, and `mine`!
- **Dangerous World**: Navigate around mountains, lakes, deadly pits, and mines!
- **Multiplayer**: Connect multiple clients and compete (or cooperate?).
- **Server Admin**: Use the server console to monitor robots and world state.
- **World Persistence**: Save and restore custom worlds with obstacles.
- **REST API**: HTTP endpoints for web-based robot control.
- **Multiple Robot Types**: Choose from Sniper, Defender, Trunk, and Razor models.

## 🎮 How to Play

### 1. Launch a Robot

```
launch [make] [name]
```

*(e.g., `launch Sniper Robo-1`)*

**Available Robot Makes:**
- `Sniper` - Long-range precision shooter
- `Defender` - Heavy shields, moderate firepower
- `Trunk` - Balanced stats
- `Razor` - Fast and agile

### 2. Explore & Fight

- `look [robot]` – Scan your surroundings for obstacles and enemies.
- `forward [robot] [steps]` – Move forward by n steps (default: 1).
- `back [robot] [steps]` – Move backward by n steps (default: 1).
- `turn [robot] [left|right]` – Turn 90 degrees.
- `fire [robot]` – Shoot lasers! (But ammo is limited.)
- `reload [robot]` – Restock your weapons (takes time).
- `repair [robot]` – Restore shields (takes time).
- `mine [robot]` – Place a mine (only if no ammo remaining).
- `state [robot]` – Check robot status and position.

### 3. Don't Die

- Watch your **shields** (they block damage).
- Avoid **pits** (instant death!).
- Watch out for **mines** placed by other robots.
- Manage your **ammunition** carefully.

## 🛠️ Server Commands (Admin Only)

- `dump` – View the entire world state with all robots and obstacles.
- `robots` – List all active robots and their status.
- `save <name>` – Save the current world state.
- `restore <name>` – Load a previously saved world.
- `worlds` – List all saved worlds.
- `clear` – Delete all saved worlds.
- `purge <robot>` – Remove a specific robot from the world.
- `quit` – Shut down the server.
- `help` – Show available commands.

## 📋 Prerequisites

- **Java 21+** - Required for compilation and runtime
- **Maven 3.6+** - For dependency management and building
- **Make** (optional) - For simplified build commands
- **Docker** (optional) - For containerized deployment

## 🚀 Quick Start

### Using Make

```bash
# Build and Test
make all                        # Run all tests and build
make compile                    # Compile source code
make package                    # Package application
make run-unitTests             # Run unit tests only
make run-all-robot-world       # Run acceptance tests against Robot World server
make clean                     # Clean build artifacts

# Docker Commands
make image                     # Build Docker image
make push                      # Push Docker image to registry
make pull                      # Pull Docker image from registry
make run                       # Run acceptance tests with Docker containers
make run-1x1                   # Test Docker container with 1x1 world
make run-2x2-no                # Test Docker container with 2x2 world (no obstacles)
make run-2x2-obstacle-11       # Test Docker container with 2x2 world + obstacle at (1,1)
make run-2x2-obstacle-01       # Test Docker container with 2x2 world + obstacle at (0,1)

```

### Server Configuration

Start server with custom options:

```bash
# Custom port and world size
java -jar RobotWorldServer.jar -p 5001 -s 2

# Add obstacles at specific coordinates
java -jar RobotWorldServer.jar -s 2 -o 1,1

# No GUI mode (server only)
java -jar RobotWorldServer.jar nogui
```

## 🌐 REST API

The server also provides HTTP endpoints on port 8080:

- `GET /world` – Get current world state
- `GET /world/{name}` – Load saved world
- `POST /robot/{name}` – Launch robot via HTTP

Example robot launch:
```bash
curl -X POST http://localhost:8080/robot/WebBot \
  -H "Content-Type: application/json" \
  -d '{"type": "shooter", "shields": "5", "shots": "5"}'
```

## 🗺️ World Configuration

Configure world settings in `config.properties`:

```properties
WORLD_WIDTH=100
WORLD_HEIGHT=100
NUM_MOUNTAINS=5
NUM_LAKES=3
NUM_PITS=2
VISIBILITY_RANGE=5
MAX_SHIELD_STRENGTH=5
RELOAD_TIME=5
REPAIR_TIME=5
MAX_SHOTS=5
```

## 🎯 Game Mechanics

### Combat System
- Robots start with limited ammunition
- Firing range decreases as ammo is consumed
- Shields absorb damage from hits
- Dead robots cannot execute commands

### Movement
- Robots can move forward/backward in their facing direction
- Obstacles and world edges block movement
- Other robots block movement paths

### Mining
- Only robots without ammunition can place mines
- Placing a mine temporarily reduces shields to 0
- Robot automatically moves forward after placing mine
- Shields restore if movement succeeds

### World Persistence
- Save current world state with custom names
- Restore previously saved worlds
- Worlds include all obstacles, pits, and mines
- Active robots are not saved (disconnect before restoring)

## 🧪 Testing

The project includes comprehensive test suites:

- **Unit Tests**: Test individual components and commands
- **Integration Tests**: Test API endpoints and system integration
- **Acceptance Tests**: Test complete user scenarios

Run specific test categories:
```bash
# Unit tests only
mvn test -Dtest="za.co.wethinkcode.unitTests.**"

# Acceptance tests only  
mvn test -Dtest="za.co.wethinkcode.acceptanceTests.**"
```

## ⚡ Quick Demo

```bash
# 1. Start the server
make compile && java -cp target/classes za.co.wethinkcode.server.RobotWorldServer

# 2. In another terminal, start client
java -cp target/classes za.co.wethinkcode.client.Play

# 3. Try these commands:
launch Sniper Bot1
look Bot1
forward Bot1 2
state Bot1
```

## 📊 Database

The simulator uses SQLite for world persistence:
- Worlds are stored in `database/robotworld.db`
- Automatic schema creation on first run
- Supports multiple saved worlds with obstacles

## 🐛 Troubleshooting

**Connection Issues:**
- Ensure server is running before starting client
- Check firewall settings for port 5000
- Verify no other applications are using the port

**Build Issues:**
- Ensure Java 21 is installed
- Run `make compile` to rebuild
- Check all dependencies are downloaded

**Test Failures:**
- Ensure no other servers are running on test ports
- Run tests individually if experiencing timeouts
- Check that reference server JARs are in `libs/` directory

## 📜 Fun Facts

- The `Pit` obstacle instantly destroys any robot that steps on it. **No second chances!**
- Mines explode when stepped on, dealing damage to the robot
- The world uses a coordinate system with (0,0) at the center
- Robot vision is limited by the `VISIBILITY_RANGE` setting
- Repair and reload operations happen in separate threads

---

Made with ❤️ (and maybe too much coffee) by your friendly neighborhood robot overlords. 🤖☕
