-- Run after first app launch and loading sample data.
USE rwh_db;

-- 1. JOIN: tank status of all buildings (including those without tanks).
SELECT b.name, t.capacity, t.current_level,
       ROUND(100 * t.current_level / NULLIF(t.capacity, 0), 2) AS utilization_percent
FROM building b LEFT JOIN tank t ON b.id = t.building_id;

-- 2. Aggregation: water consumption by purpose.
SELECT COALESCE(purpose, 'General') AS purpose, SUM(litres) AS total_litres
FROM usage_log GROUP BY COALESCE(purpose, 'General') ORDER BY total_litres DESC;

-- 3. Subquery: buildings whose recorded total usage exceeds the average
-- total usage across buildings with usage records.
SELECT b.name, SUM(u.litres) AS total_used
FROM building b JOIN usage_log u ON b.id = u.building_id
GROUP BY b.id, b.name
HAVING SUM(u.litres) > (
    SELECT AVG(per_building.total_used)
    FROM (SELECT SUM(litres) AS total_used FROM usage_log GROUP BY building_id) AS per_building
);

-- 4. View + join: monthly water balance and storage efficiency.
SELECT b.name, m.report_year, m.report_month, m.rainfall_mm, m.harvested,
       m.`stored`, m.litres_used, m.overflow,
       ROUND(100 * m.`stored` / NULLIF(m.harvested, 0), 2) AS storage_efficiency_percent
FROM monthly_water_summary m JOIN building b ON m.building_id = b.id
ORDER BY m.report_year DESC, m.report_month DESC, b.name;

-- 5. GROUP BY / HAVING: buildings with more than one overflow event.
SELECT b.name, COUNT(*) AS overflow_events, SUM(h.overflow) AS overflow_litres
FROM building b JOIN harvest_log h ON b.id = h.building_id
WHERE h.overflow > 0 GROUP BY b.id, b.name HAVING COUNT(*) > 1;
