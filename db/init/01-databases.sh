#!/bin/bash
# Rulează o singură dată, la prima pornire a containerului MySQL (volum gol).
# Câte o schemă și un utilizator MySQL pentru fiecare microserviciu (database per service).
# Tabelele le creează Hibernate la pornirea serviciilor (ddl-auto=update); structura de referință e în db/schema.sql.
mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS identity_db;
CREATE DATABASE IF NOT EXISTS station_db;
CREATE DATABASE IF NOT EXISTS booking_db;

CREATE USER IF NOT EXISTS 'identity_user'@'%' IDENTIFIED BY '${DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'station_user'@'%' IDENTIFIED BY '${DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'booking_user'@'%' IDENTIFIED BY '${DB_PASSWORD}';

GRANT ALL PRIVILEGES ON identity_db.* TO 'identity_user'@'%';
GRANT ALL PRIVILEGES ON station_db.* TO 'station_user'@'%';
GRANT ALL PRIVILEGES ON booking_db.* TO 'booking_user'@'%';
FLUSH PRIVILEGES;
SQL
