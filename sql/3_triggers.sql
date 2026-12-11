SET search_path TO podaci;

-- before delete nad tablicom iskaznica ako postoji zadužena knjiga vezana uz tu iskaznicu (u posudbi)
CREATE OR REPLACE FUNCTION provjera_duznika() RETURNS TRIGGER
AS
$$
DECLARE zaduzeno posudba%rowtype;
BEGIN
	SELECT * INTO zaduzeno FROM posudba WHERE iskaznica_id = OLD.iskaznica_id AND status = TRUE; -- ako je posudba još aktivna
	IF FOUND THEN
		RAISE EXCEPTION 'Ne možete obrisati iskaznicu dok sve zadužene knjige nisu vraćene';
	END IF;
	DELETE FROM podaci.posudba WHERE iskaznica_id = OLD.iskaznica_id;
	RETURN OLD;
END;
$$ language plpgsql;

CREATE TRIGGER tg_delete_iskaznica_provjera
BEFORE DELETE
ON clanska_iskaznica
FOR EACH ROW
EXECUTE FUNCTION provjera_duznika();

-- knjiga se ne smije moći obrisati ako je posuđena
CREATE OR REPLACE OR REPLACE FUNCTION provjera_zaduzenosti_knjige() RETURNS TRIGGER
AS
$$
DECLARE posudene posudba%rowtype;
BEGIN
	SELECT * INTO posudene FROM posudba WHERE knjiga_id = OLD.knjiga_id AND status = TRUE;
	IF FOUND THEN
		RAISE EXCEPTION 'Ne možete obrisati knjigu dok nije vraćena u knjižnicu';
	END IF;
	DELETE FROM posudba WHERE knjiga_id=OLD.knjiga_id;
	RETURN OLD;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_delete_knjiga_provjera
BEFORE DELETE
ON knjiga
FOR EACH ROW
EXECUTE PROCEDURE provjera_zaduzenosti_knjige();

-- kad se dodaje stvar u narudžbu, treba automatski izračunati cijenu
CREATE OR REPLACE FUNCTION izracun_iznosa_racuna() RETURNS TRIGGER
AS
$$
	DECLARE 
		v_cijena NUMERIC(6,2);
		v_stanje INT;
		v_iskaznica_id INT;
		v_iznos_stavke NUMERIC(6,2);
BEGIN
	SELECT cijena, kolicina_na_stanju
	INTO v_cijena, v_stanje
	FROM artikl
	WHERE artikl_id = NEW.artikl_id;

	IF v_stanje < NEW.kolicina THEN
		RAISE EXCEPTION 'Željena količina artikla nije dostupna u skladištu';
	END IF;

	UPDATE artikl 
	SET kolicina_na_stanju = kolicina_na_stanju - NEW.kolicina 
	WHERE artikl_id = NEW.artikl_id;

	v_iznos_stavke = v_cijena * NEW.kolicina;
	UPDATE narudzba
	SET iznos = iznos + v_iznos_stavke
	WHERE narudzba_id = NEW.narudzba_id;

	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_iznos_narudzbe
AFTER INSERT
ON stavka_narudzbe
FOR EACH ROW
EXECUTE PROCEDURE izracun_iznosa_racuna();

-- dodjela bodova vjernosti za svaku na vrijeme vraćenu knjigu
CREATE OR REPLACE FUNCTION izracun_bodova_vjernosti() RETURNS TRIGGER
AS
$$ 
BEGIN
	IF NEW.rok_vracanja >= CURRENT_DATE 
	AND NEW.status = FALSE
	AND OLD.status = TRUE THEN
		UPDATE clanska_iskaznica
		SET bodovi_vjernosti = bodovi_vjernosti + 1
		WHERE iskaznica_id = NEW.iskaznica_id;
	END IF;
	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_bodovi_vjernosti 
AFTER UPDATE
ON posudba
FOR EACH ROW
EXECUTE PROCEDURE izracun_bodova_vjernosti();

-- Datum isteka iskaznice mora biti nakon datuma učlanjenja člana u knjižnicu
CREATE OR REPLACE FUNCTION provjera_datuma_iskaznice() RETURNS TRIGGER 
AS 
$$
DECLARE
    v_datum_uclanjenja DATE;
BEGIN
    SELECT datum_uclanjenja INTO v_datum_uclanjenja
    FROM clan
    WHERE OIB = NEW.clan;

    IF NEW.datum_isteka <= v_datum_uclanjenja THEN
        RAISE EXCEPTION 'Datum isteka iskaznice (%) mora biti nakon datuma učlanjenja člana (%)!',
            NEW.datum_isteka, v_datum_uclanjenja;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_provjera_datuma_iskaznice
BEFORE INSERT OR UPDATE ON clanska_iskaznica
FOR EACH ROW
EXECUTE FUNCTION provjera_datuma_iskaznice();

-- Iskaznica mora biti važeća (datum_posudbe <= datum_isteka) i član mora već biti učlanjen (datum_posudbe >= datum_uclanjenja) u trenutku posudbe
CREATE OR REPLACE FUNCTION provjera_valjanosti_iskaznice_posudba()
RETURNS TRIGGER 
AS 
$$
DECLARE
    v_datum_isteka DATE;
    v_datum_uclanjenja DATE;
BEGIN
    SELECT ci.datum_isteka, c.datum_uclanjenja
    INTO v_datum_isteka, v_datum_uclanjenja
    FROM clanska_iskaznica ci
    JOIN clan c ON ci.clan = c.OIB
    WHERE ci.iskaznica_id = NEW.iskaznica_id;

    IF NEW.datum_posudbe < v_datum_uclanjenja THEN
        RAISE EXCEPTION 'Datum posudbe (%) ne može biti prije učlanjenja člana (%)!',
            NEW.datum_posudbe, v_datum_uclanjenja;
    END IF;

    IF NEW.datum_posudbe > v_datum_isteka THEN
        RAISE EXCEPTION 'Iskaznica ID % je istekla (%) i nije važeća na datum posudbe (%). Prvo obnovite iskaznicu!',
            NEW.iskaznica_id, v_datum_isteka, NEW.datum_posudbe;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_provjera_valjanosti_posudba
BEFORE INSERT OR UPDATE ON posudba
FOR EACH ROW
EXECUTE FUNCTION provjera_valjanosti_iskaznice_posudba();

CREATE OR REPLACE FUNCTION potrosi_bodove_vjernosti()
RETURNS TRIGGER 
AS 
$$
DECLARE
    v_potrebni_bodovi INT;
    v_trenutni_bodovi INT;
BEGIN
    IF NEW.popust > OLD.popust THEN
        IF NEW.popust > NEW.iznos THEN
            RAISE EXCEPTION 'Popust (%) ne može biti veći od iznosa narudžbe (%)!', NEW.popust, NEW.iznos;
        END IF;

        IF NEW.iskaznica_id IS NULL THEN
            RAISE EXCEPTION 'Popust preko bodova vjernosti moguć je samo uz člansku iskaznicu!';
        END IF;

        v_potrebni_bodovi = ROUND((NEW.popust - OLD.popust) * 100);

        SELECT bodovi_vjernosti INTO v_trenutni_bodovi
        FROM clanska_iskaznica
        WHERE iskaznica_id = NEW.iskaznica_id;

        IF v_trenutni_bodovi < v_potrebni_bodovi THEN
            RAISE EXCEPTION 'Član nema dovoljno bodova vjernosti (dostupno: %, potrebno: %)!',
                v_trenutni_bodovi, v_potrebni_bodovi;
        END IF;

        UPDATE clanska_iskaznica
        SET bodovi_vjernosti = bodovi_vjernosti - v_potrebni_bodovi
        WHERE iskaznica_id = NEW.iskaznica_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_potrosnja_bodova
AFTER UPDATE 
ON narudzba
FOR EACH ROW
EXECUTE FUNCTION potrosi_bodove_vjernosti();

CREATE OR REPLACE FUNCTION azuriraj_kolicinu_zaduzi()
RETURNS TRIGGER AS $$
DECLARE
    v_kolicina INT;
BEGIN
    SELECT kolicina INTO v_kolicina
    FROM knjiga
    WHERE knjiga_id = NEW.knjiga_id;

    IF v_kolicina IS NULL OR v_kolicina <= 0 THEN
        RAISE EXCEPTION 'Odabrana knjiga trenutno nije dostupna na stanju.';
    END IF;

    IF NEW.status = TRUE THEN
        UPDATE knjiga
        SET kolicina = kolicina - 1
        WHERE knjiga_id = NEW.knjiga_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS tg_zaduzi_knjigu ON posudba;
CREATE TRIGGER tg_zaduzi_knjigu
BEFORE INSERT ON posudba
FOR EACH ROW
EXECUTE FUNCTION azuriraj_kolicinu_zaduzi();


CREATE OR REPLACE FUNCTION azuriraj_kolicinu_razduzi()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.status = true AND NEW.status = false THEN
        UPDATE knjiga
        SET kolicina = kolicina + 1
        WHERE knjiga_id = NEW.knjiga_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS tg_razduzivanje_knjige ON posudba;
CREATE TRIGGER tg_razduzivanje_knjige
AFTER UPDATE ON posudba
FOR EACH ROW
EXECUTE FUNCTION azuriraj_kolicinu_razduzi();