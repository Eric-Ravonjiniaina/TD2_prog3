CREATE DATABASE mini_football_db;
CREATE USER mini_football_db_manager;
GRANT CONNECT on DATABASE mini_football_db TO mini_football_db_manager;
GRANT CREATE ON SCHEMA public TO mini_football_db_manager;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public to mini_football_db_manager;