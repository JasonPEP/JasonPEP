# Report — Spring Boot MCP server: user profile lookup (Gradle)

## What was implemented

A minimal Spring Boot MCP server that exposes exactly one tool, `get_user_profile(userId)`,
over the STDIO transport. No HTTP endpoints, no auth, no database.

This session took over the previous worker's workspace. The application code (entry point,
`UserProfileTools` with `@McpTool`, in-memory `UserProfileService`/`Impl` with 4 hardcoded
users, `UserProfileVO`, STDIO + file-only logging config) was already complete and committed.
The work here was to convert the build from Maven to Gradle (Jason's chosen build tool),
remove every Maven artifact, generate the Gradle wrapper, verify the build and a STDIO smoke
test, and update the README.

## Stack / actual versions

| Component | Version |
|---|---|
| Java | 17 (`JAVA_HOME` pinned to `jdk-17.0.11`; system default `java` is 11 and was never used) |
| Gradle (wrapper) | 8.14.8 |
| Spring Boot (Gradle plugin `org.springframework.boot`) | 4.2.0 |
| Spring AI BOM (`spring-ai-bom`, RELEASE — not SNAPSHOT) | 2.1.0 |
| `spring-ai-starter-mcp-server` | 2.1.0 |
| MCP Java SDK (transitive `io.modelcontextprotocol.sdk:mcp`) | 2.2.0 |
| Lombok | managed by the Boot BOM |

Gradle 8.14.8 was downloaded into the workspace `.tools/` and `GRADLE_USER_HOME` was pointed
inside the workspace (`.gradle-home`), since the default `~/.gradle` is not writable in the
sandbox. The wrapper (`gradlew`, `gradle/wrapper/*`) is committed so the Tester can run
`./gradlew` without a local Gradle install.

## Build & run

```sh
export JAVA_HOME=/Users/jasonsu/Develop/env/jdk-17.0.11.jdk/Contents/Home
export GRADLE_USER_HOME=/Users/jasonsu/orca/workspaces/JasonPEP/mcp-user-profile/.gradle-home
./gradlew build        # verified: ./gradlew clean build is green
```

Run (launched by an MCP client; reads JSON-RPC on stdin, writes on stdout):

```sh
java -jar build/libs/user-profile-mcp-server-0.0.1-SNAPSHOT.jar
```

`spring.main.banner-mode=off`, `spring.main.web-application-type=none`, and a file-only
logback config keep stdout a clean protocol channel.

## STDIO smoke test result

JSON-RPC lines piped into stdin; all responses correct:

1. `initialize` (protocolVersion `2025-06-18`) → accepted, echoed back; serverInfo
   `user-profile-mcp-server` / `0.0.1`; capabilities include `tools`. No version adjustment needed.
2. `notifications/initialized` → no response (expected for a notification).
3. `tools/list` → one tool `get_user_profile`, inputSchema `{ userId: string (required) }`.
4. `tools/call` `u-1001` → `isError:false`, content = Alice Chen profile JSON
   (userId/name/email/department/jobTitle).
5. `tools/call` `u-9999` (unknown) → `isError:true` with the English message
   `User profile not found for userId: u-9999`.

stdout carried only the JSON-RPC responses; stderr was empty; application logs went to
`logs/user-profile-mcp-server.log`. Cosmetic note: the SDK renders the unknown-user error
text twice inside the content array; the message is still clear.

## Unknown-userId error handling (choice made)

Chose the "exception with an English message" option, surfaced as an MCP tool error: the
service throws `IllegalArgumentException("User profile not found for userId: <id>")` and the
Spring AI MCP layer returns it as a tool-call result with `isError: true`. No custom business
exception class and no global handler were introduced.

## Style-card deviations / non-applicable items

This is a minimal STDIO MCP server with no HTTP layer, no database, no auth, and no i18n
requirement. Rules that reference components absent here are marked non-applicable, and those
components were deliberately NOT introduced just to satisfy the card:

- Non-applicable: rule 2 (Controller trio / `ResponseEntity` — no HTTP), rule 6
  (`@Transactional` — no DB), rule 7 (Bean Validation on HTTP DTOs — the tool input is a
  single `String` param), rule 8 (JPA/Repository — data is an in-memory `Map`), rule 9
  (endpoint paths — no HTTP), rule 10 DB migration (no DB).
- Rule 5 (error handling): used `IllegalArgumentException` (surfaced by MCP as an `isError`
  tool error) instead of `ResponseStatusException`, because `ResponseStatusException` is
  HTTP-response-specific and there is no HTTP layer here. No business exception class and no
  `@ControllerAdvice` were added, per the card.
- Rule 3: only `UserProfileVO` (`@Data`) is present; there is no DTO (the tool takes a raw
  `String`) and no entity (no persistence).
- Followed where applicable: rule 1 (constructor injection via `@RequiredArgsConstructor` +
  `private final` in `UserProfileTools`), rule 4 (`UserProfileService` interface +
  `UserProfileServiceImpl`), explicit imports (no wildcards), `@Slf4j` English logging with
  `{}` placeholders and the business-ID prefix `UserProfile[{}]`, `Optional.orElseThrow`,
  `static final` constants, restrained English Javadoc, and `Add`/`Update` imperative commit
  messages.

## Branch & commits

- Branch: `JasonPEP/mcp-user-profile` — this is the git branch of the Orca worktree
  `mcp-user-profile` (Orca prefixes the repo-owner name). The task's "branch mcp-user-profile"
  maps to this worktree/branch. It already carried the previous worker's commits and tracks
  origin; pushed.
- Commits added this session (on top of the previous worker's):
  - `3130726` Add Gradle build files and wrapper, drop Maven POM
  - `a73fa24` Update workspace gitignore for local Gradle home and tools
  - `08f2099` Update README for Gradle build and run instructions
  - (plus the commit adding this report)

## Notes for the Tester

- Run Gradle from `user-profile-mcp-server/` via `./gradlew`.
- Export `JAVA_HOME` (JDK 17) and, in the sandbox, `GRADLE_USER_HOME` inside the workspace.
- The runnable jar is `build/libs/user-profile-mcp-server-0.0.1-SNAPSHOT.jar` (not the
  `-plain` variant).
- The user's untracked `.vscode/` settings file was left alone.