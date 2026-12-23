CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL,
    approved      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    DATETIME(6)  NOT NULL
);

CREATE TABLE IF NOT EXISTS elections (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150)  NOT NULL,
    description VARCHAR(1000),
    status      VARCHAR(10)   NOT NULL,
    created_at  DATETIME(6)   NOT NULL,
    started_at  DATETIME(6),
    closed_at   DATETIME(6)
);

CREATE TABLE IF NOT EXISTS candidates (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    election_id BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    party       VARCHAR(100),
    bio         VARCHAR(1000),
    UNIQUE (election_id, name),
    UNIQUE (id, election_id),
    FOREIGN KEY (election_id) REFERENCES elections (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS voter_elections (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    election_id BIGINT      NOT NULL,
    voter_id    BIGINT      NOT NULL,
    voted_at    DATETIME(6) NOT NULL,
    UNIQUE (election_id, voter_id),
    FOREIGN KEY (election_id) REFERENCES elections (id),
    FOREIGN KEY (voter_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS votes (
    id           VARCHAR(36) PRIMARY KEY,
    election_id  BIGINT NOT NULL,
    candidate_id BIGINT NOT NULL,
    FOREIGN KEY (candidate_id, election_id) REFERENCES candidates (id, election_id)
);
