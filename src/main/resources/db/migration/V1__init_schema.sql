CREATE TABLE users (
                       id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                       full_name     VARCHAR(100) NOT NULL,
                       email         VARCHAR(150) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
                       created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reports (
                         id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                         user_id     BIGINT       NOT NULL,
                         file_name   VARCHAR(255) NOT NULL,
                         file_path   VARCHAR(500) NOT NULL,
                         file_type   VARCHAR(20)  NOT NULL,
                         status      VARCHAR(20)  NOT NULL DEFAULT 'UPLOADED',
                         report_date DATE NULL,
                         uploaded_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT fk_reports_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE test_results (
                              id        BIGINT AUTO_INCREMENT PRIMARY KEY,
                              report_id BIGINT         NOT NULL,
                              user_id   BIGINT         NOT NULL,
                              test_name VARCHAR(100)   NOT NULL,
                              value     DECIMAL(12,3)  NOT NULL,
                              unit      VARCHAR(30)    NULL,
                              ref_low   DECIMAL(12,3)  NULL,
                              ref_high  DECIMAL(12,3)  NULL,
                              flag      VARCHAR(10)    NOT NULL DEFAULT 'NORMAL',
                              test_date DATE           NOT NULL,
                              CONSTRAINT fk_results_report FOREIGN KEY (report_id) REFERENCES reports(id),
                              CONSTRAINT fk_results_user   FOREIGN KEY (user_id)   REFERENCES users(id),
                              INDEX idx_results_trend (user_id, test_name, test_date)
);

CREATE TABLE reference_ranges (
                                  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  test_name VARCHAR(100)  NOT NULL UNIQUE,
                                  unit      VARCHAR(30)   NOT NULL,
                                  min_value DECIMAL(12,3) NULL,
                                  max_value DECIMAL(12,3) NULL
);

CREATE TABLE daily_entries (
                               id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                               user_id     BIGINT        NOT NULL,
                               entry_type  VARCHAR(30)   NOT NULL,
                               value       DECIMAL(10,2) NOT NULL,
                               unit        VARCHAR(20)   NULL,
                               note        VARCHAR(255)  NULL,
                               recorded_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_entries_user FOREIGN KEY (user_id) REFERENCES users(id),
                               INDEX idx_entries_user_type (user_id, entry_type, recorded_at)
);