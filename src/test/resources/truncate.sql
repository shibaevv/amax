use public;

-- DML (data) script
-- BEGIN TRANSACTION;

DELETE FROM series_data;
DELETE FROM amax_rule_input;
DELETE FROM amax_rule;
DELETE FROM key_tag;
DELETE FROM series_data_key;
DELETE FROM tag;

ALTER TABLE series_data AUTO_INCREMENT = 1;
ALTER TABLE amax_rule_input AUTO_INCREMENT = 1;
ALTER TABLE amax_rule AUTO_INCREMENT = 1;
ALTER TABLE series_data_key AUTO_INCREMENT = 1;
ALTER TABLE tag AUTO_INCREMENT = 1;

-- COMMIT;
