CREATE SCHEMA podaci
AUTHORIZATION postgres;

SET search_path TO podaci;

CREATE TABLE zaposlenik 
(
OIB CHAR(11) PRIMARY KEY, 
ime VARCHAR(25) NOT NULL, 
prezime VARCHAR(25) NOT NULL, 
radno_mjesto VARCHAR(45) NOT NULL,
CONSTRAINT zaposlenik_check_OIB CHECK (OIB ~ '^[0-9]{11}$')
);

CREATE TABLE clan 
(
OIB CHAR(11) PRIMARY KEY,  
ime VARCHAR(25) NOT NULL, 
prezime VARCHAR(25) NOT NULL, 
email VARCHAR(45), --mogu i djeca biti članovi, nemaju nužno mail ili će koristiti majčin/očev pa ne mora biti unique 
datum_uclanjenja DATE NOT NULL DEFAULT CURRENT_DATE, 
CONSTRAINT clan_check_email CHECK (email ~ '^.+@.+\..{2,}$'), 
CONSTRAINT clan_check_OIB CHECK (OIB ~ '^[0-9]{11}$')
);

CREATE TABLE jezik 
(
jezik_id SERIAL PRIMARY KEY,
naziv VARCHAR(30) NOT NULL
);

CREATE TABLE knjiga
(knjiga_id SERIAL PRIMARY KEY,
naslov VARCHAR(75) NOT NULL,
isbn VARCHAR(20) UNIQUE NOT NULL,
godina_izdanja INT CHECK(godina_izdanja BETWEEN 1801 AND EXTRACT(YEAR FROM CURRENT_DATE)),
kolicina INT CHECK(kolicina>=0),
jezik INT NOT NULL REFERENCES jezik ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE clanska_iskaznica
(
iskaznica_id SERIAL PRIMARY KEY,
clan CHAR(11) NOT NULL REFERENCES clan ON UPDATE CASCADE ON DELETE CASCADE,
datum_isteka DATE NOT NULL DEFAULT CURRENT_DATE,
bodovi_vjernosti INT DEFAULT 0 CHECK(bodovi_vjernosti>=0)
);

CREATE TABLE autor
(
autor_id SERIAL PRIMARY KEY,
ime VARCHAR(30) NOT NULL,
prezime VARCHAR(30) NOT NULL,
drzava VARCHAR(50) NOT NULL
);

CREATE TABLE autor_knjige 
(
autor_id INT REFERENCES autor ON DELETE RESTRICT ON UPDATE CASCADE,
knjiga_id INT REFERENCES knjiga ON DELETE CASCADE ON UPDATE CASCADE,
CONSTRAINT autor_knjige_pk PRIMARY KEY (autor_id, knjiga_id)
);

CREATE TABLE artikl
(
artikl_id SERIAL PRIMARY KEY,
naziv VARCHAR(45) NOT NULL,
kolicina_na_stanju INT DEFAULT 0 CHECK (kolicina_na_stanju >= 0),
kategorija CHAR CHECK(kategorija IN ('h', 'k', 'c', 's', 'o')), --hrana, kava, čaj, sok, ostalo
cijena NUMERIC(6, 2) CHECK (cijena >= 0) --može biti 0 npr za keksiće uz kavu
);

CREATE TABLE zanr 
(
zanr_id SERIAL PRIMARY KEY,
naziv VARCHAR(35) NOT NULL
);

CREATE TABLE zanr_knjige
(
zanr_id INT REFERENCES zanr ON UPDATE CASCADE ON DELETE CASCADE,
knjiga_id INT REFERENCES knjiga ON UPDATE CASCADE ON DELETE CASCADE,
CONSTRAINT zanr_knjige_pk PRIMARY KEY (zanr_id, knjiga_id)
);

CREATE TABLE posudba 
(
posudba_id SERIAL PRIMARY KEY, --da se može ponoviti da član ponovo posuđuje istu knjigu, a radi isti zaposlenik
iskaznica_id INT NOT NULL REFERENCES clanska_iskaznica ON UPDATE CASCADE,
knjiga_id INT NOT NULL REFERENCES knjiga ON UPDATE CASCADE,
zaposlenik CHAR(11) REFERENCES zaposlenik ON UPDATE CASCADE ON DELETE SET NULL, -- ako zaposlenik da otkaz, može biti null; za knjigu i iskaznicu dodat ću trigger
datum_posudbe DATE NOT NULL CHECK (datum_posudbe BETWEEN '2000-01-01' AND CURRENT_DATE),
rok_vracanja DATE NOT NULL CHECK (rok_vracanja>datum_posudbe),
status BOOLEAN NOT NULL DEFAULT TRUE -- posuđena ili vraćena 
);

CREATE TABLE narudzba
(
narudzba_id SERIAL PRIMARY KEY,
iskaznica_id INT REFERENCES clanska_iskaznica ON UPDATE CASCADE ON DELETE SET NULL, -- ako se koriste bodovi vjernosti, inače je i ne mora biti
zaposlenik CHAR(11) REFERENCES zaposlenik ON UPDATE CASCADE ON DELETE SET NULL, -- ako se obriše zaposlenik, mora ostati zbog financijskih izvješća zapis o računima
vrijeme_narudzbe TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL CHECK(vrijeme_narudzbe BETWEEN (CURRENT_TIMESTAMP - INTERVAL '3 days') AND CURRENT_TIMESTAMP),
iznos NUMERIC(6,2) NOT NULL CHECK (iznos>=0),
popust NUMERIC(6,2) NOT NULL CHECK (popust>=0) DEFAULT 0
);

CREATE TABLE stavka_narudzbe
(
artikl_id INT NOT NULL REFERENCES artikl ON UPDATE CASCADE ON DELETE RESTRICT,
narudzba_id INT NOT NULL REFERENCES narudzba ON UPDATE CASCADE ON DELETE RESTRICT,
kolicina INT DEFAULT 1 CHECK(kolicina>0),
CONSTRAINT stavka_narudzbe_pk PRIMARY KEY(artikl_id, narudzba_id)
);