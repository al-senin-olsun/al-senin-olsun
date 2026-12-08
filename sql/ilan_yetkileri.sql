GRANT SELECT
ON al_senin_olsun.kategoriler
TO 'aso_app'@'localhost';

GRANT SELECT, INSERT, UPDATE
ON al_senin_olsun.ilanlar
TO 'aso_app'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE
ON al_senin_olsun.ilan_fotograflari
TO 'aso_app'@'localhost';