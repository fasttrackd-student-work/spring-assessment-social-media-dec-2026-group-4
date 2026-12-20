# Social Media API

## Assignment Overview

This is your first group project. Your group builds a REST API for a small social media site, similar to Twitter: users, tweets, replies, reposts, likes, follows, hashtags and @mentions. Every endpoint follows the same path you used in Quiz API, from controller to service to repository to mapper. Your repo starts with an empty Spring Boot project that already builds and starts, with Spring Web, Spring Data JPA, PostgreSQL, Lombok and MapStruct set up. Everything else you build yourselves, working from the Specification below: you'll design the database, then write the entities, DTOs, mappers, repositories, services and controllers that make each endpoint work.

You're done when every check in the test suite passes against your running API.

How the data fits together:
- A **User** has a unique `username`, a password, a profile (`firstName`, `lastName`, `email`, `phone`), a `joined` timestamp and a `deleted` flag. Users follow other users, and like tweets.
- A **Tweet** has an `author` (a User), a `posted` timestamp, optional `content` and a `deleted` flag. A tweet can be a reply to another tweet (`inReplyTo`) or a repost of another tweet (`repostOf`). A tweet's content can mention users and use hashtags.
- A **Hashtag** has a unique `label` and `firstUsed`/`lastUsed` timestamps, and is linked to every tweet that uses it.

![Social Media ERD](https://user-images.githubusercontent.com/12191780/187276918-ccb2d373-be3b-42ff-a74d-5560ba806a10.png)

Build three entities: `User`, `Tweet` and `Hashtag`. Keep credentials and profile as separate Java classes stored inside the user table (`@Embeddable` classes, used in `User` with `@Embedded`). Give the `User` table a different name with `@Table(name = "...")`, because `user` is a reserved word in PostgreSQL.

## Working On This Project

You're working on your own computer, in a GitHub repo your group shares.

- **Run the tests as often as you like.** Running them doesn't submit anything.
- **The test suite covers the whole Specification.** Follow the Specification and pass every check, and the tests are complete.
- **One repo per group.** Everyone in your group works in this repo, the way a team works at a company: planned on a board, tracked in issues, built on branches and merged through reviewed pull requests. See **How Your Group Works** below.
- **The project setup is done for you.** The versions in `pom.xml` (Java 21, Spring Boot 3.5.7, MapStruct 1.6.3, Lombok 1.18.42) are tested together: don't change them. Write your code under `src/main/java/com/cooksys/social_media/`.

### Before you start: checklist

Everyone in the group does this on the first day, before picking up an issue. You installed these tools in Week 3 (setup checklist). Check each one now, in a **new** terminal, so a missing piece shows up today and not halfway through an issue. Maven comes with the project (`mvnw`), so there's no Maven to install.

- [ ] **Java 21:** `java -version` shows `21`.
- [ ] **`JAVA_HOME` points to JDK 21** (the Maven wrapper uses it): `echo $env:JAVA_HOME` (Windows PowerShell) or `echo $JAVA_HOME` (Mac) prints a JDK 21 folder. If it's empty or shows another version, set it to your JDK 21 folder the same way you set `DB_PASSWORD` below.
- [ ] **PostgreSQL 16 is running and you know the `postgres` password:** open pgAdmin, click **Servers → PostgreSQL 16**, and enter the password you chose at install. The server connects (no red X). If you've forgotten the password, ask in Teams before you go further.
- [ ] **PostgreSQL is on port 5432:** in pgAdmin, right-click the server → **Properties → Connection** shows `localhost` and `5432`.
- [ ] **Node 16 and newman:** `node -v` shows `v16.x` and `newman -v` prints a version.
- [ ] **A Git tool you can use:** the command line (`git --version`), GitHub Desktop, or your IDE's Git support.
- [ ] **You can open your group's repo on GitHub.** Accept the invitation first (it's in your email and at github.com/notifications).
- [ ] **Your IDE uses JDK 21 and understands Lombok:**
  - **IntelliJ IDEA:** **File → Project Structure → SDK** is 21. Lombok support is built in; if IntelliJ asks to enable annotation processing, say yes.
  - **VS Code:** the **Extension Pack for Java** is installed, and **Java: Configure Java Runtime** shows 21 for the project. Lombok support is built in.
  - **Eclipse / Spring Tool Suite:** **Preferences → Java → Installed JREs** has 21 checked. Eclipse needs Lombok installed into it once: download `lombok.jar` from projectlombok.org, run it, select your Eclipse, click **Install**, then restart Eclipse. Without this, every getter and setter shows as an error even though the project builds.
- [ ] **Postman** opens (for trying requests by hand; the test suite runs in newman).

When every box is checked, set up the project.

### Set up your computer

1. **Clone the repo** with whatever Git tool you know: the command line, GitHub Desktop, or your IDE's Git support. Open the folder in your IDE as a Maven project.
2. **Set the `DB_PASSWORD` environment variable** to the password you chose for the `postgres` user when you installed PostgreSQL. The app reads the password from it, so it never goes into Git.
   - **Windows:** search the Start menu for **Edit environment variables for your account**, click **New**, and enter `DB_PASSWORD` as the name and your password as the value. Or, in PowerShell: `setx DB_PASSWORD "your-password"`
   - **Mac:** in Terminal: `echo 'export DB_PASSWORD="your-password"' >> ~/.zshrc`
3. **Close and reopen your IDE and every terminal.** Programs only see a new environment variable after they restart. Check it in a new terminal: `echo $env:DB_PASSWORD` (Windows PowerShell) or `echo $DB_PASSWORD` (Mac) prints your password.
4. **Start the app:** run `SocialMediaApplication` from your IDE, or in a terminal in the project folder run `.\mvnw spring-boot:run` (Windows) or `./mvnw spring-boot:run` (Mac). It's working when the log ends with `Started SocialMediaApplication` and `Tomcat started on port 8080`.

The database settings are already in `src/main/resources/application.properties`: PostgreSQL on `localhost:5432`, database `postgres`, user `postgres`, and `ddl-auto=create-drop`, so Hibernate creates your tables from your entities each time the app starts and drops them when it stops. To see the tables, open pgAdmin and go to **Servers → PostgreSQL 16 → Databases → postgres → Schemas → public → Tables** while the app is running (right-click **Refresh** after starting it).

**If the app doesn't start:**
- `password authentication failed for user "postgres"`: `DB_PASSWORD` isn't set, or the IDE was open when you set it. Check step 3, then restart the IDE.
- `Connection refused` on port 5432: PostgreSQL isn't running. Start it (Windows: **Services** → **postgresql-x64-16** → **Start**; Mac: open the PostgreSQL app or run `brew services start postgresql@16`).
- `Port 8080 was already in use`: another copy of the app is still running. Stop it in your IDE (or close that terminal) and start again.

### Run the tests

With the app running, in a terminal in the project folder:
```
newman run "Social Media Test Suite.postman_collection.json" -e "Social Media.postman_environment.json"
```
**Restart the app before each run.** The suite creates its own users and tweets and expects an empty database, and its cleanup only soft-deletes. Restarting gives you a fresh, empty database because of `create-drop`.

**Due dates**
- **Infrastructure, Wednesday:** every issue on your board has an owner, and every issue in the **Infrastructure** milestone is closed. The project builds and starts against PostgreSQL. Your entities, DTOs, mappers and repositories are merged to `main` through pull requests, and there's a controller method for every endpoint (it can return nothing yet).
- **Final, Tuesday after the project week:** the API passes the test suite, and every merged change went through a reviewed pull request linked to an issue.

## How Your Group Works

Your repo comes with a **project board**, **issues** turned on, and a **protected `main` branch**. Use them the way a development team at a company does. Your instructor reviews the board, issues and pull requests as well as the code.

Use whatever Git tool you know: the command line, GitHub Desktop, or your IDE's built-in Git. The steps below say what to do. For how to do each one in your tool, and how to be a good teammate in a shared repo, read [Working in a Team Repo: Git Flow and Etiquette](https://fasttrack.cooksys.dev/courses/19/pages/working-in-a-team-repo-git-flow-and-etiquette) in Canvas (module **Social Media Group Project**).

### Plan on the board
- **Your board starts full.** Every piece of work is already an issue in **Backlog**: the entities, DTOs, mappers, repositories, services, controllers and error handling (milestone **Infrastructure**, due Wednesday), then one issue per endpoint (milestone **Endpoints**, due with the final). Labels show the layer (`entity`, `dto`, `mapper`, ...) and the area (`users`, `tweets`, `hashtags`, `validate`). `good first issue` marks small, self-contained work.
- **First, as a group:** read through the issues together and assign each one an owner. Split an issue if it's too big for a few hours, and add your own when you find more work. When something breaks, open an issue labeled `bug`.
- **Every issue has one assignee.** Move your issue across the board as you work: **Backlog → In Progress → In Review → Done**. Nobody has more than one issue In Progress.

### Branch per issue
`main` always builds and starts. Nobody commits to it directly: the branch protection blocks it.

1. Pull the latest `main`, then create a branch for your issue, named `<type>/<issue number>-<short-name>`. Examples: `feature/12-follow-endpoints`, `fix/31-feed-order`, `setup/2-postgres-config`.
2. Commit small, working steps with messages that say what changed: "Add follow and unfollow to UserService", not "updates".
3. Before opening a pull request, merge the latest `main` into your branch and run the test suite.

### Pull requests and review
- **Open a pull request into `main`.** The description opens with a template: fill in what changed, `Closes #<issue number>` (so the issue closes when it merges), how you tested it, and any AI help you used.
- **One teammate reviews and approves before it merges.** A reviewer reads the code, pulls the branch if needed, and comments on anything unclear. Approving means "I'd be fine maintaining this."
- **Merge, then delete the branch.** Move the issue to **Done**.
- **Merge conflicts** happen when two branches change the same lines. Resolve them on your branch, rerun the tests, then merge.

### Stand-ups
Each morning, post in your group's Teams channel: what you finished, what you're working on (with the issue number), and anything blocking you.

## Specification

### Data you send and receive

Request and response bodies are JSON. `?` marks an optional property; everything else is required.

```json
// UserResponseDto
{ "username": "String", "profile": ProfileDto, "joined": "Timestamp" }
// ProfileDto
{ "firstName?": "String", "lastName?": "String", "email": "String", "phone?": "String" }
// CredentialsDto
{ "username": "String", "password": "String" }
// UserRequestDto
{ "credentials": CredentialsDto, "profile": ProfileDto }
// TweetRequestDto
{ "content": "String", "credentials": CredentialsDto }
// TweetResponseDto
{ "id": "Integer", "author": UserResponseDto, "posted": "Timestamp", "content?": "String", "inReplyTo?": TweetResponseDto, "repostOf?": TweetResponseDto }
// HashtagDto
{ "label": "String", "firstUsed": "Timestamp", "lastUsed": "Timestamp" }
// ContextDto
{ "target": TweetResponseDto, "before": [ TweetResponseDto ], "after": [ TweetResponseDto ] }
```

- **Timestamps** can be an ISO-8601 string (Spring's default for `java.sql.Timestamp`) or a number of milliseconds. The tests accept either.
- **A user response never includes the password** or the credentials.
- **Three kinds of tweet:** a simple tweet has `content` only; a reply has `content` and `inReplyTo`; a repost has `repostOf` and no `content`.

### Rules for every endpoint

- **"Error"** means respond with a **4xx status** instead of a result. Use **404 Not Found** when something doesn't exist or is deleted, **400 Bad Request** for a bad or incomplete request body, and **401 Unauthorized** or **403 Forbidden** for credentials that don't match. The tests accept any 4xx.
- **Credentials must match an active user**, unless the endpoint says otherwise. Wrong or missing credentials are an error.
- **Deleting never removes a record.** It marks the user or tweet as deleted. A deleted user or tweet counts as not existing for every endpoint, and is left out of every list.
- **Lists of tweets are newest first** (reverse-chronological), wherever the endpoint returns tweets.
- **Mentions and hashtags come from content.** When a tweet with `content` is created (`POST tweets` or a reply), find each `@username` of an existing user and each `#label` in the content. Save the mentions, create any hashtag that doesn't exist yet, and update `lastUsed` on the ones that do. Labels are unique and case-insensitive.
- **`joined`, `posted` and `firstUsed` are set once**, when the record is created, and never change.

### Endpoints

**Users**

| Endpoint | Does | Returns | Error when |
|---|---|---|---|
| `GET users` | Lists active users | list of `UserResponseDto` | never |
| `POST users` | Creates a user (body: `UserRequestDto`). If the credentials match a **deleted** user, reactivate that user instead: same `joined`, tweets restored | `UserResponseDto` | body empty; `credentials`, `profile`, `username`, `password` or `email` missing; or an active user has that username |
| `GET users/@{username}` | Gets one user | `UserResponseDto` | no such active user |
| `PATCH users/@{username}` | Updates the profile (body: `UserRequestDto`). Only the profile fields sent are changed: an empty `profile` changes nothing | the updated `UserResponseDto` | no such active user; credentials missing or don't match; `profile` missing |
| `DELETE users/@{username}` | Deletes the user (body: `CredentialsDto`) | the user as it was before deleting | no such active user, or credentials don't match |
| `POST users/@{username}/follow` | The user in the body follows `{username}` (body: `CredentialsDto`) | nothing (any 2xx) | no such active user to follow; credentials missing or don't match; already following |
| `POST users/@{username}/unfollow` | The user in the body stops following `{username}` (body: `CredentialsDto`) | nothing (any 2xx) | no such active user; credentials missing or don't match; not following |
| `GET users/@{username}/feed` | That user's tweets plus the tweets of everyone they follow | list of `TweetResponseDto` | no such active user |
| `GET users/@{username}/tweets` | That user's tweets (simple, replies and reposts) | list of `TweetResponseDto` | no such active user |
| `GET users/@{username}/mentions` | Tweets whose content mentions `@{username}` | list of `TweetResponseDto` | no such active user |
| `GET users/@{username}/followers` | Active users who follow that user | list of `UserResponseDto` | no such active user |
| `GET users/@{username}/following` | Active users that user follows | list of `UserResponseDto` | no such active user |

**Tweets**

| Endpoint | Does | Returns | Error when |
|---|---|---|---|
| `GET tweets` | Lists active tweets | list of `TweetResponseDto` | never |
| `POST tweets` | Creates a simple tweet (body: `TweetRequestDto`) | the new `TweetResponseDto` | `content` missing; credentials missing or don't match |
| `GET tweets/{id}` | Gets one tweet | `TweetResponseDto` | no such active tweet |
| `DELETE tweets/{id}` | Deletes the tweet (body: `CredentialsDto` of its author). Replies and reposts of it stay intact | the tweet as it was before deleting | no such active tweet; credentials don't match the author |
| `POST tweets/{id}/like` | The user in the body likes the tweet (body: `CredentialsDto`). Liking a tweet twice succeeds and still counts as one like | nothing (any 2xx) | no such active tweet; credentials don't match |
| `POST tweets/{id}/reply` | Creates a reply (body: `TweetRequestDto`). The server sets `inReplyTo` | the new `TweetResponseDto` | no such active tweet; `content` missing; credentials don't match |
| `POST tweets/{id}/repost` | Creates a repost (body: `CredentialsDto`). The server sets `repostOf`; a repost has no `content` | the new `TweetResponseDto` | no such active tweet; credentials don't match |
| `GET tweets/{id}/tags` | Hashtags used in that tweet | list of `HashtagDto` | no such active tweet |
| `GET tweets/{id}/likes` | Active users who liked that tweet | list of `UserResponseDto` | no such active tweet |
| `GET tweets/{id}/context` | The tweet's reply chain (see below) | `ContextDto` | no such active tweet |
| `GET tweets/{id}/replies` | Direct replies to that tweet | list of `TweetResponseDto` | no such active tweet |
| `GET tweets/{id}/reposts` | Direct reposts of that tweet | list of `TweetResponseDto` | no such active tweet |
| `GET tweets/{id}/mentions` | Active users mentioned in that tweet | list of `UserResponseDto` | no such active tweet |

**Context:** `target` is the tweet itself. `before` is the chain of tweets it replies to, oldest first. `after` is every reply below it, including replies to replies, flattened into one list, oldest first. Deleted tweets are left out, but replies below a deleted tweet still count.

**Hashtags and validation**

| Endpoint | Does | Returns | Error when |
|---|---|---|---|
| `GET tags` | Lists every hashtag | list of `HashtagDto` | never |
| `GET tags/{label}` | Active tweets using that hashtag | list of `TweetResponseDto` | no such hashtag |
| `GET validate/tag/exists/{label}` | Whether that hashtag exists | `boolean` | never |
| `GET validate/username/exists/@{username}` | Whether an active user has that username | `boolean` | never |
| `GET validate/username/available/@{username}` | Whether that username is free to use | `boolean` | never |

## Concepts You Will Need

### Relationships between entities
Tweets point at users, at other tweets (replies and reposts) and at hashtags. Users point at other users (follows) and at tweets (likes, mentions). Which of these are one-to-many, and which are many-to-many with a join table? Which side owns each relationship?

Watch out for Lombok on entities. `@Data` generates `equals`, `hashCode` and `toString` from every field, relationships included. If a `User`'s `toString` prints its tweets and each `Tweet` prints its author, what happens? Look up how to leave a field out of what Lombok generates.

### Embeddable classes
Credentials and profile are their own Java classes but live in the user's table. Look up `@Embeddable` and `@Embedded`, and what happens to column names when an entity embeds two of them.

### Soft delete
"Deleting" sets a flag. Every query that lists or finds records now has to leave deleted ones out. Where in your code does that rule live, so nobody forgets it?

### Parsing content
Mentions and hashtags come from the tweet text. How will you find every `@word` and `#word` in a string, and what counts as the end of the word?

## Thinking Through `GET tweets/{id}/context`

`GET tweets/{id}/context` is the hardest endpoint. `before` walks up the chain of `inReplyTo` links to the first tweet. `after` has to collect every reply below the target, at any depth, and then sort them by time. Deleted tweets drop out of the result, but the replies below them don't.

**Question:** If you only follow active replies, what do you miss? And once you've collected the replies, which order are they in before you sort them?

## Understanding the Test Results

The tests are in `Social Media Test Suite.postman_collection.json` (Postman, run with newman). The suite runs its requests in order: it creates two users, has them follow each other and tweet, then checks every endpoint against that data. Read the failure message first: it names the check that failed and what your API returned.

The tests cover:
- Creating, updating, reading and deleting users, including every error case and reactivating a deleted user
- Following and unfollowing, and the followers and following lists
- Feed, tweets and mentions for a user, newest first
- Creating tweets, with mentions and hashtags parsed from the content
- Getting tweets and hashtags, likes, replies, reposts and context
- Deleting tweets, and leaving deleted tweets out of results
- The three validate endpoints
- The shape of every response, checked against the Specification

**Error cases are scored at the end of the run**, in the last request (`Results / Error cases`). An error case only counts if the same endpoint also returned a success somewhere in the run. A missing endpoint returns a 4xx too, so this stops an empty project from scoring. If the success part fails, the endpoint isn't working yet (or doesn't exist): fix that before the error case.


## Suggested Order

1. **Set up and plan together:** everyone works through **Before you start: checklist** and **Set up your computer**, and starts the app. Then go through the board, assign every issue, and agree who reviews whose pull requests.
2. **Entities and the database:** start the app and check the tables PostgreSQL creates.
3. **Users:** `POST users`, `GET users`, `GET users/@{username}`, then `PATCH` and `DELETE`.
4. **The validate endpoints:** small, and they reuse your user lookups.
5. **Follow and unfollow,** then the followers and following lists.
6. **`POST tweets`** with mention and hashtag parsing, then `GET tweets` and `GET tweets/{id}`.
7. **Feed, tweets and mentions** for a user.
8. **Likes, replies and reposts.**
9. **Context,** then `DELETE tweets/{id}`.

The suite runs in order, so early failures can cause later ones. Fix the first failure first.

## A Note on Using AI Tools

**Use AI to understand, not to produce your solution.** On assignments, AI can explain a concept, an error or a piece of code, but it can't write your solution. Evaluations allow no AI. AI Readiness exercises expect it. From Week 5, the FastTrack company AI policy applies to every AI tool you use.

**Good question:** "What's the difference between a `@ManyToMany` join table and a separate entity for a relationship like follows?" · **Not a good question:** "Write the context endpoint for my tweet service."

## Getting Help

Ask early, in Thursday office hours (10–11 AM Central) or in Teams. Bring the failing test's message: it usually points straight at the problem.
