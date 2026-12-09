use public;

-- DML (data) script
SET AUTOCOMMIT OFF;
BEGIN TRANSACTION;

INSERT INTO series_data_key
  (key_name, key_title, key_type, currency_code)
SELECT * FROM (VALUES
  -- raw keys
  ('I1', 'Raw Key 01', 'R', 'AUD'),
  ('I2', 'Raw Key 02', 'R', 'AUD'),
  ('I3', 'Raw Key 03', 'R', 'AUD'),
  -- aggregated keys
  ('O1', 'Agg Key 01', 'A', 'AUD'),
  ('O2', 'Agg Key 02', 'A', 'AUD'),
  ('O3', 'Agg Key 03', 'A', 'AUD'),
  ('O4', 'Agg Key 04', 'A', 'AUD'),
  ('O5', 'Agg Key 05', 'A', 'AUD'),
  ('O6', 'Agg Key 06', 'A', 'AUD'),
  ('O7', 'Agg Key 07', 'A', 'AUD'),
  ('O8', 'Agg Key 08', 'A', 'AUD'),
  ('O9', 'Agg Key 09', 'A', 'AUD'),
  ('10', 'Agg Key 10', 'A', 'AUD'),
  ('11', 'Agg Key 11', 'A', 'AUD'),
  ('12', 'Agg Key 12', 'A', 'AUD')
) WHERE NOT EXISTS (SELECT 1 FROM series_data_key);

/*
#SUM( #INCL( #W1 ) )
#SUM( #TMPL( #T1 ), #TMPL( #T2 ) )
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
  ('#SUM(      #I1, #I2, #I3, 100 )'),
  ('#MULT(     #I1, #I2, 10 )'),
  ('#DIVD(     #I1, #I2 )'),
  ('#AVR(      #I1, #I2, #I3 )'),
  ('#SUBTRACT( #I1, #I2, 100 )'),
  ('#MAX(      #I1, #I2 )'),
  ('#MIN(      #I1, #I2 )'),
  ('#PERCENT(  #I1, #I2 )'),
  ('#SQRT(     #I1 )'),
  ('#LN(       #I1 )'),
  ('#LOG10(    #I1 )'),
  ('#SUBTRACT( #DIVD( #MULT( #SUM(  #I1, #I2 ), 100), #I3), #I2)')
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule);

INSERT INTO amax_rule_input
  (name, rule_id, key_id, param_type_id)
SELECT * FROM (VALUES
  -- SUM
  ('I1 name',     1,  1,  1),
  ('I2 name',     1,  2,  1),
  ('I3 name',     1,  3,  1),
  ('O1 SUM',      1,  4,  2),
  -- MULT
  ('I1 name',     2,  1,  1),
  ('I2 name',     2,  2,  1),
  ('O2 MULT',     2,  5,  2),
  -- DIVD
  ('I1 name',     3,  1,  1),
  ('I2 name',     3,  2,  1),
  ('O3 DIVD',     3,  6,  2),
  -- AVR
  ('I1 name',     4,  1,  1),
  ('I2 name',     4,  2,  1),
  ('I3 name',     4,  3,  1),
  ('O4 SUM',      4,  7,  2),
  -- SUBTRACT
  ('I1 name',     5,  1,  1),
  ('I2 name',     5,  2,  1),
  ('O5 SUBTRACT', 5,  8,  2),
  -- MAX
  ('I1 name',     6,  1,  1),
  ('I2 name',     6,  2,  1),
  ('O6 MAX',      6,  9,  2),
  -- MIN
  ('I1 name',     7,  1,  1),
  ('I2 name',     7,  2,  1),
  ('O7 MIN',      7, 10,  2),
  -- PERCENT
  ('I1 name',     8,  1,  1),
  ('I2 name',     8,  2,  1),
  ('O8 PERCENT',  8, 11,  2),
  -- SQRT
  ('I1 name',     9,  1,  1),
  ('O9 SQRT',     9, 12,  2),
  -- LN/LOG - Natural logarithm
  ('I1 name',    10,  1,  1),
  ('10 LN',      10, 13,  2),
  -- LOG10
  ('I1 name',    11,  1,  1),
  ('10 LOG10',   11, 14,  2),
  -- COMPLEX calculation
  ('I1 name',    12,  1,  1),
  ('I2 name',    12,  2,  1),
  ('I3 name',    12,  3,  1),
  ('10 COMPLEX', 12, 15,  2)
) WHERE NOT EXISTS (SELECT 1 FROM amax_rule_input);

INSERT INTO series_data
  (key_id, series_data_date, series_data_value, currency_base, currency_code, series_data_title)
SELECT * FROM (VALUES
  (1, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I1 data'),
  (2, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I2 data'),
  (3, DATEADD('DAY', -1, CURRENT_DATE), RAND() * (1000 - 100) + 100, 'EUR', 'AUD', 'I3 data')
) WHERE NOT EXISTS (SELECT 1 FROM series_data);

COMMIT;
