USE al_senin_olsun;

-- Ilan UPDATE islemi ilan satirini kilitler. TalepDAO da once ayni satiri
-- kilitler. Kilitli okuma eski transaction snapshot'ini kullanmaz.
-- BulusmaDAO satis tamamlanirken once rezervasyonu TAMAMLANDI yapar.
DELIMITER $$
DROP TRIGGER IF EXISTS trg_ilan_rezervasyon_korumasi$$
CREATE TRIGGER trg_ilan_rezervasyon_korumasi
BEFORE UPDATE ON ilanlar
FOR EACH ROW
BEGIN
    DECLARE v_rezervasyon_id INT DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_rezervasyon_id = NULL;

    SELECT rezervasyon_id INTO v_rezervasyon_id
    FROM rezervasyonlar
    WHERE aktif_ilan_id = OLD.ilan_id
    FOR UPDATE;

    IF v_rezervasyon_id IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Aktif rezervasyon bulunan ilan degistirilemez.';
    END IF;
END$$
DELIMITER ;

SHOW TRIGGERS FROM al_senin_olsun WHERE `Trigger` = 'trg_ilan_rezervasyon_korumasi';
