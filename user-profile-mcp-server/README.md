# user-profile-mcp-server

Minimal [Model Context Protocol](https://modelcontextprotocol.io) (MCP) server built with Spring Boot.
It exposes exactly one tool — `get_user_profile` — over the **STDIO** transport.

- Data is in-memory (4 hardcoded users); no database, no external services.
- No HTTP endpoints: STDIO is not network-exposed, so no auth is required.
- stdout is reserved for the MCP protocol; application logs are routed to a file.

## Tech stack

| Component | Version |
|---|---|
| Java | 17 |
| Spring Boot (`spring-boot-starter-parent`) | 4.2.0 |
| Spring AI (`spring-ai-bom`) | 2.1.0 |
| MCP Java SDK (transitive, `io.modelcontextprotocol.sdk:mcp`) | 2.2.0 |

Key dependencies: `org.springframework.ai:spring-ai-starter-mcp-server`, Lombok.

## Project layout

```
src/main/java/com/jasonpep/userprofile/
├── UserProfileMcpServerApplication.java      # Spring Boot entry point
├── tool/
│   └── UserProfileTools.java                 # @Component with @McpTool get_user_profile
├── service/
│   ├── UserProfileService.java               # service interface
│   └── impl/
│       └── UserProfileServiceImpl.java       # in-memory hardcoded user directory
└── vo/
    └── UserProfileVO.java                    # output VO (@Data)
```

## Build

Requirements: JDK 17 and Maven 3.9.x. On this machine the system default `java` is 11,
so always export `JAVA_HOME` first:

```sh
export JAVA_HOME=/Users/jasonsu/Develop/env/jdk-17.0.11.jdk/Contents/Home
mvn package
```

If `mvn` is not on your PATH, use a local 3.9.x distribution, e.g. the one bundled with
IntelliJ IDEA:

```sh
"/Applications/IntelliJ IDEA Ultimate.app/Contents/plugins/maven/lib/maven3/bin/mvn" package
```

If the default `~/.m2` repository is not writable (e.g. inside a sandbox), point Maven at a
workspace-local repository:

```sh
mvn -Dmaven.repo.local=/path/to/workspace/.m2repo package
```

Result: executable jar at `target/user-profile-mcp-server-0.0.1-SNAPSHOT.jar`.

## Run

The server speaks MCP over STDIO — it is meant to be launched by an MCP client, not used
interactively. It reads JSON-RPC messages from stdin and writes responses to stdout:

```sh
java -jar target/user-profile-mcp-server-0.0.1-SNAPSHOT.jar
```

Relevant configuration (`src/main/resources/application.properties`):

- `spring.ai.mcp.server.stdio=true` — STDIO transport.
- `spring.main.banner-mode=off` + `logging.pattern.console=` — nothing but JSON-RPC on stdout.
- `logging.file.name=./logs/user-profile-mcp-server.log` — application logs go to a file.

## Tool schema

### `get_user_profile`

Look up a user profile by user id. Returns the user's name, email, department and job title.

Input schema:

```json
{
  "type": "object",
  "properties": {
    "userId": {
      "type": "string",
      "description": "Stable user identifier, e.g. u-1001"
    }
  },
  "required": ["userId"]
}
```

Output: JSON object with fields `userId`, `name`, `email`, `department`, `jobTitle`.

Seeded users: `u-1001` (Alice Chen), `u-1002` (Bob Zhang), `u-1003` (Carol Wu),
`u-1004` (David Lin).

**Unknown userId:** the service throws `IllegalArgumentException` with the English message
`User profile not found for userId: <id>`; the MCP layer surfaces it as a tool-call error
(`isError: true`) carrying that message.

## MCP client setup

### Claude Desktop

Add to `claude_desktop_config.json` (use absolute paths):

```json
{
  "mcpServers": {
    "user-profile": {
      "command": "/Users/jasonsu/Develop/env/jdk-17.0.11.jdk/Contents/Home/bin/java",
      "args": [
        "-jar",
        "/absolute/path/to/user-profile-mcp-server/target/user-profile-mcp-server-0.0.1-SNAPSHOT.jar"
      ]
    }
  }
}
```

### Any generic stdio MCP client

Launch the jar as a subprocess and speak JSON-RPC 2.0 over its stdin/stdout
(`initialize` → `notifications/initialized` → `tools/list` → `tools/call`).

## Manual smoke test

```sh
(
  echo '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"smoke","version":"0.0.1"}}}'
  echo '{"jsonrpc":"2.0","method":"notifications/initialized"}'
  echo '{"jsonrpc":"2.0","id":2,"method":"tools/list"}'
  echo '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"get_user_profile","arguments":{"userId":"u-1001"}}}'
  sleep 8
) | java -jar target/user-profile-mcp-server-0.0.1-SNAPSHOT.jar
```

Expect one JSON-RPC response per request on stdout (ids 1–3) and nothing else.