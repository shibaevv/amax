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
  ('O2', 'Agg Key 02', 'A', 'AUD'),
  ('O3', 'Agg Key 03', 'A', 'AUD'),
  ('O4', 'Agg Key 04', 'A', 'AUD'),
  ('O5', 'Agg Key 05', 'A', 'AUD'),
  ('O6', 'Agg Key 06', 'A', 'AUD')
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
  ('#SUM(  #I1, #I2 )'),
  ('#MULT( #I1, #I2 )'),
  ('#DIVD( #I1, #I2 )'),
  ('#SUM(  #I1, 1000 )'),
  ('#MULT( #I1, 100 )'),
  ('#DIVD( #I1, 10 )')
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule);

INSERT INTO amax_rule_input
  (name, rule_id, key_id, param_type_id)
SELECT * FROM (VALUES
  -- SUM
  ('I1 name', 1, 1, 1),
  ('I2 name', 1, 2, 1),
  ('O1 SUM',  1, 3, 2),
  -- MULT
  ('I1 name', 2, 1, 1),
  ('I2 name', 2, 2, 1),
  ('O2 MULT', 2, 4, 2),
  -- DIVD
  ('I1 name', 3, 1, 1),
  ('I2 name', 3, 2, 1),
  ('O3 DIVD', 3, 5, 2),
  -- SUM
  ('I1 name', 4, 1, 1),
  ('O4 SUM',  4, 6, 2),
  -- MULT
  ('I1 name', 5, 1, 1),
  ('O5 MULT', 5, 7, 2),
  -- DIVD
  ('I1 name', 6, 1, 1),
  ('O6 DIVD', 6, 8, 2)
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule_input);

INSERT INTO series_data
  (key_id, series_data_date, series_data_value, currency_base, currency_code, series_data_title)
SELECT * FROM (VALUES
  (1, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', null),
  (2, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', null)
) WHERE NOT EXISTS (SELECT 1 FROM series_data);

COMMIT;
