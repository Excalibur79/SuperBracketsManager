# SuperBracketsManager

> A powerful tournament bracket manager for Java, supporting **Single Elimination**, **Double Elimination**, and **Round Robin** tournaments.

This library is a faithful Java port of the popular [brackets-manager.js](https://github.com/Drarig29/brackets-manager.js) library. It handles all the complex logic of bracket generation, seeding, and match progression (winner/loser propagation).

## Features

*   **Simple & Flexible**: Designed to be easy to use with a straightforward API.
*   **Multiple Formats**:
    *   Single Elimination
    *   Double Elimination (with Winner/Loser brackets and Grand Final)
    *   Round Robin (Berger Tables)
*   **Storage Agnostic**: Comes with `InMemoryStorage` for testing and `RedisStorage` for production. Easy to implement your own SQL/NoSQL storage.
*   **Seeding**: Automatic competitive seeding (1 vs 8, 2 vs 7, etc.).
*   **Progression**: Automatically moves winners to the next match and handles bracket flow.

## Installation

### Maven

Add the following to your `pom.xml`:

```xml
<dependency>
    <groupId>superbracketsmanager</groupId>
    <artifactId>SuperBracketsManager</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

> **Note**: You may need to run `mvn install` locally first if this is not yet published to a central repository.

## Usage

### 1. Initialization

First, choose your storage provider. For production, `RedisStorage` is recommended.

```java
import superbracketsmanager.core.BracketsManager;
import superbracketsmanager.storage.RedisStorage;
import redis.clients.jedis.JedisPool;

// Setup Redis Connection
JedisPool jedisPool = new JedisPool("localhost", 6379);

// Initialize Manager with Storage
RedisStorage storage = new RedisStorage(jedisPool);
BracketsManager manager = new BracketsManager(storage);
```

### 2. Creating a Tournament Stage

Create a stage (e.g., a Single Elimination bracket for 8 players).

```java
import superbracketsmanager.model.Stage;
import superbracketsmanager.model.Type;
import java.util.Map;

// Configure Stage
Stage stage = new Stage();
stage.setTournamentId(1); // Link to your internal tournament ID
stage.setName("Grand Championship");
stage.setType(Type.SINGLE_ELIMINATION);

// Settings (Size is required)
stage.setSettings(Map.of("size", 8));

// Create!
manager.create(stage);
```

This acts as a transaction: it creates the `Stage`, `Groups`, `Rounds`, and `Matches` in your storage.

### 3. Fetching Matches

You can retrieve matches using the storage interface directly.

```java
import superbracketsmanager.model.Match;
import java.util.List;

List<Match> matches = storage.select("match", Match.class);

for (Match match : matches) {
    System.out.println("Match ID: " + match.getId() + " - Status: " + match.getStatus());
}
```

### 4. Updating Match Results

When a match is played, update the results. The manager will automatically unlock the next match and move the winner forward.

```java
import superbracketsmanager.model.Result;
import superbracketsmanager.model.Status;

// 1. Get the match (e.g., by ID)
Match match = ...; 

// 2. Set the result
// Example: Opponent 1 Wins
match.getOpponent1().setResult(Result.WIN); // Score can also be set match.getOpponent1().setScore(3);
match.getOpponent2().setResult(Result.LOSS); 

// 3. Update via Manager
manager.update(match); 

// The manager will:
// - Set status to COMPLETED
// - Find the next match in the bracket
// - Place the winner in the correct slot of the next match
// - Set the next match to READY (if both opponents are waiting)
```

## Redis Integration

The library includes a built-in `RedisStorage` implementation that uses `Jedis`.

**Data Structure in Redis:**
Data is stored using keys formatted as `brackets:[table]:[id]`.
*   `brackets:stage:1`
*   `brackets:match:101`
*   `brackets:round:5`

**To use it:**
1.  Ensure you have a Redis server running.
2.  Pass a configured `JedisPool` to `RedisStorage`.

```java
JedisPool pool = new JedisPool("127.0.0.1", 6379);
Storage storage = new RedisStorage(pool);
```

You can implement `Storage` yourself if you want to use PostgreSQL, MongoDB, or any other database.

## Architecture

*   **BracketsManager**: The facade and entry point for all operations.
*   **StageCreator**: Handles the logic for generating the tournament structure (using Seeding algorithms, Berger tables, etc.).
*   **StageUpdater**: Handles the state machine of the tournament, moving participants as matches complete.
*   **Storage**: A simple CRUD interface to abstract the data layer.

## Credits

This project is a port of [brackets-manager.js](https://github.com/Drarig29/brackets-manager.js).
