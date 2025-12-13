USE kamaldb;

CREATE TABLE IF NOT EXISTS environment_data (
  id INT AUTO_INCREMENT PRIMARY KEY,
  water_pollution DECIMAL(10,6),
  air_quality DECIMAL(10,6),
  country VARCHAR(100),
  region VARCHAR(100),
  city VARCHAR(100)  
);

TRUNCATE TABLE environment_data;

SHOW VARIABLES LIKE 'secure_file_priv';

LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 8.0/Uploads/cities_air_quality_water_pollution.18-10-2021.csv'
INTO TABLE environment_data
FIELDS TERMINATED BY ',' 
OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\r\n'
IGNORE 1 LINES
(@city, @region, @country, @aq, @wp)
SET
    water_pollution = CAST(TRIM(@wp) AS DECIMAL(10,6)),
    air_quality     = CAST(TRIM(@aq) AS DECIMAL(10,6)),
    country         = NULLIF(REPLACE(TRIM(@country), '"', ''), ''),
    region          = NULLIF(REPLACE(TRIM(@region), '"', ''), ''),
    city            = NULLIF(REPLACE(TRIM(@city), '"', ''), '');
  
/* Print the table */
SELECT id, water_pollution, air_quality, country, region, city   
FROM environment_data;


SELECT user, host, plugin FROM mysql.user;
