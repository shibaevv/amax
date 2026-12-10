use public;

-- DML (data) script
SET AUTOCOMMIT OFF;
BEGIN TRANSACTION;

INSERT INTO series_data_key
  (key_name, key_title, key_type, currency_code)
SELECT * FROM (VALUES
  -- raw keys
  ('I1', 'Raw Key 01',      'R', 'AUD'),
  ('I2', 'Raw Key 02',      'R', 'AUD'),
  ('I3', 'Raw Key 03',      'R', 'AUD'),
  -- Template keys
  ('T1', 'Template Key 01', 'T', 'AUD'),
  -- Wildcard keys
  ('W1', 'Wildcard Key 01', 'W', 'AUD'),
  -- aggregated keys
  ('O1', 'Agg Key 01',      'A', 'AUD')
) WHERE NOT EXISTS (SELECT 1 FROM series_data_key);

/*
#SUM( #INCL( #W1 ) )
#SUM( #TMPL( #T1 ), #TMPL( #T2 ) )
#MULT( #TMPL( #T1 ), 0.5 )
#DIVD( #AVR( #TMPL( #T1 ), #MULT( #TMPL( #T2 ), -1 ) ), 0.01 )
#AVR( #TMPL( #T1 ), #TMPL( #T2 ) )
#WSTOF( 5, #INCL( #W1, #EXCL( #W2, #W3 ), #W4 ) )
#WSTOF( 1, #TMPL( #T1 ), #TMPL( #T2 ), #TMPL( #T3 ), #TMPL( #T4 ), #TMPL( #T5 ), #TMPL( #T6 ), #TMPL( #T7 ), #TMPL( #T8 ), #TMPL( #T9 ), #TMPL( #T10 ) )
#ITR( #TMPL( #T1 ), #SUM( #INCL( #W1 ) ) )
 */
INSERT INTO amax_rule
  (expression)
SELECT * FROM (VALUES
  ('#ITR( #TMPL( #T1 ), #SUM( #INCL( #W1 ) ) )')
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule);

INSERT INTO amax_rule_input
  (name, rule_id, key_id, param_type_id)
SELECT * FROM (VALUES
  -- SUM
  ('I1 name',     1,  1,  1),
  ('I2 name',     1,  2,  1),
  ('I3 name',     1,  3,  1),
  ('T1 ITR',      1,  4,  1),
  ('W1 ITR',      1,  5,  1),
  ('O1 ITR',      1,  6,  2)
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule_input);

INSERT INTO series_data
  (key_id, series_data_date, series_data_value, currency_base, currency_code, series_data_title)
SELECT * FROM (VALUES
  (1, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I1 data'),
  (2, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I2 data'),
  (3, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I3 data')
) WHERE NOT EXISTS (SELECT 1 FROM series_data);

COMMIT;
