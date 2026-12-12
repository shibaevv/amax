use public;

-- DML (data) script
SET AUTOCOMMIT OFF;
BEGIN TRANSACTION;

INSERT INTO tag_type
  (tag_type_name, tag_type_title)
SELECT * FROM (VALUES
  ('ENTITY',        'Entity'),
  ('GROUP',         'Group'),
  ('DIVISION',      'Division'),
  ('DESK',          'Desk'),
  ('ASSET_CLASS',   'Asset Class'),
  ('REPORT_TYPE',   'Report Type'),
  ('RISK_CATEGORY', 'Risk Category'),
  ('MOVE_TYPE',     'Move Type'),
  ('MOVE',          'Move')
) WHERE NOT EXISTS (SELECT 1 FROM tag_type);

INSERT INTO tag
  (tag_name, tag_title, tag_type_id)
SELECT * FROM (VALUES
  -- ENTITY
  ('[ALL]', 'Wildcard', 1),
  ('E1',    'Entity 1', 1),
  ('E2',    'Entity 2', 1),
  -- GROUP
  ('[ALL]', 'Wildcard', 2),
  ('G1',    'Group 1',  2),
  ('G2',    'Group 2',  2)
) WHERE NOT EXISTS (SELECT 1 FROM tag);

INSERT INTO series_data_key
  (key_name, key_title, key_type, currency_code, key_alias)
SELECT * FROM (VALUES
  -- Template key
  ('T1', 'Template Key 01', 'T', 'AUD', '[ALL].G1'),
  -- Wildcard key
  ('W1', 'Wildcard Key 01', 'W', 'AUD', '[ALL].G1'),
  -- raw keys
  ('I1', 'Raw Key 01',      'R', 'AUD', 'E1.G1'),
  ('I2', 'Raw Key 02',      'R', 'AUD', 'E1.G2'),
  ('I3', 'Raw Key 03',      'R', 'AUD', 'E2.G2'),
  -- aggregated keys
  ('O1', 'Agg Key 01',      'A', 'AUD', 'TBD')
) WHERE NOT EXISTS (SELECT 1 FROM series_data_key);

INSERT INTO key_tag
  (key_id, tag_id)
SELECT * FROM (VALUES
  -- Wildcard key W1
  (2, 1), (2, 4),
  -- raw keys
  (3, 2), (3, 5),
  (4, 2), (4, 6),
  (5, 3), (5, 6)
) WHERE NOT EXISTS (SELECT 1 FROM key_tag);

INSERT INTO amax_rule
  (expression)
SELECT * FROM (VALUES
  ('#ITR( #TMPL( #T1 ), #SUM( #INCL( #W1 ) ) )')
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule);

INSERT INTO amax_rule_input
  (name, rule_id, key_id, param_type_id)
SELECT * FROM (VALUES
  -- ITR
  ('T1 ITR',      1,  1,  10),
  ('W1 ITR',      1,  2,  10),
  ('O1 ITR',      1,  6,   2)
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule_input);

INSERT INTO series_data
  (key_id, series_data_date, series_data_value, currency_base, currency_code, series_data_title)
SELECT * FROM (VALUES
  (3, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I1 data'),
  (4, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I2 data'),
  (5, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I3 data')
) WHERE NOT EXISTS (SELECT 1 FROM series_data);

COMMIT;
