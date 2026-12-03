use public;

-- DML (data) script
SET AUTOCOMMIT OFF;
BEGIN TRANSACTION;

INSERT INTO series_data_key
  (key_name, key_title, key_type, input_type, output_key_id, currency_code)
SELECT * FROM (VALUES
  ('I1', 'Raw Key 01', 'R', null, null, 'AUD'),
  ('I2', 'Raw Key 02', 'R', null, null, 'AUD'),
  ('O1', 'Agg Key 01', 'A', null, null, 'AUD'),
  ('O2', 'Agg Key 02', 'A', null, null, 'AUD')
) WHERE NOT EXISTS (SELECT 1 FROM series_data_key);

INSERT INTO amax_rule
  (expression)
SELECT * FROM (VALUES
  ('#SUM( #I1, #I2 )'),
  ('#MULT( #I1, #I2 )')
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule);

INSERT INTO amax_rule_input
  (name, rule_id, param_type_id, key_id, output_key_id)
SELECT * FROM (VALUES
  ('I1 name', 1, 1, 1, 3),
  ('I2 name', 1, 1, 2, 3),
  ('O1 name', 1, 2, 3, 3),
  ('I1 name', 2, 1, 1, 4),
  ('I2 name', 2, 1, 2, 4),
  ('O2 name', 2, 2, 4, 4)
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule_input);

INSERT INTO series_data
  (series_data_date, key_id, series_data_value, currency_base, currency_code, series_data_title)
SELECT * FROM (VALUES
  (DATEADD('DAY', -1, CURRENT_DATE), 1, RAND() * (1000 - 100) + 100, 'EUR', 'AUD', null),
  (DATEADD('DAY', -1, CURRENT_DATE), 2, RAND() * (1000 - 100) + 100, 'EUR', 'AUD', null)
) WHERE NOT EXISTS (SELECT 1 FROM series_data);

COMMIT;
