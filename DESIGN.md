# VoteSphere Design

Academic demonstration system. Not certified for public or government elections.

## Architecture

```
Browser (HTML, CSS, JS)  --REST/JSON-->  Spring Boot  --JPA-->  MySQL
                                         Controller > Service > Repository
```

Spring Boot also serves the frontend, so there is one application to run and no CORS setup.

## Database

| Table | Columns | Rules |
|---|---|---|
| users | id, full_name, email, password_hash, role, approved, created_at | email unique |
| elections | id, title, description, status, created_at, started_at, closed_at | status: DRAFT, ACTIVE, CLOSED |
| candidates | id, election_id, name, party, bio | name unique within an election |
| voter_elections | id, election_id, voter_id, voted_at | **(election_id, voter_id) unique** |
| votes | id (random UUID), election_id, candidate_id | **no voter column, no timestamp** |

`voter_elections` records *that* a person voted. `votes` records *what* was chosen.
Keeping them apart means the tables do not say who voted for whom. This is not full
ballot secrecy: someone with access to database logs could still match the two inserts.

## Rules

- A voter registers, then an admin approves the account. Only approved voters can vote.
- An election moves one way: DRAFT > ACTIVE > CLOSED.
- Candidates can be added, edited or removed only in DRAFT. Starting needs at least two.
- One vote per election, enforced by the unique constraint, so two simultaneous requests cannot both succeed.
- Voting and closing lock the election row, so no vote is counted after closing.
- Vote counts are calculated from `votes`, never stored separately.
- Results are visible to everyone only after closing. While an election is active the admin sees turnout only.

## Security

- Passwords hashed with BCrypt.
- Session cookie login, with CSRF protection on every request that changes data.
- Roles: `/api/admin/**` needs ADMIN, `/api/voter/**` needs VOTER.
- The first admin is created from the `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables.

## REST API

| Method | Path | Who | Purpose |
|---|---|---|---|
| GET | /api/auth/csrf | anyone | Get CSRF token |
| POST | /api/auth/register | anyone | Voter registration |
| POST | /api/auth/login | anyone | Log in |
| POST | /api/auth/logout | signed in | Log out |
| GET | /api/auth/me | signed in | Current user |
| GET | /api/admin/voters | admin | List voters |
| PUT | /api/admin/voters/{id}/approval | admin | Approve or block |
| DELETE | /api/admin/voters/{id} | admin | Delete a voter who has never voted |
| GET, POST | /api/admin/elections | admin | List, create |
| PUT, DELETE | /api/admin/elections/{id} | admin | Edit or delete a draft |
| POST | /api/admin/elections/{id}/start | admin | Start |
| POST | /api/admin/elections/{id}/close | admin | Close |
| GET, POST | /api/admin/elections/{id}/candidates | admin | List, add |
| PUT, DELETE | /api/admin/candidates/{id} | admin | Edit, remove |
| GET | /api/voter/elections | voter | Active elections and voting status |
| GET | /api/voter/elections/{id}/candidates | voter | Candidate profiles |
| POST | /api/voter/elections/{id}/vote | voter | Cast vote |
| GET | /api/results | signed in | Closed elections |
| GET | /api/results/{id} | signed in | Counts and winner or tie |

## Pages

| Page | Contents |
|---|---|
| index.html | Login and registration |
| admin.html | Tabs: Elections (with candidates, start, close), Voters, Results |
| voter.html | Tabs: Active elections (candidates, vote), Results |

## Folders

```
votesphere/
  pom.xml
  src/main/java/com/votesphere/
    config/  controller/  dto/  entity/  repository/  service/
  src/main/resources/
    application.properties  schema.sql  static/
  postman/
```
