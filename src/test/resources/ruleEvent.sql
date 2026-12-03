use public;

-- DML (data) script
SET AUTOCOMMIT OFF;
BEGIN TRANSACTION;

INSERT INTO series_data_key
  (key_name, key_title, key_type, currency_code)
SELECT * FROM (VALUES
  ('I1', 'Raw Key 01', 'R', 'AUD'),
  ('I2', 'Raw Key 02', 'R', 'AUD'),
  ('O1', 'Agg Key 01', 'A', 'AUD'),
  ('O2', 'Agg Key 02', 'A', 'AUD')
) WHERE NOT EXISTS (SELECT 1 FROM series_data_key);

/*
#SUM( #I1, #I2, #I3 )
#SUM( #INCL( #W1 ) )
#SUM( #TMPL( #T1 ), #TMPL( #T2 ) )
#MULT( #I1, #I2, #I3 )
#MULT( #TMPL( #T1 ), 0.5 )
#DIVD( #AVR( #TMPL( #T1 ), #MULT( #TMPL( #T2 ), -1 ) ), 0.01 )
#AVR( #TMPL( #T1 ), #TMPL( #T2 ) )
#WSTOF( 5, #INCL( #W1, #EXCL( #W2, #W3 ), #W4 ) )
#WSTOF( 1, #TMPL( #T1 ), #TMPL( #T2 ), #TMPL( #T3 ), #TMPL( #T4 ), #TMPL( #T5 ), #TMPL( #T6 ), #TMPL( #T7 ), #TMPL( #T8 ), #TMPL( #T9 ), #TMPL( #T10 ) )
#ITR( #TMPL( #T1 ), #SUM( #INCL( #W2 ) ) )
 */
INSERT INTO amax_rule
  (expression)
SELECT * FROM (VALUES
  ('#SUM( #I1, #I2 )'),
  ('#MULT( #I1, #I2 )')
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule);

INSERT INTO amax_rule_input
  (name, rule_id, param_type_id, key_id)
SELECT * FROM (VALUES
  ('I1 name', 1, 1, 1),
  ('I2 name', 1, 1, 2),
  ('O1 name', 1, 2, 3),
  ('I1 name', 2, 1, 1),
  ('I2 name', 2, 1, 2),
  ('O2 name', 2, 2, 4)
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule_input);

INSERT INTO series_data
  (series_data_date, key_id, series_data_value, currency_base, currency_code, series_data_title)
SELECT * FROM (VALUES
  (DATEADD('DAY', -1, CURRENT_DATE), 1, RAND() * (1000 - 100) + 100, 'EUR', 'AUD', null),
  (DATEADD('DAY', -1, CURRENT_DATE), 2, RAND() * (1000 - 100) + 100, 'EUR', 'AUD', null)
) WHERE NOT EXISTS (SELECT 1 FROM series_data);

COMMIT;
