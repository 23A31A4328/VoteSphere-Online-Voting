# VoteSphere

A Java full stack demonstration election system: Spring Boot, MySQL, and HTML/CSS/JavaScript.
It is an academic project, not a certified platform for public or government elections.

## You need

- JDK 17 or newer
- Maven 3.6.3 or newer
- MySQL 8, running
- VS Code (with "Extension Pack for Java") and Postman

## Run it

Set your MySQL password and choose the first admin account.

Windows PowerShell:

```powershell
$env:DB_PASSWORD="your-mysql-password"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="choose-8-or-more-characters"
mvn spring-boot:run
```

macOS or Linux:

```bash
export DB_PASSWORD='your-mysql-password'
export ADMIN_EMAIL='admin@example.com'
export ADMIN_PASSWORD='choose-8-or-more-characters'
mvn spring-boot:run
```

The MySQL user defaults to `root` (change with `DB_USERNAME`). The database and tables are
created on first start. Open http://localhost:8080.

## Demo script

1. Register a voter.
2. Log in as admin, open **Voters**, approve the voter.
3. Create an election, add two candidates, start it.
4. Log out, log in as the voter, vote. The Vote buttons disappear.
5. Log in as admin, close the election.
6. Open **Results**.

To show both roles at once, use a normal window and a private window.

## Testing with Postman

Import `postman/VoteSphere.postman_collection.json`, set `adminPassword` and `voterPassword`
(8+ characters) in the collection variables, and run the collection on an empty database.

## Code map

| Folder | Role |
|---|---|
| controller | REST endpoints and error responses |
| service | Business rules (`VotingService` is the core) |
| repository | Database access |
| entity | Table mappings |
| dto | Request and response bodies |
| config | Security and first admin |

## Likely viva questions

**How is duplicate voting prevented?** `voter_elections` has a unique constraint on
(election_id, voter_id). The service also checks first to give a friendly message, but the
constraint is what holds when two requests arrive together.

**Why does `votes` have no voter id?** So the tables do not record who chose whom.
Participation and ballots are stored separately and saved in one transaction.

**What happens if someone votes while the admin is closing?** Voting takes a shared lock on the
election row and closing takes an exclusive lock, so one finishes before the other starts.

**How are passwords stored?** As BCrypt hashes.

**What is CSRF protection for?** It stops another website from submitting requests using your
logged-in session.

**How are roles enforced?** On the server, by URL pattern in `SecurityConfig`. Hiding a button
in the browser is not security.

**What are the limitations?** No email verification, no login rate limiting, no password reset,
no HTTPS setup, and ballot secrecy does not extend to database logs.
