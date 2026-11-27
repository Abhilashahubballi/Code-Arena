CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  created_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE problems (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  slug VARCHAR(80) NOT NULL UNIQUE,
  title VARCHAR(200) NOT NULL,
  statement MEDIUMTEXT NOT NULL,
  difficulty VARCHAR(10) NOT NULL,
  time_limit_ms INT NOT NULL,
  memory_limit_kb INT NOT NULL,
  published BOOLEAN NOT NULL DEFAULT FALSE,
  created_by BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_p_user FOREIGN KEY (created_by) REFERENCES users(id),
  INDEX idx_p_pub (published, difficulty)
) ENGINE=InnoDB;

CREATE TABLE test_cases (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  problem_id BIGINT NOT NULL,
  input MEDIUMTEXT NOT NULL,
  expected_output MEDIUMTEXT NOT NULL,
  is_sample BOOLEAN NOT NULL DEFAULT FALSE,
  position INT NOT NULL,
  CONSTRAINT fk_tc_problem FOREIGN KEY (problem_id) REFERENCES problems(id) ON DELETE CASCADE,
  INDEX idx_tc_problem (problem_id, position)
) ENGINE=InnoDB;

CREATE TABLE contests (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  description VARCHAR(4000),
  kind VARCHAR(20) NOT NULL,
  starts_at DATETIME(6) NOT NULL,
  ends_at DATETIME(6) NOT NULL,
  duration_minutes INT NULL,
  published BOOLEAN NOT NULL DEFAULT FALSE,
  created_by BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_c_user FOREIGN KEY (created_by) REFERENCES users(id),
  INDEX idx_c_pub (published, starts_at)
) ENGINE=InnoDB;

CREATE TABLE contest_problems (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  contest_id BIGINT NOT NULL,
  problem_id BIGINT NOT NULL,
  points INT NOT NULL,
  position INT NOT NULL,
  CONSTRAINT fk_cp_contest FOREIGN KEY (contest_id) REFERENCES contests(id) ON DELETE CASCADE,
  CONSTRAINT fk_cp_problem FOREIGN KEY (problem_id) REFERENCES problems(id),
  UNIQUE KEY uq_cp (contest_id, problem_id)
) ENGINE=InnoDB;

CREATE TABLE participations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  contest_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  started_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_pt_contest FOREIGN KEY (contest_id) REFERENCES contests(id) ON DELETE CASCADE,
  CONSTRAINT fk_pt_user FOREIGN KEY (user_id) REFERENCES users(id),
  UNIQUE KEY uq_pt (contest_id, user_id)
) ENGINE=InnoDB;

CREATE TABLE submissions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  problem_id BIGINT NOT NULL,
  contest_id BIGINT NULL,
  language VARCHAR(20) NOT NULL,
  source_code MEDIUMTEXT NOT NULL,
  status VARCHAR(20) NOT NULL,
  passed INT NOT NULL DEFAULT 0,
  total INT NOT NULL DEFAULT 0,
  time_ms INT NULL,
  memory_kb INT NULL,
  message TEXT NULL,
  attempts INT NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL,
  started_at DATETIME(6) NULL,
  CONSTRAINT fk_s_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_s_problem FOREIGN KEY (problem_id) REFERENCES problems(id),
  INDEX idx_s_user (user_id, created_at),
  INDEX idx_s_contest (contest_id, created_at),
  INDEX idx_s_status (status, created_at)
) ENGINE=InnoDB;
