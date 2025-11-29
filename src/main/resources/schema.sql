-- github repo cache
CREATE TABLE IF NOT EXISTS github_repo_cache (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(256),
    description VARCHAR(512),
    clone_url VARCHAR(512),
    stars INT,
    created_at VARCHAR(64),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
CREATE INDEX idx_full_name on github_repo_cache (full_name);
CREATE INDEX idx_created_date on github_repo_cache (created_date);