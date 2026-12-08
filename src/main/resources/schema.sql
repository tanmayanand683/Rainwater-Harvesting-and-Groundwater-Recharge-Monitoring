CREATE TABLE IF NOT EXISTS building (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    roof_area DOUBLE NOT NULL CHECK (roof_area > 0),
    roof_type VARCHAR(32) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tank (
    id INT PRIMARY KEY AUTO_INCREMENT,
    building_id INT NOT NULL UNIQUE,
    capacity DOUBLE NOT NULL CHECK (capacity > 0),
    current_level DOUBLE NOT NULL DEFAULT 0,
    CONSTRAINT fk_tank_building FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    CONSTRAINT chk_tank_level CHECK (current_level >= 0 AND current_level <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS rainfall (
    id INT PRIMARY KEY AUTO_INCREMENT,
    building_id INT NOT NULL,
    rain_date DATE NOT NULL,
    rainfall_mm DOUBLE NOT NULL CHECK (rainfall_mm >= 0),
    CONSTRAINT fk_rain_building FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    INDEX idx_rain_date (rain_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS usage_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    building_id INT NOT NULL,
    use_date DATE NOT NULL,
    litres DOUBLE NOT NULL CHECK (litres > 0),
    purpose VARCHAR(255),
    CONSTRAINT fk_usage_building FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    INDEX idx_usage_date (use_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS harvest_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    building_id INT NOT NULL,
    log_date DATE NOT NULL,
    harvested DOUBLE NOT NULL CHECK (harvested >= 0),
    `stored` DOUBLE NOT NULL CHECK (`stored` >= 0),
    overflow DOUBLE NOT NULL CHECK (overflow >= 0),
    CONSTRAINT fk_harvest_building FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    INDEX idx_harvest_date (log_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE OR REPLACE SQL SECURITY INVOKER VIEW monthly_water_summary AS
SELECT building_id, YEAR(event_date) AS report_year, MONTH(event_date) AS report_month,
       SUM(rainfall_mm) AS rainfall_mm, SUM(harvested) AS harvested,
       SUM(`stored`) AS `stored`, SUM(litres_used) AS litres_used, SUM(overflow) AS overflow
FROM (
    SELECT building_id, rain_date AS event_date, rainfall_mm,
           0 AS harvested, 0 AS `stored`, 0 AS litres_used, 0 AS overflow FROM rainfall
    UNION ALL
    SELECT building_id, log_date, 0, harvested, `stored`, 0, overflow FROM harvest_log
    UNION ALL
    SELECT building_id, use_date, 0, 0, 0, litres, 0 FROM usage_log
) AS water_events
GROUP BY building_id, YEAR(event_date), MONTH(event_date);
