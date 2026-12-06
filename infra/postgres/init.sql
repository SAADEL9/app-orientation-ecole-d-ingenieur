CREATE USER auth WITH PASSWORD 'auth';
CREATE DATABASE auth_db OWNER auth;
CREATE USER catalog WITH PASSWORD 'catalog';
CREATE DATABASE catalog_db OWNER catalog;

CREATE USER profile WITH PASSWORD 'profile';
CREATE DATABASE profile_db OWNER profile;

CREATE USER recommendation WITH PASSWORD 'recommendation';
CREATE DATABASE recommendation_db OWNER recommendation;

CREATE USER tracking WITH PASSWORD 'tracking';
CREATE DATABASE tracking_db OWNER tracking;